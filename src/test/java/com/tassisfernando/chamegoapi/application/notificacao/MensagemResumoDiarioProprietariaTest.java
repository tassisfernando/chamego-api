package com.tassisfernando.chamegoapi.application.notificacao;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MensagemResumoDiarioProprietariaTest {

    private final LocalDate hoje = LocalDate.of(2026, 11, 24);

    @Test
    void incluiSecoesDeHojeProximosERecentes() {
        var conteudo = new MensagemResumoDiarioProprietaria.Conteudo(
                List.of(new MensagemResumoDiarioProprietaria.AniversarianteLinha("Helena", "31988887777", 0)),
                List.of(new MensagemResumoDiarioProprietaria.AniversarianteLinha("Bia", "31977776666", 3)),
                List.of(new MensagemResumoDiarioProprietaria.AniversarianteLinha("Ana", null, -2)),
                List.of(entrega(hoje, 0)),
                List.of(entrega(hoje.plusDays(2), 2)));

        Optional<String> mensagem = MensagemResumoDiarioProprietaria.montar("Maressa", hoje, conteudo);

        assertTrue(mensagem.isPresent());
        String texto = mensagem.get();
        assertTrue(texto.startsWith("Bom dia, Maressa! Aqui está o resumo da Chamego para 24/11:"));
        assertTrue(texto.contains("Aniversariantes de hoje:"));
        assertTrue(texto.contains("• Helena — tel: 31988887777 (hoje)"));
        assertTrue(texto.contains("Próximos aniversários (até 30 dias):"));
        assertTrue(texto.contains("• Bia — tel: 31977776666 (em 3 dias)"));
        assertTrue(texto.contains("Aniversários recentes (últimos 15 dias):"));
        assertTrue(texto.contains("• Ana (há 2 dias)"));
        assertTrue(texto.contains("Pedidos / entregas de hoje:"));
        assertTrue(texto.contains("Próximas entregas (até 7 dias):"));
        assertTrue(texto.contains("2× Lavanda"));
        assertFalse(texto.toLowerCase().contains("whatsapp"));
        assertFalse(texto.contains("wa.me"));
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

        assertTrue(texto.contains("Aniversariantes de hoje:"));
        assertFalse(texto.contains("Próximos aniversários"));
        assertFalse(texto.contains("Pedidos / entregas"));
    }

    @Test
    void htmlNaoIncluiLinksDeWhatsApp() {
        var conteudo = new MensagemResumoDiarioProprietaria.Conteudo(
                List.of(new MensagemResumoDiarioProprietaria.AniversarianteLinha("Helena", "31988887777", 0)),
                List.of(),
                List.of(),
                List.of(entrega(hoje, 0)),
                List.of());

        String html = MensagemResumoDiarioProprietaria.montarHtml("Maressa", hoje, conteudo).orElseThrow();

        assertTrue(html.contains("Aniversariantes de hoje"));
        assertTrue(html.contains("tel: 31988887777"));
        assertFalse(html.contains("wa.me"));
        assertFalse(html.toLowerCase().contains("whatsapp"));
    }

    @Test
    void naoMontaMensagemVazia() {
        var vazio = new MensagemResumoDiarioProprietaria.Conteudo(
                List.of(), List.of(), List.of(), List.of(), List.of());
        assertTrue(MensagemResumoDiarioProprietaria.montar("Maressa", hoje, vazio).isEmpty());
        assertTrue(MensagemResumoDiarioProprietaria.montar("Maressa", hoje, null).isEmpty());
    }

    private static MensagemResumoDiarioProprietaria.EntregaLinha entrega(LocalDate data, int dias) {
        return new MensagemResumoDiarioProprietaria.EntregaLinha(
                UUID.fromString("11111111-1111-1111-1111-111111111111"),
                "Lia",
                "31999990000",
                data,
                "2× Lavanda",
                new BigDecimal("65.80"),
                dias);
    }
}
