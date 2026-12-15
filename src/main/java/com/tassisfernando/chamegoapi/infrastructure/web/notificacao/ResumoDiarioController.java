package com.tassisfernando.chamegoapi.infrastructure.web.notificacao;

import com.tassisfernando.chamegoapi.application.notificacao.SendDailyOwnerDigestUseCase;
import com.tassisfernando.chamegoapi.infrastructure.notificacao.DailyDigestAsyncDispatcher;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping({"/api/notifications/daily-digest", "/notifications/daily-digest"})
public class ResumoDiarioController {

    private final SendDailyOwnerDigestUseCase sendDailyOwnerDigestUseCase;
    private final DailyDigestAsyncDispatcher dailyDigestAsyncDispatcher;

    public ResumoDiarioController(
            SendDailyOwnerDigestUseCase sendDailyOwnerDigestUseCase,
            DailyDigestAsyncDispatcher dailyDigestAsyncDispatcher) {
        this.sendDailyOwnerDigestUseCase = sendDailyOwnerDigestUseCase;
        this.dailyDigestAsyncDispatcher = dailyDigestAsyncDispatcher;
    }

    @PostMapping("/trigger")
    public ResponseEntity<Map<String, Object>> disparar(@RequestParam(defaultValue = "false") boolean sync) {
        if (sync) {
            return ResponseEntity.ok(mapearResultado(sendDailyOwnerDigestUseCase.executar()));
        }

        dailyDigestAsyncDispatcher.dispararEmBackground();
        Map<String, Object> aceito = new LinkedHashMap<>();
        aceito.put(
                "mensagem",
                "Resumo diário aceito para processamento em segundo plano. O e-mail será enviado em breve.");
        aceito.put("assincrono", true);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(aceito);
    }

    private static Map<String, Object> mapearResultado(SendDailyOwnerDigestUseCase.Resultado resultado) {
        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("assincrono", false);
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