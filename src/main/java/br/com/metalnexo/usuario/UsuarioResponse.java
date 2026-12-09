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
        PlanoUsuario plano,
        String planoRotulo,
        boolean premiumAtivo,
        LocalDateTime planoPremiumAte,
        LocalDateTime criadoEm) {

    public static UsuarioResponse from(Usuario usuario) {
        boolean premiumAtivo = usuario.isPremiumAtivo(LocalDateTime.now());
        PlanoUsuario planoEfetivo = premiumAtivo ? PlanoUsuario.PREMIUM : PlanoUsuario.GRATUITO;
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
                planoEfetivo,
                planoEfetivo.getRotulo(),
                premiumAtivo,
                usuario.getPlanoPremiumAte(),
                usuario.getCriadoEm());
    }
}
