package com.tassisfernando.chamegoapi.application.notificacao;

import com.tassisfernando.chamegoapi.domain.pedido.StatusPagamento;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MensagemResumoDiarioProprietariaTest {

    private final LocalDate hoje = LocalDate.of(2026, 11, 24);
    private final UUID pedidoId = UUID.fromString("1e2f0957-1846-491b-ab83-36f036a6294a");

    @Test
    void incluiSecoesDeHojeProximosERecentes() {
        var conteudo = new MensagemResumoDiarioProprietaria.Conteudo(
                List.of(new MensagemResumoDiarioProprietaria.AniversarianteLinha("Helena", "31988887777", 0)),
                List.of(new MensagemResumoDiarioProprietaria.AniversarianteLinha("Bia", "31977776666", 3)),
                List.of(new MensagemResumoDiarioProprietaria.AniversarianteLinha("Ana", null, -2)),
                List.of(entrega(hoje, 0, StatusPagamento.PAGO)),
                List.of(entrega(hoje.plusDays(2), 2, StatusPagamento.PENDENTE)));

        Optional<String> mensagem = MensagemResumoDiarioProprietaria.montar("Maressa", hoje, conteudo);

        assertTrue(mensagem.isPresent());
        String texto = mensagem.get();
        assertTrue(texto.startsWith("Bom dia, Maressa! 🕯️✨ Aqui está o resumo da Chamego para 24/11:"));
        assertTrue(texto.contains("Aniversariantes de hoje:"));
        assertTrue(texto.contains("• Helena — (31) 98888-7777 (hoje)"));
        assertTrue(texto.contains("Próximos aniversários (até 30 dias):"));
        assertTrue(texto.contains("• Bia — (31) 97777-6666 (em 3 dias)"));
        assertTrue(texto.contains("Aniversários recentes (últimos 15 dias):"));
        assertTrue(texto.contains("• Ana (há 2 dias)"));
        assertTrue(texto.contains("Pedidos / entregas de hoje:"));
        assertTrue(texto.contains("Próximas entregas (até 7 dias):"));
        assertTrue(texto.contains("Pedido #1E2F0957"));
        assertFalse(texto.contains("1e2f0957-1846-491b-ab83-36f036a6294a"));
        assertTrue(texto.contains("2× Lavanda"));
        assertTrue(texto.contains("Pago"));
    }

    @Test
    void omiteSecoesVazias() {
        var conteudo = new MensagemResumoDiarioProprietaria.Conteudo(
                List.of(new MensagemResumoDiarioProprietaria.AniversarianteLinha("Helena", null, 0)),
                List.of(),
                List.of(),
                List.of(),
                List.of());

        String texto = MensagemResumoDiarioProprietaria.montar("Maressa", hoje, conteudo).orElseThrow();
        String html = MensagemResumoDiarioProprietaria.montarHtml("Maressa", hoje, conteudo).orElseThrow();

        assertTrue(texto.contains("Aniversariantes de hoje:"));
        assertFalse(texto.contains("Próximos aniversários"));
        assertFalse(texto.contains("Pedidos / entregas"));
        assertTrue(html.contains("Aniversariantes de Hoje"));
        assertFalse(html.contains("Próximos Aniversários"));
        assertFalse(html.contains("Próximas Entregas"));
    }

    @Test
    void htmlPolidoComTelefoneFormatadoWaMeEIdCurto() {
        var conteudo = new MensagemResumoDiarioProprietaria.Conteudo(
                List.of(new MensagemResumoDiarioProprietaria.AniversarianteLinha("Helena & Cia", "31988887777", 0)),
                List.of(new MensagemResumoDiarioProprietaria.AniversarianteLinha("Bia", "31977776666", 12)),
                List.of(),
                List.of(entrega(hoje, 0, StatusPagamento.PAGO)),
                List.of());

        String html = MensagemResumoDiarioProprietaria.montarHtml("Maressa", hoje, conteudo).orElseThrow();

        assertTrue(html.contains("background-color:#FAF7F2"));
        assertTrue(html.contains("Chamego 🕯️✨"));
        assertTrue(html.contains("Resumo Diário • 24/11"));
        assertTrue(html.contains("Bom dia, <strong>Maressa</strong>!"));
        assertTrue(html.contains("(31) 98888-7777"));
        assertTrue(html.contains("https://wa.me/5531988887777"));
        assertTrue(html.contains("Chamar no WhatsApp"));
        assertTrue(html.contains("Pedido #1E2F0957"));
        assertFalse(html.contains("1e2f0957-1846-491b-ab83-36f036a6294a"));
        assertTrue(html.contains("Pago"));
        assertTrue(html.contains("Helena &amp; Cia"));
        assertTrue(html.contains("Enviado automaticamente pelo sistema de gestão Chamego • 07:00"));
        assertTrue(html.contains("em 12 dias"));
    }

    @Test
    void formatadoresAuxiliares() {
        assertEquals("(31) 98735-4077", MensagemResumoDiarioProprietaria.formatarTelefoneBr("31987354077"));
        assertEquals("(31) 3333-4444", MensagemResumoDiarioProprietaria.formatarTelefoneBr("3133334444"));
        assertEquals("1E2F0957", MensagemResumoDiarioProprietaria.idCurtoPedido(pedidoId));
        assertTrue(MensagemResumoDiarioProprietaria.linkWhatsApp("31987354077", "Oi")
                .startsWith("https://wa.me/5531987354077?text="));
    }

    @Test
    void naoMontaMensagemVazia() {
        var vazio = new MensagemResumoDiarioProprietaria.Conteudo(
                List.of(), List.of(), List.of(), List.of(), List.of());
        assertTrue(MensagemResumoDiarioProprietaria.montar("Maressa", hoje, vazio).isEmpty());
        assertTrue(MensagemResumoDiarioProprietaria.montarHtml("Maressa", hoje, null).isEmpty());
    }

    private MensagemResumoDiarioProprietaria.EntregaLinha entrega(
            LocalDate data, int dias, StatusPagamento statusPagamento) {
        return new MensagemResumoDiarioProprietaria.EntregaLinha(
                pedidoId,
                "Lia",
                "31999990000",
                data,
                "2× Lavanda",
                new BigDecimal("65.80"),
                dias,
                statusPagamento);
    }
}
