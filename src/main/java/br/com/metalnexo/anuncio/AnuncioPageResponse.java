package br.com.metalnexo.anuncio;

import br.com.metalnexo.usuario.Usuario;
import org.springframework.data.domain.Page;

import java.util.List;

public record AnuncioPageResponse(
        List<AnuncioResponse> itens,
        int pagina,
        int tamanho,
        long totalItens,
        int totalPaginas,
        boolean temProxima,
        boolean temAnterior) {

    public static AnuncioPageResponse from(Page<Anuncio> page, Usuario usuarioLogado, int diasAvisoPrevio) {
        List<AnuncioResponse> itens = page.getContent().stream()
                .map(anuncio -> AnuncioResponse.from(anuncio, usuarioLogado, diasAvisoPrevio))
                .toList();
        return new AnuncioPageResponse(
                itens,
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.hasNext(),
                page.hasPrevious());
    }
}
