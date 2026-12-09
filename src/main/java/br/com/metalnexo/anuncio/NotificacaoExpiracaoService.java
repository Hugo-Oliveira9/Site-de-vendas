package br.com.metalnexo.anuncio;

public interface NotificacaoExpiracaoService {

    void notificarAvisoPrevio(Anuncio anuncio);

    void notificarExpiracaoParaExclusao(Anuncio anuncio);
}
