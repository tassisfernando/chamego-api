package com.tassisfernando.chamegoapi.infrastructure.notificacao;

import com.tassisfernando.chamegoapi.application.notificacao.SendDailyOwnerDigestUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class DailyDigestAsyncDispatcher {

    private static final Logger LOG = LoggerFactory.getLogger(DailyDigestAsyncDispatcher.class);

    private final SendDailyOwnerDigestUseCase sendDailyOwnerDigestUseCase;

    public DailyDigestAsyncDispatcher(SendDailyOwnerDigestUseCase sendDailyOwnerDigestUseCase) {
        this.sendDailyOwnerDigestUseCase = sendDailyOwnerDigestUseCase;
    }

    @Async("digestExecutor")
    public void dispararEmBackground(boolean ignorarIdempotencia) {
        try {
            var resultado = sendDailyOwnerDigestUseCase.executar(ignorarIdempotencia);
            if (resultado.resumoJaEnviadoHoje()) {
                LOG.info("Digest assíncrono ignorado em {}: {}.", resultado.data(), resultado.mensagem());
                return;
            }
            if (!resultado.notificacaoEnviada()) {
                LOG.info(
                        "Digest assíncrono omitido em {}: sem aniversários nem entregas na agenda.",
                        resultado.data());
                return;
            }
            LOG.info(
                    "Digest assíncrono concluído ({} aniversário(s), {} entrega(s), canal={}, emailEntregue={}).",
                    resultado.aniversariantes(),
                    resultado.entregas(),
                    resultado.canal(),
                    resultado.entreguePorEmail());
        } catch (RuntimeException ex) {
            LOG.error("Falha no digest assíncrono: {}", ex.getMessage(), ex);
        }
    }
}