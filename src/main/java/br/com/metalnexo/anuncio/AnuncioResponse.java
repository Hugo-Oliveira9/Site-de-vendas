package br.com.metalnexo.anuncio;

import br.com.metalnexo.usuario.Usuario;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;

public record AnuncioResponse(
        Long id,
        String titulo,
        String categoria,
        String descricao,
        BigDecimal preco,
        boolean precoOculto,
        BigDecimal quantidade,
        String unidade,
        String cidade,
        String estado,
        String vendedor,
        String vendedorTipoConta,
        String whatsapp,
        String imagemUrl,
        String tipoMetal,
        String condicao,
        String modalidadeEntrega,
        StatusAnuncio status,
        PlanoAnuncio planoAnuncio,
        Integer duracaoDias,
        LocalDateTime expiraEm,
        LocalDateTime exclusaoPrevistaEm,
        long diasRestantes,
        long diasParaExclusao,
        boolean emAvisoExpiracao,
        @JsonInclude(JsonInclude.Include.NON_NULL)
        String codigoGerenciamento,
        LocalDateTime criadoEm,
        boolean pertenceAoUsuario) {

    public static AnuncioResponse from(Anuncio anuncio, Usuario usuarioLogado) {
        return from(anuncio, usuarioLogado, 3);
    }

    public static AnuncioResponse from(Anuncio anuncio, Usuario usuarioLogado, int diasAvisoPrevio) {
        boolean podeVerPreco = usuarioLogado != null;
        boolean pertenceAoUsuario = usuarioLogado != null
                && anuncio.getUsuarioId() != null
                && anuncio.getUsuarioId().equals(usuarioLogado.getId());

        LocalDateTime agora = LocalDateTime.now();
        long diasRestantes = calcularDiasRestantes(agora, anuncio.getExpiraEm());
        long diasParaExclusao = calcularDiasRestantes(agora, anuncio.getExclusaoPrevistaEm());
        StatusAnuncio statusEfetivo = anuncio.getStatus();
        boolean emAvisoExpiracao = statusEfetivo == StatusAnuncio.EXPIRADO
                || (statusEfetivo == StatusAnuncio.ATIVO
                && anuncio.getExpiraEm() != null
                && diasRestantes <= diasAvisoPrevio);

        return new AnuncioResponse(
                anuncio.getId(),
                anuncio.getTitulo(),
                anuncio.getCategoria(),
                anuncio.getDescricao(),
                podeVerPreco ? anuncio.getPreco() : null,
                !podeVerPreco,
                anuncio.getQuantidade(),
                anuncio.getUnidade(),
                anuncio.getCidade(),
                anuncio.getEstado(),
                anuncio.getVendedor(),
                anuncio.getVendedorTipoConta(),
                anuncio.getWhatsapp(),
                anuncio.getImagemUrl(),
                anuncio.getTipoMetal(),
                anuncio.getCondicao(),
                anuncio.getModalidadeEntrega(),
                statusEfetivo,
                anuncio.getPlanoAnuncio(),
                anuncio.getDuracaoDias(),
                anuncio.getExpiraEm(),
                anuncio.getExclusaoPrevistaEm(),
                diasRestantes,
                diasParaExclusao,
                emAvisoExpiracao,
                anuncio.getCodigoGerenciamento(),
                anuncio.getCriadoEm(),
                pertenceAoUsuario);
    }

    private static long calcularDiasRestantes(LocalDateTime agora, LocalDateTime destino) {
        if (destino == null || !destino.isAfter(agora)) {
            return 0;
        }
        long minutos = Duration.between(agora, destino).toMinutes();
        return Math.max(1, (long) Math.ceil(minutos / 1440.0));
    }
}
