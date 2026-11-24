package br.com.metalnexo.anuncio;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record AnuncioRequest(
        @NotBlank(message = "Informe o título do anúncio.")
        @Size(max = 100, message = "O título pode ter no máximo 100 caracteres.")
        String titulo,

        @NotBlank(message = "Selecione uma categoria.")
        @Size(max = 40, message = "A categoria pode ter no máximo 40 caracteres.")
        String categoria,

        @NotBlank(message = "Informe a descrição do material.")
        @Size(max = 1000, message = "A descrição pode ter no máximo 1000 caracteres.")
        String descricao,

        @NotNull(message = "Informe o preço do material.")
        @DecimalMin(value = "0.01", message = "O preço deve ser maior que zero.")
        BigDecimal preco,

        @NotNull(message = "Informe a quantidade disponível.")
        @DecimalMin(value = "0.01", message = "A quantidade deve ser maior que zero.")
        BigDecimal quantidade,

        @NotBlank(message = "Selecione a unidade de medida.")
        @Size(max = 12, message = "A unidade pode ter no máximo 12 caracteres.")
        String unidade,

        @NotBlank(message = "Informe a cidade.")
        @Size(max = 80, message = "A cidade pode ter no máximo 80 caracteres.")
        String cidade,

        @NotBlank(message = "Informe a UF do estado.")
        @Pattern(
                regexp = "(?i)^(AC|AL|AP|AM|BA|CE|DF|ES|GO|MA|MT|MS|MG|PA|PB|PR|PE|PI|RJ|RN|RS|RO|RR|SC|SP|SE|TO)$",
                message = "Informe uma UF brasileira válida (ex.: SP).")
        String estado,

        @NotBlank(message = "Informe o nome da empresa ou vendedor.")
        @Size(max = 100, message = "O nome do vendedor pode ter no máximo 100 caracteres.")
        String vendedor,

        @NotBlank(message = "Informe um WhatsApp com DDD.")
        @Size(max = 20, message = "O WhatsApp pode ter no máximo 20 caracteres.")
        @Pattern(
                regexp = "^(?=[+\\d\\s().-]+$)(?:\\D*\\d){10,13}\\D*$",
                message = "Informe um WhatsApp válido com DDD (10 a 13 dígitos).")
        String whatsapp,

        @Size(max = 40, message = "O tipo de metal pode ter no máximo 40 caracteres.")
        String tipoMetal,

        @Size(max = 30, message = "A condição pode ter no máximo 30 caracteres.")
        String condicao,

        @Size(max = 30, message = "A modalidade de entrega pode ter no máximo 30 caracteres.")
        String modalidadeEntrega) {
}
