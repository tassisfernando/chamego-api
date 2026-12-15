package com.tassisfernando.chamegoapi.infrastructure.notificacao;

import com.tassisfernando.chamegoapi.application.notificacao.SendDailyOwnerDigestUseCase;
import com.tassisfernando.chamegoapi.infrastructure.config.ChamegoDigestNotificacaoProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Lazy(false)
public class ResumoDiarioProprietariaJob {

    private static final Logger LOG = LoggerFactory.getLogger(ResumoDiarioProprietariaJob.class);

    private final SendDailyOwnerDigestUseCase sendDailyOwnerDigestUseCase;
    private final ChamegoDigestNotificacaoProperties digestProperties;

    public ResumoDiarioProprietariaJob(
            SendDailyOwnerDigestUseCase sendDailyOwnerDigestUseCase,
            ChamegoDigestNotificacaoProperties digestProperties) {
        this.sendDailyOwnerDigestUseCase = sendDailyOwnerDigestUseCase;
        this.digestProperties = digestProperties;
    }

    @Scheduled(cron = "0 0 7 * * *", zone = "America/Sao_Paulo")
    public void enviarResumoDasSete() {
        if (digestProperties.usaCronExterno()) {
            LOG.debug("Resumo interno das 7h ignorado: CRON_SECRET configurado (disparo via cron-job.org).");
            return;
        }
        if (!digestProperties.emailHabilitado()) {
            LOG.debug("Resumo das 7h ignorado: DIGEST_EMAIL_ENABLED=false.");
            return;
        }
        try {
            var resultado = sendDailyOwnerDigestUseCase.executar();
            if (!resultado.notificacaoEnviada()) {
                LOG.info(
                        "Resumo das 7h omitido em {}: sem aniversários (hoje/próximos/recentes) nem entregas.",
                        resultado.data());
                return;
            }
            LOG.info(
                    "Resumo das 7h preparado ({} aniversariante(s), {} entrega(s), canal={}, emailEntregue={}).",
                    resultado.aniversariantes(),
                    resultado.entregas(),
                    resultado.canal(),
                    resultado.entreguePorEmail());
        } catch (RuntimeException ex) {
            LOG.error("Falha no resumo diário das 7h: {}", ex.getMessage(), ex);
        }
    }
}
