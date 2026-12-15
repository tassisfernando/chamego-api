package com.tassisfernando.chamegoapi.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "chamego.notificacao.digest")
public record ChamegoDigestNotificacaoProperties(
        boolean enabled,
        String ownerName,
        String ownerEmail,
        String resendApiKey,
        String resendFromEmail,
        String cronSecret) {

    public ChamegoDigestNotificacaoProperties {
        if (ownerName == null || ownerName.isBlank()) {
            ownerName = "Maressa";
        }
        if (ownerEmail == null) {
            ownerEmail = "";
        }
        if (resendApiKey == null) {
            resendApiKey = "";
        }
        if (resendFromEmail == null || resendFromEmail.isBlank()) {
            resendFromEmail = "Chamego <onboarding@resend.dev>";
        }
        if (cronSecret == null) {
            cronSecret = "";
        } else {
            cronSecret = cronSecret.trim();
        }
    }

    public boolean usaCronExterno() {
        return !cronSecret.isBlank();
    }

    public boolean emailHabilitado() {
        return enabled;
    }

    public String nomeProprietaria() {
        return ownerName.trim();
    }

    public String emailProprietaria() {
        return ownerEmail.trim();
    }

    public String resendApiKey() {
        return resendApiKey.trim();
    }

    public String resendFromEmail() {
        return resendFromEmail.trim();
    }
}
