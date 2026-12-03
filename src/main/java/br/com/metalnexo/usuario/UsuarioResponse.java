package br.com.metalnexo.usuario;

import java.time.LocalDateTime;

public record UsuarioResponse(
        Long id,
        String nome,
        String email,
        TipoConta tipoConta,
        PerfilDocumento perfilDocumento,
        String perfilRotulo,
        String documentoFormatado,
        String whatsapp,
        String cidade,
        String estado,
        LocalDateTime criadoEm) {

    public static UsuarioResponse from(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getTipoConta(),
                usuario.getPerfilDocumento(),
                usuario.getPerfilDocumento().getRotuloCurto(),
                DocumentoValidator.formatar(usuario.getDocumento()),
                usuario.getWhatsapp(),
                usuario.getCidade(),
                usuario.getEstado(),
                usuario.getCriadoEm());
    }
}
