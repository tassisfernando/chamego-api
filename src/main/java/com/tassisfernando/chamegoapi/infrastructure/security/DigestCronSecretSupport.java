package com.tassisfernando.chamegoapi.infrastructure.security;

import jakarta.servlet.http.HttpServletRequest;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public final class DigestCronSecretSupport {

    public static final String HEADER_CRON_SECRET = "X-Cron-Secret";

    /** Rotas expostas pelo {@code ResumoDiarioController} (sem prefixo de servlet). */
    public static final String TRIGGER_PATH_API = "/api/notifications/daily-digest/trigger";

    public static final String TRIGGER_PATH_LEGACY = "/notifications/daily-digest/trigger";

    public static final String[] TRIGGER_POST_PATHS = {TRIGGER_PATH_API, TRIGGER_PATH_LEGACY};

    private DigestCronSecretSupport() {}

    public static boolean isDigestTriggerPost(HttpServletRequest request) {
        if (request == null || !"POST".equalsIgnoreCase(request.getMethod())) {
            return false;
        }
        String uri = request.getRequestURI();
        if (uri == null) {
            return false;
        }
        return uri.endsWith("/daily-digest/trigger")
                || uri.endsWith("/notifications/daily-digest/trigger")
                || uri.endsWith("/api/notifications/daily-digest/trigger");
    }

    public static boolean segredoValido(String esperado, String informado) {
        if (esperado == null || esperado.isBlank() || informado == null || informado.isBlank()) {
            return false;
        }
        byte[] a = esperado.trim().getBytes(StandardCharsets.UTF_8);
        byte[] b = informado.trim().getBytes(StandardCharsets.UTF_8);
        if (a.length != b.length) {
            MessageDigest.isEqual(a, a);
            return false;
        }
        return MessageDigest.isEqual(a, b);
    }
}