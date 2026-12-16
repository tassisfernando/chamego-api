package com.tassisfernando.chamegoapi.infrastructure.notificacao;

import com.tassisfernando.chamegoapi.application.notificacao.SendDailyOwnerDigestUseCase;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Evita segundo e-mail no mesmo dia ({@code America/Sao_Paulo}) quando o cron dispara de novo.
 * Estado em memória (instância única no Render Free).
 */
@Component
public class DailyDigestEnvioIdempotencia {

    public static final String MENSAGEM_JA_ENVIADO = "Resumo diário de hoje já foi enviado.";

    private final AtomicReference<LocalDate> ultimoDiaComEmailEntregue = new AtomicReference<>();

    public boolean jaEnviadoComSucessoEm(LocalDate diaOperacao) {
        return diaOperacao != null && diaOperacao.equals(ultimoDiaComEmailEntregue.get());
    }

    public boolean jaEnviadoComSucessoHoje() {
        return jaEnviadoComSucessoEm(LocalDate.now(SendDailyOwnerDigestUseCase.FUSO_OPERACAO));
    }

    public void registrarEnvioEmailSucesso(LocalDate diaOperacao) {
        if (diaOperacao != null) {
            ultimoDiaComEmailEntregue.set(diaOperacao);
        }
    }

    public void reiniciarParaTestes() {
        ultimoDiaComEmailEntregue.set(null);
    }
}