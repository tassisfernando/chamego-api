package com.tassisfernando.chamegoapi.infrastructure.web.notificacao;

import com.tassisfernando.chamegoapi.application.notificacao.SendDailyOwnerDigestUseCase;
import com.tassisfernando.chamegoapi.infrastructure.notificacao.DailyDigestAsyncDispatcher;
import com.tassisfernando.chamegoapi.infrastructure.security.DigestCronSecretSupport;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@ActiveProfiles("local")
@TestPropertySource(
        properties = {
            "chamego.notificacao.digest.cron-secret=cron-test-secret",
            "chamego.notificacao.digest.enabled=false"
        })
class ResumoDiarioTriggerSecurityMockMvcTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    SendDailyOwnerDigestUseCase sendDailyOwnerDigestUseCase;

    @MockitoBean
    DailyDigestAsyncDispatcher dailyDigestAsyncDispatcher;

    @Test
    void semAuthorizationComSecretValidoRetorna202() throws Exception {
        mockMvc.perform(
                        post(DigestCronSecretSupport.TRIGGER_PATH_API)
                                .header(DigestCronSecretSupport.HEADER_CRON_SECRET, "cron-test-secret"))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.assincrono").value(true));

        verify(dailyDigestAsyncDispatcher).dispararEmBackground(false);
        verify(sendDailyOwnerDigestUseCase, never()).executar();
    }

    @Test
    void semAuthorizationESemSecretRetorna401() throws Exception {
        mockMvc.perform(post(DigestCronSecretSupport.TRIGGER_PATH_API))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensagem").exists());

        verify(dailyDigestAsyncDispatcher, never()).dispararEmBackground(false);
        verify(sendDailyOwnerDigestUseCase, never()).executar();
    }
}