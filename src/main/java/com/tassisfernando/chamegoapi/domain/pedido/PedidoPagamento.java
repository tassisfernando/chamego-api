package com.tassisfernando.chamegoapi.domain.pedido;

import com.tassisfernando.chamegoapi.domain.compartilhado.Dinheiro;
import com.tassisfernando.chamegoapi.domain.compartilhado.RegraDeNegocioViolada;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Regras de pagamento do pedido (forma, condição, entrada e status). */
public final class PedidoPagamento {

    private PedidoPagamento() {}

    public static void aplicar(
            Pedido pedido,
            FormaPagamento forma,
            CondicaoPagamento condicao,
            BigDecimal valorEntradaInformado,
            LocalDate dataPagamentoRestante,
            Integer numeroParcelas) {
        FormaPagamento formaEfetiva = forma == null ? FormaPagamento.PIX : forma;
        CondicaoPagamento condicaoEfetiva = condicao == null ? CondicaoPagamento.A_VISTA : condicao;
        int parcelas = numeroParcelas == null || numeroParcelas < 1 ? 1 : numeroParcelas;

        validarCondicao(formaEfetiva, condicaoEfetiva, parcelas);

        Dinheiro total = pedido.valorTotal();
        Dinheiro entrada = resolverValorEntrada(condicaoEfetiva, total, valorEntradaInformado);

        if (entrada.valor().compareTo(BigDecimal.ZERO) < 0) {
            throw new RegraDeNegocioViolada("valor da entrada não pode ser negativo");
        }
        if (entrada.maiorQue(total)) {
            throw new RegraDeNegocioViolada("valor da entrada não pode ser maior que o total do pedido");
        }
        if (condicaoEfetiva == CondicaoPagamento.ENTRADA_E_RESTANTE) {
            boolean semEntrada = entrada.valor().compareTo(BigDecimal.ZERO) == 0;
            boolean entradaIgualTotal = entrada.valor().compareTo(total.valor()) >= 0;
            if (semEntrada || entradaIgualTotal) {
                throw new RegraDeNegocioViolada(
                        "para entrada + restante, informe um valor de entrada menor que o total");
            }
        }
        if (condicaoEfetiva == CondicaoPagamento.PARCELADO_CREDITO && parcelas < 2) {
            throw new RegraDeNegocioViolada("parcelado no crédito exige pelo menos 2 parcelas");
        }

        StatusPagamento status = calcularStatus(total, entrada);
        pedido.definirDadosPagamentoInterno(
                formaEfetiva,
                condicaoEfetiva,
                entrada,
                dataPagamentoRestante,
                parcelas,
                status);
        if (status == StatusPagamento.PAGO) {
            pedido.registrarDataPagamentoSeAusente(LocalDate.now());
        } else {
            pedido.limparDataPagamento();
        }
    }

    public static Dinheiro valorRestante(Pedido pedido) {
        return pedido.valorTotal().subtrair(pedido.valorEntrada());
    }

    public static void aplicarPadraoSeNecessario(Pedido pedido) {
        aplicar(pedido, FormaPagamento.PIX, CondicaoPagamento.A_VISTA, null, null, 1);
    }

    public static void aplicarInformado(
            Pedido pedido,
            FormaPagamento forma,
            CondicaoPagamento condicao,
            BigDecimal valorEntrada,
            LocalDate dataPagamentoRestante,
            Integer numeroParcelas) {
        aplicar(pedido, forma, condicao, valorEntrada, dataPagamentoRestante, numeroParcelas);
    }

    public static void aplicarMesclando(
            Pedido pedido,
            Pedido referencia,
            FormaPagamento forma,
            CondicaoPagamento condicao,
            BigDecimal valorEntrada,
            LocalDate dataPagamentoRestante,
            Integer numeroParcelas) {
        FormaPagamento formaEfetiva = forma != null ? forma : referencia.formaPagamento();
        CondicaoPagamento condicaoEfetiva = condicao != null ? condicao : referencia.condicaoPagamento();
        BigDecimal entrada = valorEntrada != null ? valorEntrada : referencia.valorEntrada().valor();
        LocalDate dataRestante =
                dataPagamentoRestante != null ? dataPagamentoRestante : referencia.dataPagamentoRestante();
        Integer parcelas = numeroParcelas != null ? numeroParcelas : referencia.numeroParcelas();
        aplicar(pedido, formaEfetiva, condicaoEfetiva, entrada, dataRestante, parcelas);
    }

    private static Dinheiro resolverValorEntrada(
            CondicaoPagamento condicao, Dinheiro total, BigDecimal valorEntradaInformado) {
        if (condicao == CondicaoPagamento.A_VISTA) {
            return total;
        }
        if (valorEntradaInformado == null) {
            return Dinheiro.zero();
        }
        return Dinheiro.de(valorEntradaInformado);
    }

    private static StatusPagamento calcularStatus(Dinheiro total, Dinheiro entrada) {
        if (entrada.valor().compareTo(total.valor()) >= 0) {
            return StatusPagamento.PAGO;
        }
        if (entrada.maiorQue(Dinheiro.zero())) {
            return StatusPagamento.PARCIAL;
        }
        return StatusPagamento.PENDENTE;
    }

    private static void validarCondicao(
            FormaPagamento forma, CondicaoPagamento condicao, int parcelas) {
        if (condicao == CondicaoPagamento.PARCELADO_CREDITO && forma != FormaPagamento.CARTAO_CREDITO) {
            throw new RegraDeNegocioViolada("parcelado no crédito só está disponível para cartão de crédito");
        }
        if (condicao == CondicaoPagamento.A_VISTA && parcelas > 1) {
            throw new RegraDeNegocioViolada("à vista não permite mais de uma parcela");
        }
    }
}