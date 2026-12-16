package com.tassisfernando.chamegoapi.application.notificacao;

import com.tassisfernando.chamegoapi.application.cliente.AniversarianteResumo;
import com.tassisfernando.chamegoapi.application.cliente.ListarPainelAniversariantesUseCase;
import com.tassisfernando.chamegoapi.application.cliente.PainelAniversariantes;
import com.tassisfernando.chamegoapi.application.pedido.EntregaAgendadaResumo;
import com.tassisfernando.chamegoapi.application.pedido.ListarEntregasAgendadasUseCase;
import com.tassisfernando.chamegoapi.application.pedido.PainelEntregas;
import com.tassisfernando.chamegoapi.domain.pedido.StatusEntrega;
import com.tassisfernando.chamegoapi.domain.pedido.StatusPagamento;
import com.tassisfernando.chamegoapi.domain.pedido.StatusPedido;
import com.tassisfernando.chamegoapi.infrastructure.config.ChamegoDigestNotificacaoProperties;
import com.tassisfernando.chamegoapi.infrastructure.notificacao.DailyDigestEnvioIdempotencia;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SendDailyOwnerDigestUseCaseTest {

    private static final String EMAIL_PROP = "maressa@chamego.test";

    private final LocalDate hoje = LocalDate.of(2026, 11, 24);

    @Mock
    private ListarPainelAniversariantesUseCase listarPainelAniversariantesUseCase;
    @Mock
    private ListarEntregasAgendadasUseCase listarEntregasAgendadasUseCase;
    @Mock
    private EmailNotificationPort emailNotificationPort;
    @Mock
    private DestinoResumoDiarioPort destinoResumoDiarioPort;

    private DailyDigestEnvioIdempotencia envioIdempotencia;

    private SendDailyOwnerDigestUseCase useCase;

    @BeforeEach
    void setUp() {
        envioIdempotencia = new DailyDigestEnvioIdempotencia();
        envioIdempotencia.reiniciarParaTestes();
        useCase = useCaseComEmail(true);
        lenient().when(destinoResumoDiarioPort.nomeProprietaria()).thenReturn("Maressa");
        lenient().when(destinoResumoDiarioPort.emailProprietaria()).thenReturn(EMAIL_PROP);
    }

    private SendDailyOwnerDigestUseCase useCaseComEmail(boolean habilitado) {
        return new SendDailyOwnerDigestUseCase(
                listarPainelAniversariantesUseCase,
                listarEntregasAgendadasUseCase,
                emailNotificationPort,
                destinoResumoDiarioPort,
                new ChamegoDigestNotificacaoProperties(
                        habilitado,
                        "Maressa",
                        EMAIL_PROP,
                        "re_test",
                        "Chamego <onboarding@resend.dev>",
                        ""),
                envioIdempotencia);
    }

    @Test
    void enviaEmailComAniversariosEEntregasDeHojeEProximos() {
        when(listarPainelAniversariantesUseCase.executar(hoje))
                .thenReturn(new PainelAniversariantes(
                        List.of(
                                aniversario("Helena", "31988887777", 0, true),
                                aniversario("Bia", "31977776666", 4, false)),
                        List.of(aniversario("Ana", null, -3, false))));
        when(listarEntregasAgendadasUseCase.executar(hoje, 7))
                .thenReturn(new PainelEntregas(List.of(entrega(hoje, 0)), List.of(entrega(hoje.plusDays(2), 2))));
        when(emailNotificationPort.enviarResumo(any(), any(), any(), any())).thenReturn(true);

        var resultado = useCase.executar(hoje);

        assertTrue(resultado.notificacaoEnviada());
        assertTrue(resultado.entreguePorEmail());
        assertEquals("EMAIL", resultado.canal());
        assertEquals(3, resultado.aniversariantes());
        assertEquals(2, resultado.entregas());
        assertEquals(EMAIL_PROP, resultado.emailDestino());

        ArgumentCaptor<String> html = ArgumentCaptor.forClass(String.class);
        verify(emailNotificationPort).enviarResumo(eq(EMAIL_PROP), anyString(), anyString(), html.capture());
        assertTrue(html.getValue().contains("Helena"));
        assertTrue(html.getValue().contains("Bia"));
        assertTrue(html.getValue().contains("Ana"));
        assertTrue(html.getValue().contains("Próximas Entregas"));
        assertTrue(html.getValue().contains("https://wa.me/"));
        assertTrue(html.getValue().contains("Chamar no WhatsApp"));
    }

    @Test
    void mantemCanalEmailMesmoSemEntregaReal() {
        when(listarPainelAniversariantesUseCase.executar(hoje))
                .thenReturn(new PainelAniversariantes(
                        List.of(aniversario("Helena", "31988887777", 0, true)), List.of()));
        when(listarEntregasAgendadasUseCase.executar(hoje, 7)).thenReturn(new PainelEntregas(List.of(), List.of()));
        when(emailNotificationPort.enviarResumo(any(), any(), any(), any())).thenReturn(false);

        var resultado = useCase.executar(hoje);

        assertTrue(resultado.notificacaoEnviada());
        assertFalse(resultado.entreguePorEmail());
        assertEquals("EMAIL", resultado.canal());
    }

    @Test
    void naoEnviaQuandoPainelEstaVazio() {
        when(listarPainelAniversariantesUseCase.executar(hoje))
                .thenReturn(new PainelAniversariantes(List.of(), List.of()));
        when(listarEntregasAgendadasUseCase.executar(eq(hoje), anyInt()))
                .thenReturn(new PainelEntregas(List.of(), List.of()));

        var resultado = useCase.executar(hoje);

        assertFalse(resultado.notificacaoEnviada());
        verify(emailNotificationPort, never()).enviarResumo(any(), any(), any(), any());
    }

    @Test
    void naoReenviaNoMesmoDiaSemIgnorarIdempotencia() {
        when(listarPainelAniversariantesUseCase.executar(hoje))
                .thenReturn(new PainelAniversariantes(
                        List.of(aniversario("Helena", "31988887777", 0, true)), List.of()));
        when(listarEntregasAgendadasUseCase.executar(hoje, 7)).thenReturn(new PainelEntregas(List.of(), List.of()));
        when(emailNotificationPort.enviarResumo(any(), any(), any(), any())).thenReturn(true);

        useCase.executar(hoje, false);
        var segunda = useCase.executar(hoje, false);

        assertTrue(segunda.resumoJaEnviadoHoje());
        assertEquals(DailyDigestEnvioIdempotencia.MENSAGEM_JA_ENVIADO, segunda.mensagem());
        verify(emailNotificationPort, org.mockito.Mockito.times(1)).enviarResumo(any(), any(), any(), any());
    }

    @Test
    void permiteReenvioManualComIgnorarIdempotencia() {
        when(listarPainelAniversariantesUseCase.executar(hoje))
                .thenReturn(new PainelAniversariantes(
                        List.of(aniversario("Helena", "31988887777", 0, true)), List.of()));
        when(listarEntregasAgendadasUseCase.executar(hoje, 7)).thenReturn(new PainelEntregas(List.of(), List.of()));
        when(emailNotificationPort.enviarResumo(any(), any(), any(), any())).thenReturn(true);

        useCase.executar(hoje, false);
        var reenvio = useCase.executar(hoje, true);

        assertFalse(reenvio.resumoJaEnviadoHoje());
        verify(emailNotificationPort, org.mockito.Mockito.times(2)).enviarResumo(any(), any(), any(), any());
    }

    @Test
    void naoDisparaResendQuandoEmailDesativado() {
        useCase = useCaseComEmail(false);
        when(listarPainelAniversariantesUseCase.executar(hoje))
                .thenReturn(new PainelAniversariantes(
                        List.of(aniversario("Helena", "31988887777", 0, true)), List.of()));
        when(listarEntregasAgendadasUseCase.executar(hoje, 7)).thenReturn(new PainelEntregas(List.of(), List.of()));

        var resultado = useCase.executar(hoje);

        assertTrue(resultado.notificacaoEnviada());
        assertFalse(resultado.entreguePorEmail());
        assertEquals("DESATIVADO", resultado.canal());
        verify(emailNotificationPort, never()).enviarResumo(any(), any(), any(), any());
    }

    private static AniversarianteResumo aniversario(String nome, String telefone, int dias, boolean hoje) {
        return new AniversarianteResumo(
                UUID.randomUUID(), nome, telefone, LocalDate.of(1990, 1, 1), dias, hoje);
    }

    private static EntregaAgendadaResumo entrega(LocalDate data, int dias) {
        return new EntregaAgendadaResumo(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Lia",
                "31999990000",
                data,
                StatusPedido.CONFIRMADO,
                "2× Lavanda",
                new BigDecimal("65.80"),
                StatusEntrega.PENDENTE,
                StatusPagamento.PENDENTE,
                dias == 0,
                dias);
    }
}
