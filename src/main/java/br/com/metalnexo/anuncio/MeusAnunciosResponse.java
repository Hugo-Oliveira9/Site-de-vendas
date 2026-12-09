package br.com.metalnexo.anuncio;

import java.util.List;

public record MeusAnunciosResponse(
        List<AnuncioResponse> itens,
        int totalItens,
        int expiradosCount,
        int expirandoEmBreveCount,
        int ativosCount) {
}
