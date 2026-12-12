package com.tassisfernando.chamegoapi.infrastructure.web.notificacao;

import com.tassisfernando.chamegoapi.application.notificacao.SendDailyOwnerDigestUseCase;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping({"/api/notifications/daily-digest", "/notifications/daily-digest"})
public class ResumoDiarioController {

    private final SendDailyOwnerDigestUseCase sendDailyOwnerDigestUseCase;

    public ResumoDiarioController(SendDailyOwnerDigestUseCase sendDailyOwnerDigestUseCase) {
        this.sendDailyOwnerDigestUseCase = sendDailyOwnerDigestUseCase;
    }

    @PostMapping("/trigger")
    public Map<String, Object> disparar() {
        var resultado = sendDailyOwnerDigestUseCase.executar();
        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("dataReferencia", resultado.data().toString());
        corpo.put("aniversariantes", resultado.aniversariantes());
        corpo.put("entregas", resultado.entregas());
        corpo.put("notificacaoEnviada", resultado.notificacaoEnviada());
        corpo.put("entreguePorEmail", resultado.entreguePorEmail());
        corpo.put("canal", resultado.canal());
        corpo.put("emailDestino", resultado.emailDestino());
        return corpo;
    }
}
