package com.tassisfernando.chamegoapi.infrastructure.notificacao;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tassisfernando.chamegoapi.infrastructure.config.ChamegoDigestNotificacaoProperties;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EmailDailyDigestAdapterTest {

    private static final String EMAIL_PROP = "maressa@chamego.test";
    private static final String FROM = "Chamego <onboarding@resend.dev>";
    private static final ObjectMapper JSON = new ObjectMapper();

    @Test
    void registraNoLogQuandoApiKeyVazia() {
        var digest = new ChamegoDigestNotificacaoProperties(true, "Maressa", EMAIL_PROP, "", FROM, "");
        var adapter = new EmailDailyDigestAdapter(digest, RestClient.builder().build());

        assertFalse(adapter.enviarResumo(EMAIL_PROP, "Assunto", "Corpo", "<p>HTML</p>"));
    }

    @Test
    void enviaPayloadResendComHeadersEHtml() throws Exception {
        AtomicReference<String> authorization = new AtomicReference<>();
        AtomicReference<String> contentType = new AtomicReference<>();
        AtomicReference<String> corpo = new AtomicReference<>();
        HttpServer servidor = servidorFake((exchange) -> {
            authorization.set(exchange.getRequestHeaders().getFirst("Authorization"));
            contentType.set(exchange.getRequestHeaders().getFirst("Content-Type"));
            corpo.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            byte[] resposta = "{\"id\":\"email_123\"}".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, resposta.length);
            exchange.getResponseBody().write(resposta);
            exchange.close();
        });
        try {
            var digest =
                    new ChamegoDigestNotificacaoProperties(true, "Maressa", EMAIL_PROP, "re_test_key", FROM, "");
            var client = RestClient.builder().baseUrl(baseUrl(servidor)).build();
            var adapter = new EmailDailyDigestAdapter(digest, client);
            String html = "<p>Resumo com tel: 31988887777</p>";

            assertTrue(adapter.enviarResumo(EMAIL_PROP, "Resumo Diário Chamego", "Corpo", html));

            assertEquals("Bearer re_test_key", authorization.get());
            assertTrue(contentType.get().startsWith("application/json"));
            JsonNode json = JSON.readTree(corpo.get());
            assertEquals(FROM, json.get("from").asText());
            assertEquals(EMAIL_PROP, json.get("to").get(0).asText());
            assertEquals("Resumo Diário Chamego", json.get("subject").asText());
            assertTrue(json.get("html").asText().contains("tel: 31988887777"));
        } finally {
            servidor.stop(0);
        }
    }

    @Test
    void naoPropagaFalhaDaApiResend() throws Exception {
        HttpServer servidor = servidorFake((exchange) -> {
            byte[] resposta = "{\"message\":\"Invalid API key\"}".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(403, resposta.length);
            exchange.getResponseBody().write(resposta);
            exchange.close();
        });
        try {
            var digest =
                    new ChamegoDigestNotificacaoProperties(true, "Maressa", EMAIL_PROP, "re_invalid", FROM, "");
            var client = RestClient.builder().baseUrl(baseUrl(servidor)).build();
            var adapter = new EmailDailyDigestAdapter(digest, client);

            assertFalse(adapter.enviarResumo("destino@gmail.com", "Assunto", "Corpo", "<p>x</p>"));
        } finally {
            servidor.stop(0);
        }
    }

    private static HttpServer servidorFake(com.sun.net.httpserver.HttpHandler handler) throws IOException {
        HttpServer servidor = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        servidor.createContext("/emails", handler);
        servidor.start();
        return servidor;
    }

    private static String baseUrl(HttpServer servidor) {
        return "http://localhost:" + servidor.getAddress().getPort();
    }
}
