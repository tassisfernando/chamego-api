package com.tassisfernando.chamegoapi.infrastructure.security;

import jakarta.servlet.http.HttpServletRequest;

public final class PublicEndpointSupport {

    public static final String PING_PATH = "/api/ping";

    private PublicEndpointSupport() {}

    public static boolean isPingGet(HttpServletRequest request) {
        if (request == null || !"GET".equalsIgnoreCase(request.getMethod())) {
            return false;
        }
        String uri = request.getRequestURI();
        return PING_PATH.equals(uri);
    }
}