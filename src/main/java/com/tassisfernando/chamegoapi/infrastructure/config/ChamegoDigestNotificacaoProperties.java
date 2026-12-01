package com.tassisfernando.chamegoapi.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "chamego.notificacao.digest")
public record ChamegoDigestNotificacaoProperties(
        boolean emailEnabled,
        boolean whatsappEnabled,
        String ownerEmail,
        String resendApiKey,
        String resendFromEmail) {

    public ChamegoDigestNotificacaoProperties {
        if (ownerEmail == null || ownerEmail.isBlank()) {
            ownerEmail = "tsfernando72@gmail.com";
        }
        if (resendApiKey == null) {
            resendApiKey = "";
        }
        if (resendFromEmail == null || resendFromEmail.isBlank()) {
            resendFromEmail = "Chamego <onboarding@resend.dev>";
        }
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