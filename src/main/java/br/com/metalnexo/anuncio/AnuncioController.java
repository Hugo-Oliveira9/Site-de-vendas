package br.com.metalnexo.anuncio;

import br.com.metalnexo.ContatoNormalizer;
import br.com.metalnexo.storage.ImagemStorage;
import br.com.metalnexo.usuario.AuthService;
import br.com.metalnexo.usuario.AutenticacaoNecessariaException;
import br.com.metalnexo.usuario.Usuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/api/anuncios")
public class AnuncioController {

    private static final int TAMANHO_PADRAO_PAGINA = 9;
    private static final int TAMANHO_MAXIMO_PAGINA = 50;

    private final AnuncioRepository repository;
    private final ImagemStorage imagemStorage;
    private final CodigoGerenciamentoService codigoService;
    private final AuthService authService;
    private final AnuncioExpiracaoService expiracaoService;

    public AnuncioController(
            AnuncioRepository repository,
            ImagemStorage imagemStorage,
            CodigoGerenciamentoService codigoService,
            AuthService authService,
            AnuncioExpiracaoService expiracaoService) {
        this.repository = repository;
        this.imagemStorage = imagemStorage;
        this.codigoService = codigoService;
        this.authService = authService;
        this.expiracaoService = expiracaoService;
    }

    @GetMapping
    public List<AnuncioResponse> listar(
            @RequestParam(required = false) String busca,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) String tipoMetal,
            @RequestParam(required = false) String condicao,
            @RequestParam(defaultValue = "false") boolean incluirVendidos,
            @RequestParam(required = false, defaultValue = "recentes") String ordenar,
            HttpServletRequest httpRequest) {
        expiracaoService.sincronizarSeNecessario();
        Usuario usuario = authService.autenticarRequisicao(httpRequest).orElse(null);
        Pageable pageable = Pageable.unpaged(resolverOrdenacao(ordenar, usuario != null));
        int diasAviso = expiracaoService.getDiasAvisoPrevio();
        return repository.buscar(
                        normalizarBuscaLike(busca),
                        normalizarFiltroLower(categoria),
                        normalizarFiltroLower(estado),
                        normalizarFiltroLower(tipoMetal),
                        normalizarFiltroLower(condicao),
                        incluirVendidos,
                        StatusAnuncio.ATIVO,
                        StatusAnuncio.VENDIDO,
                        pageable)
                .getContent()
                .stream()
                .map(anuncio -> AnuncioResponse.from(anuncio, usuario, diasAviso))
                .toList();
    }

    @GetMapping("/paginado")
    public AnuncioPageResponse listarPaginado(
            @RequestParam(required = false) String busca,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) String tipoMetal,
            @RequestParam(required = false) String condicao,
            @RequestParam(defaultValue = "false") boolean incluirVendidos,
            @RequestParam(required = false, defaultValue = "recentes") String ordenar,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "" + TAMANHO_PADRAO_PAGINA) int tamanho,
            HttpServletRequest httpRequest) {
        expiracaoService.sincronizarSeNecessario();
        Usuario usuario = authService.autenticarRequisicao(httpRequest).orElse(null);
        int paginaSegura = Math.max(0, pagina);
        int tamanhoSeguro = Math.clamp(tamanho, 1, TAMANHO_MAXIMO_PAGINA);
        Pageable pageable = PageRequest.of(paginaSegura, tamanhoSeguro, resolverOrdenacao(ordenar, usuario != null));

        Page<Anuncio> resultado = repository.buscar(
                normalizarBuscaLike(busca),
                normalizarFiltroLower(categoria),
                normalizarFiltroLower(estado),
                normalizarFiltroLower(tipoMetal),
                normalizarFiltroLower(condicao),
                incluirVendidos,
                StatusAnuncio.ATIVO,
                StatusAnuncio.VENDIDO,
                pageable);
        return AnuncioPageResponse.from(resultado, usuario, expiracaoService.getDiasAvisoPrevio());
    }

    @GetMapping("/meus")
    public MeusAnunciosResponse listarMeus(HttpServletRequest httpRequest) {
        expiracaoService.sincronizarSeNecessario();
        Usuario usuario = authService.autenticarRequisicao(httpRequest)
                .orElseThrow(() -> new AutenticacaoNecessariaException(
                        "Faça login para acompanhar os prazos dos seus anúncios."));

        int diasAviso = expiracaoService.getDiasAvisoPrevio();
        List<AnuncioResponse> itens = repository.findByUsuarioIdOrderByCriadoEmDesc(usuario.getId())
                .stream()
                .map(anuncio -> AnuncioResponse.from(anuncio, usuario, diasAviso))
                .sorted(Comparator
                        .comparingInt((AnuncioResponse item) -> prioridadeExpiracao(item))
                        .thenComparingLong(AnuncioResponse::diasRestantes))
                .toList();

        int expirados = (int) itens.stream().filter(i -> i.status() == StatusAnuncio.EXPIRADO).count();
        int expirando = (int) itens.stream()
                .filter(i -> i.status() == StatusAnuncio.ATIVO && i.emAvisoExpiracao())
                .count();
        int ativos = (int) itens.stream().filter(i -> i.status() == StatusAnuncio.ATIVO).count();

        return new MeusAnunciosResponse(itens, itens.size(), expirados, expirando, ativos);
    }

    @GetMapping("/{id}")
    public AnuncioResponse buscarPorId(@PathVariable Long id, HttpServletRequest httpRequest) {
        expiracaoService.sincronizarSeNecessario();
        Usuario usuario = authService.autenticarRequisicao(httpRequest).orElse(null);
        Anuncio anuncio = repository.findById(id)
                .orElseThrow(() -> new AnuncioNaoEncontradoException(id));
        return AnuncioResponse.from(anuncio, usuario, expiracaoService.getDiasAvisoPrevio());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AnuncioResponse criar(
            @Valid @RequestBody AnuncioRequest request,
            HttpServletRequest httpRequest) {
        Usuario usuario = authService.autenticarRequisicao(httpRequest).orElse(null);

        Anuncio anuncio = new Anuncio(
                request.titulo().trim(),
                request.categoria().trim(),
                request.descricao().trim(),
                request.preco(),
                request.quantidade(),
                request.unidade().trim(),
                request.cidade().trim(),
                request.estado().trim().toUpperCase(Locale.ROOT),
                request.vendedor().trim(),
                ContatoNormalizer.normalizarWhatsapp(request.whatsapp()),
                normalizarFiltro(request.tipoMetal()),
                normalizarFiltro(request.condicao()),
                normalizarFiltro(request.modalidadeEntrega()));

        if (usuario != null) {
            anuncio.setUsuarioId(usuario.getId());
            anuncio.setVendedorTipoConta(usuario.getPerfilDocumento().getRotuloCurto());
        }
        expiracaoService.inicializarPrazos(anuncio, usuario);

        String codigoGerenciamento = codigoService.gerarCodigo();
        anuncio.setCodigoGerenciamentoHash(codigoService.gerarHash(codigoGerenciamento));
        Anuncio salvo = repository.save(anuncio);
        salvo.definirCodigoGerenciamentoVisivel(codigoGerenciamento);
        return AnuncioResponse.from(salvo, usuario, expiracaoService.getDiasAvisoPrevio());
    }

    @PostMapping("/{id}/renovar")
    public AnuncioResponse renovarParaPremium(
            @PathVariable Long id,
            @RequestHeader(name = "X-Codigo-Gerenciamento", required = false) String codigoHeader,
            @RequestParam(name = "codigo", required = false) String codigoParam,
            HttpServletRequest httpRequest) {
        Usuario usuario = authService.autenticarRequisicao(httpRequest)
                .orElseThrow(() -> new AutenticacaoNecessariaException(
                        "Faça login na sua conta para renovar o anúncio."));
        Anuncio anuncio = repository.findById(id)
                .orElseThrow(() -> new AnuncioNaoEncontradoException(id));

        String codigo = codigoHeader != null && !codigoHeader.isBlank() ? codigoHeader : codigoParam;
        validarPermissaoGerenciamento(anuncio, usuario, codigo);
        expiracaoService.estenderParaPremium(anuncio, usuario);
        Anuncio atualizado = repository.save(anuncio);
        return AnuncioResponse.from(atualizado, usuario, expiracaoService.getDiasAvisoPrevio());
    }

    @PatchMapping("/{id}/status")
    public AnuncioResponse atualizarStatus(
            @PathVariable Long id,
            @Valid @RequestBody AtualizarStatusRequest request,
            HttpServletRequest httpRequest) {
        Usuario usuario = authService.autenticarRequisicao(httpRequest).orElse(null);
        Anuncio anuncio = repository.findById(id)
                .orElseThrow(() -> new AnuncioNaoEncontradoException(id));

        validarPermissaoGerenciamento(anuncio, usuario, request.codigo());
        anuncio.setStatus(request.status());
        Anuncio atualizado = repository.save(anuncio);
        return AnuncioResponse.from(atualizado, usuario, expiracaoService.getDiasAvisoPrevio());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(
            @PathVariable Long id,
            @RequestHeader(name = "X-Codigo-Gerenciamento", required = false) String codigoHeader,
            @RequestParam(name = "codigo", required = false) String codigoParam,
            HttpServletRequest httpRequest) {
        Usuario usuario = authService.autenticarRequisicao(httpRequest).orElse(null);
        Anuncio anuncio = repository.findById(id)
                .orElseThrow(() -> new AnuncioNaoEncontradoException(id));

        String codigo = codigoHeader != null && !codigoHeader.isBlank() ? codigoHeader : codigoParam;
        validarPermissaoGerenciamento(anuncio, usuario, codigo);

        String imagemUrl = anuncio.getImagemUrl();
        repository.delete(anuncio);
        if (imagemUrl != null) {
            imagemStorage.remover(imagemUrl);
        }
    }

    @PostMapping(value = "/{id}/imagem", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public AnuncioResponse enviarImagem(
            @PathVariable Long id,
            @RequestParam("arquivo") MultipartFile arquivo,
            HttpServletRequest httpRequest) {
        Usuario usuario = authService.autenticarRequisicao(httpRequest).orElse(null);
        Anuncio anuncio = repository.findById(id)
                .orElseThrow(() -> new AnuncioNaoEncontradoException(id));

        String imagemAnterior = anuncio.getImagemUrl();
        String novaUrl = imagemStorage.salvar(arquivo);
        anuncio.setImagemUrl(novaUrl);
        Anuncio atualizado = repository.save(anuncio);

        if (imagemAnterior != null && !imagemAnterior.equals(novaUrl)) {
            imagemStorage.remover(imagemAnterior);
        }
        return AnuncioResponse.from(atualizado, usuario, expiracaoService.getDiasAvisoPrevio());
    }

    private int prioridadeExpiracao(AnuncioResponse item) {
        if (item.status() == StatusAnuncio.EXPIRADO) return 0;
        if (item.status() == StatusAnuncio.ATIVO && item.emAvisoExpiracao()) return 1;
        if (item.status() == StatusAnuncio.ATIVO) return 2;
        return 3;
    }

    private void validarPermissaoGerenciamento(Anuncio anuncio, Usuario usuario, String codigoInformado) {
        boolean ehProprietarioLogado = usuario != null
                && anuncio.getUsuarioId() != null
                && anuncio.getUsuarioId().equals(usuario.getId());
        if (ehProprietarioLogado && (codigoInformado == null || codigoInformado.isBlank())) {
            return;
        }
        if (!codigoService.corresponde(codigoInformado, anuncio.getCodigoGerenciamentoHash())) {
            throw new CodigoAcessoInvalidoException();
        }
    }

    private Sort resolverOrdenacao(String ordenar, boolean usuarioAutenticado) {
        if (ordenar == null || !usuarioAutenticado) {
            return Sort.by(Sort.Order.desc("criadoEm"), Sort.Order.desc("id"));
        }
        return switch (ordenar.trim().toLowerCase(Locale.ROOT)) {
            case "menor_preco" -> Sort.by(Sort.Order.asc("preco"), Sort.Order.desc("criadoEm"));
            case "maior_preco" -> Sort.by(Sort.Order.desc("preco"), Sort.Order.desc("criadoEm"));
            default -> Sort.by(Sort.Order.desc("criadoEm"), Sort.Order.desc("id"));
        };
    }

    private String normalizarFiltro(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim();
    }

    private String normalizarFiltroLower(String valor) {
        if (valor == null || valor.isBlank()) {
            return "";
        }
        return valor.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizarBuscaLike(String valor) {
        if (valor == null || valor.isBlank()) {
            return "";
        }
        return "%" + valor.trim().toLowerCase(Locale.ROOT) + "%";
    }
}
