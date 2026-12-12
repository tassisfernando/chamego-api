package com.tassisfernando.chamegoapi.application.notificacao;

import com.tassisfernando.chamegoapi.domain.pedido.StatusPagamento;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/** Texto e HTML do resumo diário enviado por e-mail à proprietária da Chamego. */
public final class MensagemResumoDiarioProprietaria {

    private static final DateTimeFormatter DIA = DateTimeFormatter.ofPattern("dd/MM");
    private static final String COR_FUNDO = "#FAF7F2";
    private static final String COR_CARD = "#FFFFFF";
    private static final String COR_BORDA = "#EAE2D6";
    private static final String COR_HEADER = "#8C5A3C";
    private static final String COR_TEXTO = "#2D2A26";
    private static final String COR_MUTED = "#6B645C";
    private static final String COR_HOJE_BG = "#EEF6F0";
    private static final String COR_HOJE_TX = "#2E6B43";
    private static final String COR_PROX_BG = "#FDF3E7";
    private static final String COR_PROX_TX = "#9A5B13";
    private static final String COR_RECENTE_BG = "#FCEEEB";
    private static final String COR_RECENTE_TX = "#A63A2B";
    private static final String COR_WHATSAPP = "#25D366";

    private MensagemResumoDiarioProprietaria() {}

    public record AniversarianteLinha(String nome, String telefone, int diasAteAniversario) {}

    public record EntregaLinha(
            UUID pedidoId,
            String clienteNome,
            String telefone,
            LocalDate dataEntrega,
            String resumo,
            BigDecimal valor,
            int diasAteEntrega,
            StatusPagamento statusPagamento) {}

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
                .append("! 🕯️✨ Aqui está o resumo da Chamego para ")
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
        String data = DIA.format(referencia);

        var html = new StringBuilder();
        html.append("<!DOCTYPE html><html lang=\"pt-BR\"><head><meta charset=\"UTF-8\">");
        html.append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1.0\">");
        html.append("<title>").append(escapar(assunto(referencia))).append("</title></head>");
        html.append("<body style=\"margin:0;padding:0;background-color:")
                .append(COR_FUNDO)
                .append(";font-family:Georgia,'Times New Roman',serif;color:")
                .append(COR_TEXTO)
                .append(";\">");
        html.append("<table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" border=\"0\" ");
        html.append("style=\"background-color:").append(COR_FUNDO).append(";padding:24px 12px;\">");
        html.append("<tr><td align=\"center\">");
        html.append("<table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" border=\"0\" ");
        html.append("style=\"max-width:600px;background-color:")
                .append(COR_CARD)
                .append(";border:1px solid ")
                .append(COR_BORDA)
                .append(";border-radius:16px;overflow:hidden;\">");

        // Header
        html.append("<tr><td style=\"background-color:")
                .append(COR_HEADER)
                .append(";padding:28px 24px;text-align:center;\">");
        html.append("<div style=\"font-size:28px;line-height:1.2;color:#FAF7F2;font-weight:700;\">Chamego 🕯️✨</div>");
        html.append("<div style=\"margin-top:8px;font-size:14px;letter-spacing:0.04em;color:#F4E6D8;");
        html.append("font-family:Segoe UI,Arial,sans-serif;\">Resumo Diário • ")
                .append(data)
                .append("</div></td></tr>");

        // Greeting
        html.append("<tr><td style=\"padding:24px 24px 8px 24px;font-family:Segoe UI,Arial,sans-serif;\">");
        html.append("<p style=\"margin:0;font-size:16px;line-height:1.55;color:")
                .append(COR_TEXTO)
                .append(";\">Bom dia, <strong>")
                .append(escapar(nome))
                .append("</strong>! 🕯️✨ Aqui está o resumo da Chamego para ")
                .append(data)
                .append(":</p></td></tr>");

        anexarSecaoAniversarioHtml(
                html, "🎂 Aniversariantes de Hoje", conteudo.aniversariantesHoje(), "hoje");
        anexarSecaoAniversarioHtml(
                html,
                "🎈 Próximos Aniversários (até 30 dias)",
                conteudo.aniversariantesProximos(),
                "proximo");
        anexarSecaoAniversarioHtml(
                html,
                "🎉 Aniversários Recentes (últimos 15 dias)",
                conteudo.aniversariantesRecentes(),
                "recente");
        anexarSecaoEntregaHtml(html, moeda, "📦 Entregas de Hoje", conteudo.entregasHoje(), "hoje");
        anexarSecaoEntregaHtml(
                html, moeda, "📦 Próximas Entregas (até 7 dias)", conteudo.entregasProximas(), "proximo");

        // Footer
        html.append("<tr><td style=\"padding:8px 24px 24px 24px;font-family:Segoe UI,Arial,sans-serif;\">");
        html.append("<p style=\"margin:0;padding-top:16px;border-top:1px solid ")
                .append(COR_BORDA)
                .append(";font-size:12px;line-height:1.5;color:")
                .append(COR_MUTED)
                .append(";text-align:center;\">");
        html.append("Enviado automaticamente pelo sistema de gestão Chamego • 07:00");
        html.append("</p></td></tr>");

        html.append("</table></td></tr></table></body></html>");
        return Optional.of(html.toString());
    }

    private static void anexarSecaoAniversarioTexto(
            StringBuilder sb, String titulo, List<AniversarianteLinha> linhas) {
        if (linhas == null || linhas.isEmpty()) {
            return;
        }
        sb.append("\n").append(titulo).append(":\n");
        for (AniversarianteLinha linha : linhas) {
            sb.append("• ").append(texto(linha.nome(), "Cliente"));
            String tel = formatarTelefoneBr(linha.telefone());
            if (tel != null) {
                sb.append(" — ").append(tel);
            }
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
            sb.append("• Pedido #").append(idCurtoPedido(linha.pedidoId()));
            sb.append(" - ").append(texto(linha.clienteNome(), "Cliente"));
            if (linha.dataEntrega() != null) {
                sb.append(" em ").append(DIA.format(linha.dataEntrega()));
            }
            sb.append(" (").append(texto(linha.resumo(), "itens"));
            sb.append(" / ").append(moeda.format(linha.valor() == null ? BigDecimal.ZERO : linha.valor()));
            sb.append(" / ").append(rotuloPagamento(linha.statusPagamento()));
            sb.append(')');
            String tel = formatarTelefoneBr(linha.telefone());
            if (tel != null) {
                sb.append(" — ").append(tel);
            }
            sb.append('\n');
        }
    }

    private static void anexarSecaoAniversarioHtml(
            StringBuilder html, String titulo, List<AniversarianteLinha> linhas, String tom) {
        if (linhas == null || linhas.isEmpty()) {
            return;
        }
        abrirSecao(html, titulo);
        for (AniversarianteLinha linha : linhas) {
            String nome = texto(linha.nome(), "Cliente");
            html.append("<tr><td style=\"padding:10px 12px;border-bottom:1px solid ")
                    .append(COR_BORDA)
                    .append(";font-family:Segoe UI,Arial,sans-serif;\">");
            html.append("<table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" border=\"0\"><tr>");
            html.append("<td style=\"vertical-align:top;\">");
            html.append("<div style=\"font-size:15px;font-weight:700;color:")
                    .append(COR_TEXTO)
                    .append(";\">")
                    .append(escapar(nome))
                    .append("</div>");
            String tel = formatarTelefoneBr(linha.telefone());
            if (tel != null) {
                html.append("<div style=\"margin-top:4px;font-size:13px;color:")
                        .append(COR_MUTED)
                        .append(";\">")
                        .append(escapar(tel))
                        .append("</div>");
            }
            html.append("<div style=\"margin-top:8px;\">")
                    .append(badge(rotuloDiasAniversario(linha.diasAteAniversario()), tom))
                    .append("</div>");
            html.append("</td><td align=\"right\" style=\"vertical-align:middle;width:140px;\">");
            anexarBotaoWhatsApp(html, linha.telefone(), mensagemWhatsAppAniversario(nome));
            html.append("</td></tr></table></td></tr>");
        }
        fecharSecao(html);
    }

    private static void anexarSecaoEntregaHtml(
            StringBuilder html,
            java.text.NumberFormat moeda,
            String titulo,
            List<EntregaLinha> linhas,
            String tom) {
        if (linhas == null || linhas.isEmpty()) {
            return;
        }
        abrirSecao(html, titulo);
        for (EntregaLinha linha : linhas) {
            String nome = texto(linha.clienteNome(), "Cliente");
            String valor = moeda.format(linha.valor() == null ? BigDecimal.ZERO : linha.valor());
            html.append("<tr><td style=\"padding:12px;border-bottom:1px solid ")
                    .append(COR_BORDA)
                    .append(";font-family:Segoe UI,Arial,sans-serif;\">");
            html.append("<table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" border=\"0\"><tr>");
            html.append("<td style=\"vertical-align:top;\">");
            html.append("<div style=\"font-size:15px;font-weight:700;color:")
                    .append(COR_TEXTO)
                    .append(";\">")
                    .append(escapar(nome))
                    .append("</div>");
            html.append("<div style=\"margin-top:4px;font-size:12px;color:")
                    .append(COR_MUTED)
                    .append(";\">Pedido #")
                    .append(escapar(idCurtoPedido(linha.pedidoId())))
                    .append("</div>");
            html.append("<div style=\"margin-top:8px;\">");
            if (linha.dataEntrega() != null) {
                html.append(badge(DIA.format(linha.dataEntrega()), tom));
                html.append("&nbsp;");
            }
            html.append(badgePagamento(linha.statusPagamento()));
            html.append("</div>");
            html.append("<div style=\"margin-top:8px;font-size:13px;line-height:1.45;color:")
                    .append(COR_TEXTO)
                    .append(";\">")
                    .append(escapar(texto(linha.resumo(), "itens")))
                    .append(" • <strong>")
                    .append(escapar(valor))
                    .append("</strong></div>");
            String tel = formatarTelefoneBr(linha.telefone());
            if (tel != null) {
                html.append("<div style=\"margin-top:4px;font-size:13px;color:")
                        .append(COR_MUTED)
                        .append(";\">")
                        .append(escapar(tel))
                        .append("</div>");
            }
            html.append("</td><td align=\"right\" style=\"vertical-align:middle;width:140px;\">");
            anexarBotaoWhatsApp(html, linha.telefone(), mensagemWhatsAppEntrega(nome, linha));
            html.append("</td></tr></table></td></tr>");
        }
        fecharSecao(html);
    }

    private static void abrirSecao(StringBuilder html, String titulo) {
        html.append("<tr><td style=\"padding:12px 24px;font-family:Segoe UI,Arial,sans-serif;\">");
        html.append("<table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" border=\"0\" ");
        html.append("style=\"background-color:#FBF8F3;border:1px solid ")
                .append(COR_BORDA)
                .append(";border-radius:12px;overflow:hidden;\">");
        html.append("<tr><td style=\"padding:12px 14px;background-color:#F3EBE1;font-size:14px;font-weight:700;color:")
                .append(COR_HEADER)
                .append(";\">")
                .append(escapar(titulo))
                .append("</td></tr>");
    }

    private static void fecharSecao(StringBuilder html) {
        html.append("</table></td></tr>");
    }

    private static String badge(String texto, String tom) {
        String bg = COR_PROX_BG;
        String fg = COR_PROX_TX;
        if ("hoje".equals(tom)) {
            bg = COR_HOJE_BG;
            fg = COR_HOJE_TX;
        } else if ("recente".equals(tom)) {
            bg = COR_RECENTE_BG;
            fg = COR_RECENTE_TX;
        }
        return "<span style=\"display:inline-block;padding:4px 10px;border-radius:999px;font-size:12px;"
                + "font-weight:600;background-color:"
                + bg
                + ";color:"
                + fg
                + ";font-family:Segoe UI,Arial,sans-serif;\">"
                + escapar(texto)
                + "</span>";
    }

    private static String badgePagamento(StatusPagamento status) {
        boolean pago = status == StatusPagamento.PAGO;
        boolean parcial = status == StatusPagamento.PARCIAL;
        String bg = pago ? COR_HOJE_BG : (parcial ? COR_PROX_BG : COR_RECENTE_BG);
        String fg = pago ? COR_HOJE_TX : (parcial ? COR_PROX_TX : COR_RECENTE_TX);
        return "<span style=\"display:inline-block;padding:4px 10px;border-radius:999px;font-size:12px;"
                + "font-weight:600;background-color:"
                + bg
                + ";color:"
                + fg
                + ";font-family:Segoe UI,Arial,sans-serif;\">"
                + escapar(rotuloPagamento(status))
                + "</span>";
    }

    private static void anexarBotaoWhatsApp(StringBuilder html, String telefone, String mensagem) {
        String link = linkWhatsApp(telefone, mensagem);
        if (link == null) {
            html.append("&nbsp;");
            return;
        }
        html.append("<a href=\"")
                .append(escapar(link))
                .append("\" style=\"display:inline-block;background-color:")
                .append(COR_WHATSAPP)
                .append(";color:#FFFFFF;border-radius:8px;padding:8px 12px;text-decoration:none;")
                .append("font-size:12px;font-weight:700;font-family:Segoe UI,Arial,sans-serif;")
                .append("white-space:nowrap;\">Chamar no WhatsApp</a>");
    }

    private static String mensagemWhatsAppAniversario(String nome) {
        return "Oi " + nome + ", tudo bem? Aqui é a Maressa da Chamego! 🎂🕯️";
    }

    private static String mensagemWhatsAppEntrega(String nome, EntregaLinha linha) {
        String data = linha.dataEntrega() == null ? "" : " para " + DIA.format(linha.dataEntrega());
        return "Oi " + nome + ", tudo bem? Aqui é a Maressa da Chamego! Passando sobre a entrega"
                + data + " 🕯️";
    }

    static String idCurtoPedido(UUID id) {
        if (id == null) {
            return "--------";
        }
        return id.toString().replace("-", "").substring(0, 8).toUpperCase(Locale.ROOT);
    }

    static String formatarTelefoneBr(String telefone) {
        String digitos = apenasDigitos(telefone);
        if (digitos == null) {
            return null;
        }
        if (digitos.startsWith("55") && digitos.length() >= 12) {
            digitos = digitos.substring(2);
        }
        if (digitos.length() == 11) {
            return "(" + digitos.substring(0, 2) + ") " + digitos.substring(2, 7) + "-" + digitos.substring(7);
        }
        if (digitos.length() == 10) {
            return "(" + digitos.substring(0, 2) + ") " + digitos.substring(2, 6) + "-" + digitos.substring(6);
        }
        return telefone.trim();
    }

    static String linkWhatsApp(String telefone, String mensagem) {
        String digitos = apenasDigitos(telefone);
        if (digitos == null || digitos.length() < 10) {
            return null;
        }
        if (!digitos.startsWith("55")) {
            digitos = "55" + digitos;
        }
        String base = "https://wa.me/" + digitos;
        if (mensagem == null || mensagem.isBlank()) {
            return base;
        }
        return base + "?text=" + URLEncoder.encode(mensagem, StandardCharsets.UTF_8);
    }

    private static String apenasDigitos(String telefone) {
        if (telefone == null || telefone.isBlank()) {
            return null;
        }
        String digitos = telefone.replaceAll("\\D", "");
        if (digitos.startsWith("0")) {
            digitos = digitos.replaceFirst("^0+", "");
        }
        return digitos.isBlank() ? null : digitos;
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

    private static String rotuloPagamento(StatusPagamento status) {
        if (status == StatusPagamento.PAGO) {
            return "Pago";
        }
        if (status == StatusPagamento.PARCIAL) {
            return "Parcial";
        }
        return "Pendente";
    }

    private static String nomeSeguro(String nomeProprietaria) {
        return nomeProprietaria == null || nomeProprietaria.isBlank() ? "Maressa" : nomeProprietaria.trim();
    }

    private static String escapar(String valor) {
        if (valor == null) {
            return "";
        }
        return valor.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private static String texto(String valor, String fallback) {
        return valor == null || valor.isBlank() ? fallback : valor.trim();
    }
}
