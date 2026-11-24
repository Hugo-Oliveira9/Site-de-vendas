package br.com.metalnexo.anuncio;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/api/anuncios")
public class AnuncioController {

    private final AnuncioRepository repository;

    public AnuncioController(AnuncioRepository repository) {
        this.repository = repository;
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
