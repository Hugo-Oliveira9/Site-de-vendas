package br.com.metalnexo.usuario;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CadastroRequest(
        @NotBlank(message = "Informe o nome ou razão social.")
        @Size(max = 120, message = "O nome pode ter no máximo 120 caracteres.")
        String nome,

        @NotBlank(message = "Informe o e-mail.")
        @Email(message = "Informe um e-mail válido.")
        @Size(max = 160, message = "O e-mail pode ter no máximo 160 caracteres.")
        String email,

        @NotBlank(message = "Crie uma senha de acesso.")
        @Size(min = 6, max = 100, message = "A senha deve ter entre 6 e 100 caracteres.")
        String senha,

        @NotNull(message = "Selecione o tipo de conta.")
        TipoConta tipoConta,

        @NotNull(message = "Selecione o perfil do documento (CNPJ, ME, MEI ou CPF).")
        PerfilDocumento perfilDocumento,

        @NotBlank(message = "Informe o CPF ou CNPJ.")
        @Size(max = 20, message = "Documento inválido.")
        String documento,

        @Size(max = 20, message = "O WhatsApp pode ter no máximo 20 caracteres.")
        @Pattern(
                regexp = "^$|^(?=[+\\d\\s().-]+$)(?:\\D*\\d){10,13}\\D*$",
                message = "Informe um WhatsApp válido com DDD (10 a 13 dígitos).")
        String whatsapp,

        @Size(max = 80, message = "A cidade pode ter no máximo 80 caracteres.")
        String cidade,

        @Pattern(
                regexp = "(?i)^$|^(AC|AL|AP|AM|BA|CE|DF|ES|GO|MA|MT|MS|MG|PA|PB|PR|PE|PI|RJ|RN|RS|RO|RR|SC|SP|SE|TO)$",
                message = "Informe uma UF brasileira válida (ex.: SP).")
        String estado) {
}
