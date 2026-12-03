package br.com.metalnexo.anuncio;

import jakarta.validation.constraints.NotNull;

public record AtualizarStatusRequest(
        String codigo,
        @NotNull(message = "Informe o status desejado (ATIVO ou VENDIDO).") StatusAnuncio status) {
}
