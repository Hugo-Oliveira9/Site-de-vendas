package br.com.metalnexo.anuncio;

import br.com.metalnexo.storage.ImagemStorage;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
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

    private final AnuncioRepository repository;
    private final ImagemStorage imagemStorage;

    public AnuncioController(AnuncioRepository repository, ImagemStorage imagemStorage) {
        this.repository = repository;
        this.imagemStorage = imagemStorage;
    }

    @GetMapping
    public List<Anuncio> listar(
            @RequestParam(required = false) String busca,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String estado) {
        return repository.buscar(
                normalizarFiltro(busca),
                normalizarFiltro(categoria),
                normalizarFiltro(estado));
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
                normalizarWhatsapp(request.whatsapp()));
        return repository.save(anuncio);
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

    private String normalizarFiltro(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim();
    }

    private String normalizarWhatsapp(String whatsapp) {
        String digitos = whatsapp.replaceAll("\\D", "");
        if (digitos.length() == 10 || digitos.length() == 11) {
            return "55" + digitos;
        }
        return digitos;
    }
}
