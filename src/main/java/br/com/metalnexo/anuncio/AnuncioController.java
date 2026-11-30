package br.com.metalnexo.anuncio;

import br.com.metalnexo.storage.ImagemStorage;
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

    public AnuncioController(
            AnuncioRepository repository,
            ImagemStorage imagemStorage,
            CodigoGerenciamentoService codigoService) {
        this.repository = repository;
        this.imagemStorage = imagemStorage;
        this.codigoService = codigoService;
    }

    @GetMapping
    public List<Anuncio> listar(
            @RequestParam(required = false) String busca,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) String tipoMetal,
            @RequestParam(required = false) String condicao,
            @RequestParam(defaultValue = "false") boolean incluirVendidos,
            @RequestParam(required = false, defaultValue = "recentes") String ordenar) {
        Pageable pageable = Pageable.unpaged(resolverOrdenacao(ordenar));
        return repository.buscar(
                normalizarBuscaLike(busca),
                normalizarFiltroLower(categoria),
                normalizarFiltroLower(estado),
                normalizarFiltroLower(tipoMetal),
                normalizarFiltroLower(condicao),
                incluirVendidos,
                StatusAnuncio.ATIVO,
                pageable).getContent();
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
            @RequestParam(defaultValue = "" + TAMANHO_PADRAO_PAGINA) int tamanho) {
        int paginaSegura = Math.max(0, pagina);
        int tamanhoSeguro = Math.clamp(tamanho, 1, TAMANHO_MAXIMO_PAGINA);
        Pageable pageable = PageRequest.of(paginaSegura, tamanhoSeguro, resolverOrdenacao(ordenar));

        Page<Anuncio> resultado = repository.buscar(
                normalizarBuscaLike(busca),
                normalizarFiltroLower(categoria),
                normalizarFiltroLower(estado),
                normalizarFiltroLower(tipoMetal),
                normalizarFiltroLower(condicao),
                incluirVendidos,
                StatusAnuncio.ATIVO,
                pageable);
        return AnuncioPageResponse.from(resultado);
    }

    @GetMapping("/{id}")
    public Anuncio buscarPorId(@PathVariable Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new AnuncioNaoEncontradoException(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Anuncio criar(@Valid @RequestBody AnuncioRequest request) {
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
                normalizarWhatsapp(request.whatsapp()),
                normalizarFiltro(request.tipoMetal()),
                normalizarFiltro(request.condicao()),
                normalizarFiltro(request.modalidadeEntrega()));

        String codigoGerenciamento = codigoService.gerarCodigo();
        anuncio.setCodigoGerenciamentoHash(codigoService.gerarHash(codigoGerenciamento));
        Anuncio salvo = repository.save(anuncio);
        salvo.definirCodigoGerenciamentoVisivel(codigoGerenciamento);
        return salvo;
    }

    @PatchMapping("/{id}/status")
    public Anuncio atualizarStatus(
            @PathVariable Long id,
            @Valid @RequestBody AtualizarStatusRequest request) {
        Anuncio anuncio = repository.findById(id)
                .orElseThrow(() -> new AnuncioNaoEncontradoException(id));

        validarCodigoGerenciamento(anuncio, request.codigo());
        anuncio.setStatus(request.status());
        return repository.save(anuncio);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(
            @PathVariable Long id,
            @RequestHeader(name = "X-Codigo-Gerenciamento", required = false) String codigoHeader,
            @RequestParam(name = "codigo", required = false) String codigoParam) {
        Anuncio anuncio = repository.findById(id)
                .orElseThrow(() -> new AnuncioNaoEncontradoException(id));

        String codigo = codigoHeader != null && !codigoHeader.isBlank() ? codigoHeader : codigoParam;
        validarCodigoGerenciamento(anuncio, codigo);

        String imagemUrl = anuncio.getImagemUrl();
        repository.delete(anuncio);
        if (imagemUrl != null) {
            imagemStorage.remover(imagemUrl);
        }
    }

    private void validarCodigoGerenciamento(Anuncio anuncio, String codigoInformado) {
        if (!codigoService.corresponde(codigoInformado, anuncio.getCodigoGerenciamentoHash())) {
            throw new CodigoAcessoInvalidoException();
        }
    }

    @PostMapping(value = "/{id}/imagem", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Anuncio enviarImagem(
            @PathVariable Long id,
            @RequestParam("arquivo") MultipartFile arquivo) {
        Anuncio anuncio = repository.findById(id)
                .orElseThrow(() -> new AnuncioNaoEncontradoException(id));

        String imagemAnterior = anuncio.getImagemUrl();
        String novaUrl = imagemStorage.salvar(arquivo);
        anuncio.setImagemUrl(novaUrl);
        Anuncio atualizado = repository.save(anuncio);

        if (imagemAnterior != null && !imagemAnterior.equals(novaUrl)) {
            imagemStorage.remover(imagemAnterior);
        }
        return atualizado;
    }

    private Sort resolverOrdenacao(String ordenar) {
        if (ordenar == null) {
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

    private String normalizarWhatsapp(String whatsapp) {
        String digitos = whatsapp.replaceAll("\\D", "");
        if (digitos.length() == 10 || digitos.length() == 11) {
            return "55" + digitos;
        }
        return digitos;
    }
}
