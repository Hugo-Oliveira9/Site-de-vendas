package br.com.metalnexo.anuncio;

import org.springframework.data.domain.Page;

import java.util.List;

public record AnuncioPageResponse(
        List<Anuncio> itens,
        int pagina,
        int tamanho,
        long totalItens,
        int totalPaginas,
        boolean temProxima,
        boolean temAnterior) {

    public static AnuncioPageResponse from(Page<Anuncio> page) {
        return new AnuncioPageResponse(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.hasNext(),
                page.hasPrevious());
    }
}
