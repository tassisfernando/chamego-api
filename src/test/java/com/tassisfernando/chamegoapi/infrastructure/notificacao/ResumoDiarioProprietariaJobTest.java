package com.tassisfernando.chamegoapi.infrastructure.notificacao;

import com.tassisfernando.chamegoapi.application.notificacao.SendDailyOwnerDigestUseCase;
import com.tassisfernando.chamegoapi.infrastructure.config.ChamegoDigestNotificacaoProperties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResumoDiarioProprietariaJobTest {

    @Mock
    SendDailyOwnerDigestUseCase sendDailyOwnerDigestUseCase;

    @Mock
    ChamegoDigestNotificacaoProperties digestProperties;

    @InjectMocks
    ResumoDiarioProprietariaJob job;

    @Test
    void naoExecutaQuandoCronExternoConfigurado() {
        when(digestProperties.usaCronExterno()).thenReturn(true);

        job.enviarResumoDasSete();

        verify(sendDailyOwnerDigestUseCase, never()).executar();
        verify(digestProperties, never()).emailHabilitado();
    }
}