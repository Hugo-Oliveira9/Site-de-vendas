package br.com.metalnexo.anuncio;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AtualizarStatusRequest(
        @NotBlank(message = "Informe o código de gerenciamento.") String codigo,
        @NotNull(message = "Informe o status desejado (ATIVO ou VENDIDO).") StatusAnuncio status) {
}
