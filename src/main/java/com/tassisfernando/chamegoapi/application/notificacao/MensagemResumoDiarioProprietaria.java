package com.tassisfernando.chamegoapi.application.notificacao;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/** Texto do resumo diário enviado por e-mail à proprietária da Chamego. */
public final class MensagemResumoDiarioProprietaria {

    private static final DateTimeFormatter DIA = DateTimeFormatter.ofPattern("dd/MM");

    private MensagemResumoDiarioProprietaria() {}

    public record AniversarianteLinha(String nome, String telefone, int diasAteAniversario) {}

    public record EntregaLinha(
            UUID pedidoId,
            String clienteNome,
            String telefone,
            LocalDate dataEntrega,
            String resumo,
            BigDecimal valor,
            int diasAteEntrega) {}

    public record Conteudo(
            List<AniversarianteLinha> aniversariantesHoje,
            List<AniversarianteLinha> aniversariantesProximos,
            List<AniversarianteLinha> aniversariantesRecentes,
            List<EntregaLinha> entregasHoje,
            List<EntregaLinha> entregasProximas) {

        public boolean vazio() {
            return listaVazia(aniversariantesHoje)
                    && listaVazia(aniversariantesProximos)
                    && listaVazia(aniversariantesRecentes)
                    && listaVazia(entregasHoje)
                    && listaVazia(entregasProximas);
        }

        public int totalAniversariantes() {
            return tamanho(aniversariantesHoje) + tamanho(aniversariantesProximos) + tamanho(aniversariantesRecentes);
        }

        public int totalEntregas() {
            return tamanho(entregasHoje) + tamanho(entregasProximas);
        }

        private static boolean listaVazia(List<?> lista) {
            return lista == null || lista.isEmpty();
        }

        private static int tamanho(List<?> lista) {
            return lista == null ? 0 : lista.size();
        }
    }

    public static Optional<String> montar(String nomeProprietaria, LocalDate referencia, Conteudo conteudo) {
        if (conteudo == null || conteudo.vazio()) {
            return Optional.empty();
        }
        String nome = nomeSeguro(nomeProprietaria);
        var moeda = java.text.NumberFormat.getCurrencyInstance(Locale.of("pt", "BR"));
        var sb = new StringBuilder();
        sb.append("Bom dia, ")
                .append(nome)
                .append("! Aqui está o resumo da Chamego para ")
                .append(DIA.format(referencia))
                .append(":\n");

        anexarSecaoAniversarioTexto(sb, "Aniversariantes de hoje", conteudo.aniversariantesHoje());
        anexarSecaoAniversarioTexto(sb, "Próximos aniversários (até 30 dias)", conteudo.aniversariantesProximos());
        anexarSecaoAniversarioTexto(sb, "Aniversários recentes (últimos 15 dias)", conteudo.aniversariantesRecentes());
        anexarSecaoEntregaTexto(sb, moeda, "Pedidos / entregas de hoje", conteudo.entregasHoje());
        anexarSecaoEntregaTexto(sb, moeda, "Próximas entregas (até 7 dias)", conteudo.entregasProximas());

        return Optional.of(sb.toString().trim());
    }

    public static String assunto(LocalDate referencia) {
        return "Chamego — resumo do dia " + DIA.format(referencia);
    }

    public static Optional<String> montarHtml(String nomeProprietaria, LocalDate referencia, Conteudo conteudo) {
        if (conteudo == null || conteudo.vazio()) {
            return Optional.empty();
        }
        var moeda = java.text.NumberFormat.getCurrencyInstance(Locale.of("pt", "BR"));
        String nome = nomeSeguro(nomeProprietaria);
        var body = new StringBuilder();
        body.append("<!DOCTYPE html><html lang=\"pt-BR\"><head><meta charset=\"UTF-8\"></head><body>");
        body.append("<div style=\"font-family:Segoe UI,Arial,sans-serif;line-height:1.5;color:#2d2a26;\">");
        body.append("<p>Bom dia, <strong>")
                .append(escapar(nome))
                .append("</strong>! Aqui está o resumo da Chamego para ")
                .append(DIA.format(referencia))
                .append(":</p>");

        anexarSecaoAniversarioHtml(body, "Aniversariantes de hoje", conteudo.aniversariantesHoje());
        anexarSecaoAniversarioHtml(body, "Próximos aniversários (até 30 dias)", conteudo.aniversariantesProximos());
        anexarSecaoAniversarioHtml(
                body, "Aniversários recentes (últimos 15 dias)", conteudo.aniversariantesRecentes());
        anexarSecaoEntregaHtml(body, moeda, "Pedidos / entregas de hoje", conteudo.entregasHoje());
        anexarSecaoEntregaHtml(body, moeda, "Próximas entregas (até 7 dias)", conteudo.entregasProximas());

        body.append("<p style=\"margin-top:1.5em;font-size:0.9em;color:#666;\">");
        body.append("Com carinho, rotina Chamego.</p></div></body></html>");
        return Optional.of(body.toString());
    }

    private static void anexarSecaoAniversarioTexto(
            StringBuilder sb, String titulo, List<AniversarianteLinha> linhas) {
        if (linhas == null || linhas.isEmpty()) {
            return;
        }
        sb.append("\n").append(titulo).append(":\n");
        for (AniversarianteLinha linha : linhas) {
            sb.append("• ").append(texto(linha.nome(), "Cliente"));
            anexarTelefone(sb, linha.telefone());
            sb.append(" (").append(rotuloDiasAniversario(linha.diasAteAniversario())).append(")\n");
        }
    }

    private static void anexarSecaoEntregaTexto(
            StringBuilder sb,
            java.text.NumberFormat moeda,
            String titulo,
            List<EntregaLinha> linhas) {
        if (linhas == null || linhas.isEmpty()) {
            return;
        }
        sb.append("\n").append(titulo).append(":\n");
        for (EntregaLinha linha : linhas) {
            sb.append("• Pedido #").append(linha.pedidoId());
            sb.append(" - ").append(texto(linha.clienteNome(), "Cliente"));
            if (linha.dataEntrega() != null) {
                sb.append(" em ").append(DIA.format(linha.dataEntrega()));
            }
            sb.append(" (").append(texto(linha.resumo(), "itens"));
            sb.append(" / ").append(moeda.format(linha.valor() == null ? BigDecimal.ZERO : linha.valor()));
            sb.append(')');
            anexarTelefone(sb, linha.telefone());
            sb.append('\n');
        }
    }

    private static void anexarSecaoAniversarioHtml(
            StringBuilder body, String titulo, List<AniversarianteLinha> linhas) {
        if (linhas == null || linhas.isEmpty()) {
            return;
        }
        body.append("<h3 style=\"margin:1em 0 0.4em;\">").append(escapar(titulo)).append("</h3><ul>");
        for (AniversarianteLinha linha : linhas) {
            body.append("<li><strong>")
                    .append(escapar(texto(linha.nome(), "Cliente")))
                    .append("</strong>");
            anexarTelefoneHtml(body, linha.telefone());
            body.append(" — ")
                    .append(escapar(rotuloDiasAniversario(linha.diasAteAniversario())))
                    .append("</li>");
        }
        body.append("</ul>");
    }

    private static void anexarSecaoEntregaHtml(
            StringBuilder body,
            java.text.NumberFormat moeda,
            String titulo,
            List<EntregaLinha> linhas) {
        if (linhas == null || linhas.isEmpty()) {
            return;
        }
        body.append("<h3 style=\"margin:1em 0 0.4em;\">").append(escapar(titulo)).append("</h3><ul>");
        for (EntregaLinha linha : linhas) {
            body.append("<li>Pedido #")
                    .append(linha.pedidoId())
                    .append(" — <strong>")
                    .append(escapar(texto(linha.clienteNome(), "Cliente")))
                    .append("</strong>");
            if (linha.dataEntrega() != null) {
                body.append(" em ").append(DIA.format(linha.dataEntrega()));
            }
            body.append(" (")
                    .append(escapar(texto(linha.resumo(), "itens")))
                    .append(" / ")
                    .append(moeda.format(linha.valor() == null ? BigDecimal.ZERO : linha.valor()))
                    .append(")");
            anexarTelefoneHtml(body, linha.telefone());
            body.append("</li>");
        }
        body.append("</ul>");
    }

    private static void anexarTelefone(StringBuilder sb, String telefone) {
        if (telefone != null && !telefone.isBlank()) {
            sb.append(" — tel: ").append(telefone.trim());
        }
    }

    private static void anexarTelefoneHtml(StringBuilder body, String telefone) {
        if (telefone != null && !telefone.isBlank()) {
            body.append(" — tel: ").append(escapar(telefone.trim()));
        }
    }

    private static String rotuloDiasAniversario(int dias) {
        if (dias == 0) {
            return "hoje";
        }
        if (dias > 0) {
            return "em " + dias + (dias == 1 ? " dia" : " dias");
        }
        int abs = Math.abs(dias);
        return "há " + abs + (abs == 1 ? " dia" : " dias");
    }

    private static String nomeSeguro(String nomeProprietaria) {
        return nomeProprietaria == null || nomeProprietaria.isBlank() ? "Maressa" : nomeProprietaria.trim();
    }

    private static String escapar(String valor) {
        if (valor == null) {
            return "";
        }
        return valor.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private static String texto(String valor, String fallback) {
        return valor == null || valor.isBlank() ? fallback : valor.trim();
    }
}
