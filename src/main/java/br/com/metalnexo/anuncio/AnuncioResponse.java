package br.com.metalnexo.anuncio;

import br.com.metalnexo.usuario.Usuario;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.math.BigDecimal;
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
        @JsonInclude(JsonInclude.Include.NON_NULL)
        String codigoGerenciamento,
        LocalDateTime criadoEm,
        boolean pertenceAoUsuario) {

    public static AnuncioResponse from(Anuncio anuncio, Usuario usuarioLogado) {
        boolean podeVerPreco = usuarioLogado != null;
        boolean pertenceAoUsuario = usuarioLogado != null
                && anuncio.getUsuarioId() != null
                && anuncio.getUsuarioId().equals(usuarioLogado.getId());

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
                anuncio.getStatus(),
                anuncio.getCodigoGerenciamento(),
                anuncio.getCriadoEm(),
                pertenceAoUsuario);
    }
}
