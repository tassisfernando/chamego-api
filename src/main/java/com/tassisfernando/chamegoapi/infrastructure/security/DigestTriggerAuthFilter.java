package com.tassisfernando.chamegoapi.infrastructure.security;

import com.tassisfernando.chamegoapi.infrastructure.config.ChamegoDigestNotificacaoProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Rota {@code POST …/daily-digest/trigger} é {@code permitAll()} (sem exigir JWT). Este filtro valida
 * {@code X-Cron-Secret} quando {@code CRON_SECRET} está configurado; o painel usa JWT + {@code ?sync=true}.
 */
@Component
public class DigestTriggerAuthFilter extends OncePerRequestFilter {

    private final ChamegoDigestNotificacaoProperties digestProperties;

    public DigestTriggerAuthFilter(ChamegoDigestNotificacaoProperties digestProperties) {
        this.digestProperties = digestProperties;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        if (!DigestCronSecretSupport.isDigestTriggerPost(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            filterChain.doFilter(request, response);
            return;
        }

        String esperado = digestProperties.cronSecret();
        if (esperado == null || esperado.isBlank()) {
            filterChain.doFilter(request, response);
            return;
        }

        String informado = request.getHeader(DigestCronSecretSupport.HEADER_CRON_SECRET);
        if (DigestCronSecretSupport.segredoValido(esperado, informado)) {
            var cronAuth = new UsernamePasswordAuthenticationToken(
                    "cron-digest", null, List.of(new SimpleGrantedAuthority("ROLE_CRON_DIGEST")));
            SecurityContextHolder.getContext().setAuthentication(cronAuth);
            filterChain.doFilter(request, response);
            return;
        }

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setCharacterEncoding("UTF-8");
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter()
                .write(
                        "{\"mensagem\":\"Cabeçalho X-Cron-Secret inválido ou ausente. Configure o mesmo valor de CRON_SECRET no cron-job.org.\"}");
    }
}