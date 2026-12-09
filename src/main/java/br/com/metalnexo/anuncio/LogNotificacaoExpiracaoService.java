package br.com.metalnexo.anuncio;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class LogNotificacaoExpiracaoService implements NotificacaoExpiracaoService {

    private static final Logger log = LoggerFactory.getLogger(LogNotificacaoExpiracaoService.class);

    @Override
    public void notificarAvisoPrevio(Anuncio anuncio) {
        log.info("Aviso previo de vencimento: anuncio id={}, titulo='{}', expiraEm={}, exclusaoPrevistaEm={}",
                anuncio.getId(), anuncio.getTitulo(), anuncio.getExpiraEm(), anuncio.getExclusaoPrevistaEm());
    }

    @Override
    public void notificarExpiracaoParaExclusao(Anuncio anuncio) {
        log.info("Anuncio expirado e agendado para exclusao: id={}, titulo='{}', exclusaoPrevistaEm={}",
                anuncio.getId(), anuncio.getTitulo(), anuncio.getExclusaoPrevistaEm());
    }
}
