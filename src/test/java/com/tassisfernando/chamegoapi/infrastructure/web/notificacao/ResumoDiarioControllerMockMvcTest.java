package com.tassisfernando.chamegoapi.infrastructure.web.notificacao;

import com.tassisfernando.chamegoapi.application.notificacao.SendDailyOwnerDigestUseCase;
import com.tassisfernando.chamegoapi.infrastructure.notificacao.DailyDigestAsyncDispatcher;
import com.tassisfernando.chamegoapi.infrastructure.notificacao.DailyDigestEnvioIdempotencia;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class ResumoDiarioControllerMockMvcTest {

  private static final String TRIGGER = "/api/notifications/daily-digest/trigger";

  @Mock
  SendDailyOwnerDigestUseCase sendDailyOwnerDigestUseCase;

  @Mock
  DailyDigestAsyncDispatcher dailyDigestAsyncDispatcher;

  DailyDigestEnvioIdempotencia envioIdempotencia;

  MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    envioIdempotencia = new DailyDigestEnvioIdempotencia();
    envioIdempotencia.reiniciarParaTestes();
    mockMvc = MockMvcBuilders.standaloneSetup(
            new ResumoDiarioController(
                sendDailyOwnerDigestUseCase, dailyDigestAsyncDispatcher, envioIdempotencia))
        .build();
  }

  @Test
  void modoPadraoRetorna202EDisparaAssincrono() throws Exception {
    mockMvc.perform(post(TRIGGER))
        .andExpect(status().isAccepted())
        .andExpect(jsonPath("$.assincrono").value(true));

    verify(dailyDigestAsyncDispatcher).dispararEmBackground(false);
    verify(sendDailyOwnerDigestUseCase, never()).executar();
  }

  @Test
  void syncTrueExecutaUseCaseERetorna200() throws Exception {
    var resultado = new SendDailyOwnerDigestUseCase.Resultado(
        LocalDate.of(2025, 12, 15), 2, 1, true, true, "email", "maressa@example.com", false, null);
    when(sendDailyOwnerDigestUseCase.executar(true)).thenReturn(resultado);

    mockMvc.perform(post(TRIGGER).param("sync", "true"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.assincrono").value(false))
        .andExpect(jsonPath("$.entreguePorEmail").value(true));

    verify(sendDailyOwnerDigestUseCase).executar(true);
    verify(dailyDigestAsyncDispatcher, never()).dispararEmBackground(false);
  }

  @Test
  void jaEnviadoHojeRetorna200SemDispararAsync() throws Exception {
    envioIdempotencia.registrarEnvioEmailSucesso(LocalDate.now(SendDailyOwnerDigestUseCase.FUSO_OPERACAO));

    mockMvc.perform(post(TRIGGER))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.resumoJaEnviadoHoje").value(true))
        .andExpect(jsonPath("$.mensagem").value(DailyDigestEnvioIdempotencia.MENSAGEM_JA_ENVIADO));

    verify(dailyDigestAsyncDispatcher, never()).dispararEmBackground(false);
  }
}