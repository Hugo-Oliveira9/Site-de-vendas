package br.com.metalnexo.anuncio;

import br.com.metalnexo.storage.ImagemStorage;
import br.com.metalnexo.usuario.Usuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class AnuncioExpiracaoService {

    private final AnuncioRepository repository;
    private final ImagemStorage imagemStorage;
    private final NotificacaoExpiracaoService notificacaoService;
    private final int diasBasico;
    private final int diasPremium;
    private final int diasAvisoPrevio;
    private final int diasCarenciaExclusao;
    private final AtomicLong ultimaSincronizacaoMs = new AtomicLong(0);

    public AnuncioExpiracaoService(
            AnuncioRepository repository,
            ImagemStorage imagemStorage,
            NotificacaoExpiracaoService notificacaoService,
            @Value("${metalnexo.anuncio.dias-basico:15}") int diasBasico,
            @Value("${metalnexo.anuncio.dias-premium:60}") int diasPremium,
            @Value("${metalnexo.anuncio.dias-aviso-previo:3}") int diasAvisoPrevio,
            @Value("${metalnexo.anuncio.dias-carencia-exclusao:3}") int diasCarenciaExclusao) {
        this.repository = repository;
        this.imagemStorage = imagemStorage;
        this.notificacaoService = notificacaoService;
        this.diasBasico = Math.max(1, diasBasico);
        this.diasPremium = Math.max(this.diasBasico + 1, diasPremium);
        this.diasAvisoPrevio = Math.max(1, diasAvisoPrevio);
        this.diasCarenciaExclusao = Math.max(1, diasCarenciaExclusao);
    }

    public int getDiasBasico() {
        return diasBasico;
    }

    public int getDiasPremium() {
        return diasPremium;
    }

    public int getDiasAvisoPrevio() {
        return diasAvisoPrevio;
    }

    public int getDiasCarenciaExclusao() {
        return diasCarenciaExclusao;
    }

    public void inicializarPrazos(Anuncio anuncio, Usuario usuario) {
        LocalDateTime agora = LocalDateTime.now();
        boolean premiumAtivo = usuario != null && usuario.isPremiumAtivo(agora);
        int duracao = premiumAtivo ? diasPremium : diasBasico;

        anuncio.setPlanoAnuncio(premiumAtivo ? PlanoAnuncio.PREMIUM : PlanoAnuncio.BASICO);
        anuncio.setDuracaoDias(duracao);
        LocalDateTime expiraEm = agora.plusDays(duracao);
        anuncio.setExpiraEm(expiraEm);
        anuncio.setExclusaoPrevistaEm(expiraEm.plusDays(diasCarenciaExclusao));
        anuncio.setAvisoExpiracaoEnviadoEm(null);
    }

    public void estenderParaPremium(Anuncio anuncio, Usuario usuario) {
        LocalDateTime agora = LocalDateTime.now();
        if (usuario == null || !usuario.isPremiumAtivo(agora)) {
            throw new PlanoPremiumNecessarioException(
                    "Assine o Plano Premium para estender a duração do anúncio para " + diasPremium + " dias.");
        }
        LocalDateTime base = (anuncio.getExpiraEm() != null && anuncio.getExpiraEm().isAfter(agora))
                ? anuncio.getExpiraEm()
                : agora;
        LocalDateTime novaExpiracao = base.plusDays(diasPremium);
        anuncio.setPlanoAnuncio(PlanoAnuncio.PREMIUM);
        anuncio.setDuracaoDias(diasPremium);
        anuncio.setStatus(StatusAnuncio.ATIVO);
        anuncio.setExpiraEm(novaExpiracao);
        anuncio.setExclusaoPrevistaEm(novaExpiracao.plusDays(diasCarenciaExclusao));
        anuncio.setAvisoExpiracaoEnviadoEm(null);
    }

    /**
     * Garante atualização dos prazos mesmo quando o container serverless acorda após inatividade.
     */
    public void sincronizarSeNecessario() {
        long agoraMs = System.currentTimeMillis();
        long anterior = ultimaSincronizacaoMs.get();
        if (agoraMs - anterior >= 30_000L && ultimaSincronizacaoMs.compareAndSet(anterior, agoraMs)) {
            processarExpiracoes(LocalDateTime.now());
        }
    }

    @Scheduled(fixedDelayString = "${metalnexo.anuncio.verificacao-ms:300000}")
    @Transactional
    public void processarExpiracoesAgendadas() {
        ultimaSincronizacaoMs.set(System.currentTimeMillis());
        processarExpiracoes(LocalDateTime.now());
    }

    @Transactional
    public ResultadoExpiracao processarExpiracoes(LocalDateTime agora) {
        int preenchidos = preencherPrazosLegados();

        // 1. Notificar anúncios próximos ao vencimento (ainda ativos)
        LocalDateTime limiteAviso = agora.plusDays(diasAvisoPrevio);
        List<Anuncio> prestesAExpirar = repository
                .findByStatusAndAvisoExpiracaoEnviadoEmIsNullAndExpiraEmGreaterThanAndExpiraEmLessThanEqual(
                        StatusAnuncio.ATIVO, agora, limiteAviso);
        for (Anuncio anuncio : prestesAExpirar) {
            anuncio.setAvisoExpiracaoEnviadoEm(agora);
            notificacaoService.notificarAvisoPrevio(anuncio);
        }
        if (!prestesAExpirar.isEmpty()) {
            repository.saveAll(prestesAExpirar);
        }

        // 2. Expirar anúncios cujo prazo venceu e iniciar contagem para exclusão
        List<Anuncio> vencidos = repository.findByStatusAndExpiraEmLessThanEqual(StatusAnuncio.ATIVO, agora);
        for (Anuncio anuncio : vencidos) {
            anuncio.setStatus(StatusAnuncio.EXPIRADO);
            if (anuncio.getExclusaoPrevistaEm() == null) {
                LocalDateTime base = anuncio.getExpiraEm() != null ? anuncio.getExpiraEm() : agora;
                anuncio.setExclusaoPrevistaEm(base.plusDays(diasCarenciaExclusao));
            }
            if (anuncio.getAvisoExpiracaoEnviadoEm() == null) {
                anuncio.setAvisoExpiracaoEnviadoEm(agora);
            }
            notificacaoService.notificarExpiracaoParaExclusao(anuncio);
        }
        if (!vencidos.isEmpty()) {
            repository.saveAll(vencidos);
        }

        // 3. Apagar definitivamente anúncios que passaram da carência pós-expiração
        List<Anuncio> paraExcluir = repository.findByExclusaoPrevistaEmLessThanEqual(agora);
        for (Anuncio anuncio : paraExcluir) {
            String imagemUrl = anuncio.getImagemUrl();
            repository.delete(anuncio);
            if (imagemUrl != null) {
                imagemStorage.remover(imagemUrl);
            }
        }

        return new ResultadoExpiracao(preenchidos, prestesAExpirar.size(), vencidos.size(), paraExcluir.size());
    }

    private int preencherPrazosLegados() {
        List<Anuncio> semPrazo = repository.findByExpiraEmIsNull();
        if (semPrazo.isEmpty()) {
            return 0;
        }
        for (Anuncio anuncio : semPrazo) {
            int duracao = anuncio.getDuracaoDias() > 0 ? anuncio.getDuracaoDias() : diasBasico;
            LocalDateTime base = anuncio.getCriadoEm() != null ? anuncio.getCriadoEm() : LocalDateTime.now();
            LocalDateTime expiraEm = base.plusDays(duracao);
            anuncio.setDuracaoDias(duracao);
            anuncio.setExpiraEm(expiraEm);
            if (anuncio.getExclusaoPrevistaEm() == null) {
                anuncio.setExclusaoPrevistaEm(expiraEm.plusDays(diasCarenciaExclusao));
            }
        }
        repository.saveAll(semPrazo);
        return semPrazo.size();
    }

    public record ResultadoExpiracao(int legadosAtualizados, int avisados, int expirados, int excluidos) {
    }
}
