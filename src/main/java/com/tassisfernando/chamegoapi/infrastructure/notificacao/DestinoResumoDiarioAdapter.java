package com.tassisfernando.chamegoapi.infrastructure.notificacao;

import com.tassisfernando.chamegoapi.application.notificacao.DestinoResumoDiarioPort;
import com.tassisfernando.chamegoapi.infrastructure.config.ChamegoDigestNotificacaoProperties;
import org.springframework.stereotype.Component;

@Component
public class DestinoResumoDiarioAdapter implements DestinoResumoDiarioPort {

    private final ChamegoDigestNotificacaoProperties properties;

    public DestinoResumoDiarioAdapter(ChamegoDigestNotificacaoProperties properties) {
        this.properties = properties;
    }

    @Override
    public String nomeProprietaria() {
        return properties.nomeProprietaria();
    }

    @Override
    public String emailProprietaria() {
        return properties.emailProprietaria();
    }
}
