package com.tassisfernando.chamegoapi.infrastructure.security;

import com.tassisfernando.chamegoapi.infrastructure.config.ChamegoDigestNotificacaoProperties;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@org.junit.jupiter.api.extension.ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class DigestTriggerAuthFilterTest {

  private static final String TRIGGER = "/api/notifications/daily-digest/trigger";

  DigestTriggerAuthFilter filter;

  @BeforeEach
  void setUp() {
    var props = new ChamegoDigestNotificacaoProperties(
        true, "Maressa", "a@b.com", "", "Chamego <onboarding@resend.dev>", "cron-test-secret");
    filter = new DigestTriggerAuthFilter(props);
    SecurityContextHolder.clearContext();
  }

  @Test
  void secretValidoAutenticaECedeParaController() throws ServletException, IOException {
    var request = post(TRIGGER)
        .header(DigestCronSecretSupport.HEADER_CRON_SECRET, "cron-test-secret")
        .buildRequest(null);
    var response = new MockHttpServletResponse();
    var chain = new MockFilterChain();

    filter.doFilter(request, response, chain);

    assertThat(response.getStatus()).isEqualTo(200);
    assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();
    assertThat(SecurityContextHolder.getContext().getAuthentication().getAuthorities())
        .anyMatch(a -> "ROLE_CRON_DIGEST".equals(a.getAuthority()));
  }

  @Test
  void secretInvalidoRetorna401() throws ServletException, IOException {
    var request = post(TRIGGER)
        .header(DigestCronSecretSupport.HEADER_CRON_SECRET, "errado")
        .buildRequest(null);
    var response = new MockHttpServletResponse();
    var chain = new MockFilterChain();

    filter.doFilter(request, response, chain);

    assertThat(response.getStatus()).isEqualTo(401);
    assertThat(response.getContentAsString()).contains("X-Cron-Secret");
    assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
  }

  @Test
  void jwtJaAutenticadoNaoExigeSecret() throws ServletException, IOException {
    SecurityContextHolder.getContext()
        .setAuthentication(new UsernamePasswordAuthenticationToken(
            "admin", null, List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));
    var request = post(TRIGGER).buildRequest(null);
    var response = new MockHttpServletResponse();
    var chain = new MockFilterChain();

    filter.doFilter(request, response, chain);

    assertThat(response.getStatus()).isEqualTo(200);
  }

  @Test
  void outrasRotasIgnoramFiltro() throws ServletException, IOException {
    var request = new MockHttpServletRequest("POST", "/api/clientes");
    var response = new MockHttpServletResponse();
    var chain = new MockFilterChain();

    filter.doFilter(request, response, chain);

    assertThat(response.getStatus()).isEqualTo(200);
    assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
  }
}