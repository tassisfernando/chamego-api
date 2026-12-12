package com.tassisfernando.chamegoapi.application.notificacao;

import com.tassisfernando.chamegoapi.application.cliente.AniversarianteResumo;
import com.tassisfernando.chamegoapi.application.cliente.ListarPainelAniversariantesUseCase;
import com.tassisfernando.chamegoapi.application.pedido.EntregaAgendadaResumo;
import com.tassisfernando.chamegoapi.application.pedido.ListarEntregasAgendadasUseCase;
import com.tassisfernando.chamegoapi.infrastructure.config.ChamegoDigestNotificacaoProperties;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Service
public class SendDailyOwnerDigestUseCase {

    public static final ZoneId FUSO_OPERACAO = ZoneId.of("America/Sao_Paulo");

    private final ListarPainelAniversariantesUseCase listarPainelAniversariantesUseCase;
    private final ListarEntregasAgendadasUseCase listarEntregasAgendadasUseCase;
    private final EmailNotificationPort emailNotificationPort;
    private final DestinoResumoDiarioPort destinoResumoDiarioPort;
    private final ChamegoDigestNotificacaoProperties digestProperties;

    public SendDailyOwnerDigestUseCase(
            ListarPainelAniversariantesUseCase listarPainelAniversariantesUseCase,
            ListarEntregasAgendadasUseCase listarEntregasAgendadasUseCase,
            EmailNotificationPort emailNotificationPort,
            DestinoResumoDiarioPort destinoResumoDiarioPort,
            ChamegoDigestNotificacaoProperties digestProperties) {
        this.listarPainelAniversariantesUseCase = listarPainelAniversariantesUseCase;
        this.listarEntregasAgendadasUseCase = listarEntregasAgendadasUseCase;
        this.emailNotificationPort = emailNotificationPort;
        this.destinoResumoDiarioPort = destinoResumoDiarioPort;
        this.digestProperties = digestProperties;
    }

    @Transactional(readOnly = true)
    public Resultado executar() {
        return executar(LocalDate.now(FUSO_OPERACAO));
    }

    @Transactional(readOnly = true)
    public Resultado executar(LocalDate referencia) {
        var painelAniversarios = listarPainelAniversariantesUseCase.executar(referencia);
        var painelEntregas = listarEntregasAgendadasUseCase.executar(
                referencia, ListarEntregasAgendadasUseCase.HORIZONTE_PADRAO_DIAS);

        List<MensagemResumoDiarioProprietaria.AniversarianteLinha> hoje = painelAniversarios.proximos().stream()
                .filter(a -> a.hoje() || a.diasAteAniversario() == 0)
                .map(SendDailyOwnerDigestUseCase::linhaAniversario)
                .toList();
        List<MensagemResumoDiarioProprietaria.AniversarianteLinha> proximos = painelAniversarios.proximos().stream()
                .filter(a -> a.diasAteAniversario() > 0)
                .map(SendDailyOwnerDigestUseCase::linhaAniversario)
                .toList();
        List<MensagemResumoDiarioProprietaria.AniversarianteLinha> recentes = painelAniversarios.ultimos().stream()
                .map(SendDailyOwnerDigestUseCase::linhaAniversario)
                .toList();
        List<MensagemResumoDiarioProprietaria.EntregaLinha> entregasHoje = painelEntregas.hoje().stream()
                .map(SendDailyOwnerDigestUseCase::linhaEntrega)
                .toList();
        List<MensagemResumoDiarioProprietaria.EntregaLinha> entregasProximas = painelEntregas.proximas().stream()
                .map(SendDailyOwnerDigestUseCase::linhaEntrega)
                .toList();

        var conteudo = new MensagemResumoDiarioProprietaria.Conteudo(
                hoje, proximos, recentes, entregasHoje, entregasProximas);
        String emailDestino = destinoResumoDiarioPort.emailProprietaria();
        var texto = MensagemResumoDiarioProprietaria.montar(
                destinoResumoDiarioPort.nomeProprietaria(), referencia, conteudo);
        if (texto.isEmpty()) {
            return new Resultado(
                    referencia,
                    conteudo.totalAniversariantes(),
                    conteudo.totalEntregas(),
                    false,
                    false,
                    "NENHUM",
                    emailDestino);
        }

        if (!digestProperties.emailHabilitado()) {
            return new Resultado(
                    referencia,
                    conteudo.totalAniversariantes(),
                    conteudo.totalEntregas(),
                    true,
                    false,
                    "DESATIVADO",
                    emailDestino);
        }

        String assunto = MensagemResumoDiarioProprietaria.assunto(referencia);
        String html = MensagemResumoDiarioProprietaria.montarHtml(
                        destinoResumoDiarioPort.nomeProprietaria(), referencia, conteudo)
                .orElse(texto.get());
        boolean entregueEmail = emailNotificationPort.enviarResumo(emailDestino, assunto, texto.get(), html);

        return new Resultado(
                referencia,
                conteudo.totalAniversariantes(),
                conteudo.totalEntregas(),
                true,
                entregueEmail,
                "EMAIL",
                emailDestino);
    }

    private static MensagemResumoDiarioProprietaria.AniversarianteLinha linhaAniversario(AniversarianteResumo item) {
        return new MensagemResumoDiarioProprietaria.AniversarianteLinha(
                item.nome(), item.telefone(), item.diasAteAniversario());
    }

    private static MensagemResumoDiarioProprietaria.EntregaLinha linhaEntrega(EntregaAgendadaResumo item) {
        return new MensagemResumoDiarioProprietaria.EntregaLinha(
                item.id(),
                item.clienteNome(),
                item.clienteTelefone(),
                item.dataEntrega(),
                item.resumoItens(),
                item.valorTotal(),
                item.diasAteEntrega(),
                item.statusPagamento());
    }

    public record Resultado(
            LocalDate data,
            int aniversariantes,
            int entregas,
            boolean notificacaoEnviada,
            boolean entreguePorEmail,
            String canal,
            String emailDestino) {}
}
