package com.tassisfernando.chamegoapi.infrastructure.notificacao;

import com.tassisfernando.chamegoapi.application.notificacao.EmailNotificationPort;
import com.tassisfernando.chamegoapi.infrastructure.config.ChamegoDigestNotificacaoProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class EmailDailyDigestAdapter implements EmailNotificationPort {

    private static final Logger LOG = LoggerFactory.getLogger(EmailDailyDigestAdapter.class);
    private static final String RESEND_API_BASE = "https://api.resend.com";

    private final ChamegoDigestNotificacaoProperties digestProperties;
    private final RestClient restClient;

    @Autowired
    public EmailDailyDigestAdapter(ChamegoDigestNotificacaoProperties digestProperties) {
        this(digestProperties, RestClient.builder().baseUrl(RESEND_API_BASE).build());
    }

    EmailDailyDigestAdapter(ChamegoDigestNotificacaoProperties digestProperties, RestClient restClient) {
        this.digestProperties = digestProperties;
        this.restClient = restClient;
    }

    @Override
    public boolean enviarResumo(String destino, String assunto, String textoPlano, String corpoHtml) {
        if (destino == null || destino.isBlank()) {
            LOG.warn("Resumo diário sem OWNER_NOTIFICATION_EMAIL — registrando no log.");
            LOG.info("{}\n{}", assunto, textoPlano);
            return false;
        }
        if (digestProperties.resendApiKey().isBlank()) {
            LOG.warn(
                    "Resend não configurado (RESEND_API_KEY vazio). Resumo para {} ficou no log.",
                    mascararEmail(destino));
            LOG.info("Assunto: {}\n\n{}\n\n--- HTML ---\n{}", assunto, textoPlano, corpoHtml);
            return false;
        }
        try {
            Map<String, Object> corpo = montarCorpo(destino, assunto, corpoHtml);
            restClient
                    .post()
                    .uri("/emails")
                    .header("Authorization", "Bearer " + digestProperties.resendApiKey())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(corpo)
                    .retrieve()
                    .toBodilessEntity();
            LOG.info("Resumo diário enviado por e-mail para {}.", mascararEmail(destino));
            return true;
        } catch (RestClientResponseException ex) {
            LOG.error(
                    "Falha ao enviar resumo via Resend: HTTP {} — {}",
                    ex.getStatusCode().value(),
                    ex.getResponseBodyAsString());
            LOG.info("Conteúdo não entregue:\n{}", textoPlano);
            return false;
        } catch (Exception ex) {
            LOG.error("Falha ao enviar resumo via Resend para {}: {}", mascararEmail(destino), ex.getMessage());
            LOG.info("Conteúdo não entregue:\n{}", textoPlano);
            return false;
        }
    }

    private Map<String, Object> montarCorpo(String destino, String assunto, String corpoHtml) {
        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("from", digestProperties.resendFromEmail());
        corpo.put("to", List.of(destino.trim()));
        corpo.put("subject", assunto);
        corpo.put("html", corpoHtml);
        return corpo;
    }

    private static String mascararEmail(String email) {
        int arroba = email.indexOf('@');
        if (arroba <= 1) {
            return "****";
        }
        return email.substring(0, 2) + "****" + email.substring(arroba);
    }
}