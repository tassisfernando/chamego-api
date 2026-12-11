package com.tassisfernando.chamegoapi.domain.pedido;

import com.tassisfernando.chamegoapi.domain.compartilhado.Dinheiro;
import com.tassisfernando.chamegoapi.domain.compartilhado.PercentualDesconto;
import com.tassisfernando.chamegoapi.domain.compartilhado.RegraDeNegocioViolada;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public final class Pedido {

    private final UUID id;
    private final UUID clienteId;
    private LocalDate dataPedido;
    private StatusPedido status;
    private NaturezaPedido natureza;
    private String observacao;
    private PercentualDesconto descontoPercentual;
    private LocalDate dataEntrega;
    private FormaPagamento formaPagamento;
    private CondicaoPagamento condicaoPagamento;
    private Dinheiro valorEntrada;
    private LocalDate dataPagamentoRestante;
    private int numeroParcelas;
    private StatusPagamento statusPagamento;
    private LocalDate dataPagamento;
    private StatusEntrega statusEntrega;
    private final List<ItemPedido> itens;

    private Pedido(
            UUID id,
            UUID clienteId,
            LocalDate dataPedido,
            StatusPedido status,
            NaturezaPedido natureza,
            String observacao,
            PercentualDesconto descontoPercentual,
            LocalDate dataEntrega,
            FormaPagamento formaPagamento,
            CondicaoPagamento condicaoPagamento,
            Dinheiro valorEntrada,
            LocalDate dataPagamentoRestante,
            int numeroParcelas,
            StatusPagamento statusPagamento,
            LocalDate dataPagamento,
            StatusEntrega statusEntrega,
            List<ItemPedido> itens) {
        if (clienteId == null) {
            throw new RegraDeNegocioViolada("cliente do pedido é obrigatório");
        }
        this.id = id;
        this.clienteId = clienteId;
        this.dataPedido = dataPedido == null ? LocalDate.now() : dataPedido;
        this.status = status == null ? StatusPedido.RASCUNHO : status;
        this.natureza = natureza == null ? NaturezaPedido.VENDA : natureza;
        this.observacao = observacao;
        this.descontoPercentual = descontoPercentual == null ? PercentualDesconto.zero() : descontoPercentual;
        this.dataEntrega = dataEntrega;
        this.formaPagamento = formaPagamento == null ? FormaPagamento.PIX : formaPagamento;
        this.condicaoPagamento = condicaoPagamento == null ? CondicaoPagamento.A_VISTA : condicaoPagamento;
        this.valorEntrada = valorEntrada == null ? Dinheiro.zero() : valorEntrada;
        this.dataPagamentoRestante = dataPagamentoRestante;
        this.numeroParcelas = numeroParcelas < 1 ? 1 : numeroParcelas;
        this.statusPagamento = statusPagamento == null ? StatusPagamento.PENDENTE : statusPagamento;
        this.dataPagamento = dataPagamento;
        this.statusEntrega = statusEntrega == null ? StatusEntrega.PENDENTE : statusEntrega;
        this.itens = new ArrayList<>(itens == null ? List.of() : itens);
    }

    public static Pedido novo(UUID clienteId, LocalDate dataPedido, NaturezaPedido natureza, String observacao) {
        return novo(clienteId, dataPedido, natureza, observacao, null);
    }

    public static Pedido novo(
            UUID clienteId,
            LocalDate dataPedido,
            NaturezaPedido natureza,
            String observacao,
            LocalDate dataEntrega) {
        return new Pedido(
                UUID.randomUUID(),
                clienteId,
                dataPedido,
                StatusPedido.RASCUNHO,
                natureza,
                observacao,
                PercentualDesconto.zero(),
                dataEntrega,
                FormaPagamento.PIX,
                CondicaoPagamento.A_VISTA,
                Dinheiro.zero(),
                null,
                1,
                StatusPagamento.PENDENTE,
                null,
                StatusEntrega.PENDENTE,
                List.of());
    }

    public static Pedido reconstituir(
            UUID id,
            UUID clienteId,
            LocalDate dataPedido,
            StatusPedido status,
            NaturezaPedido natureza,
            String observacao,
            PercentualDesconto descontoPercentual,
            List<ItemPedido> itens) {
        return reconstituir(
                id, clienteId, dataPedido, status, natureza, observacao, descontoPercentual, null, itens);
    }

    public static Pedido reconstituir(
            UUID id,
            UUID clienteId,
            LocalDate dataPedido,
            StatusPedido status,
            NaturezaPedido natureza,
            String observacao,
            PercentualDesconto descontoPercentual,
            LocalDate dataEntrega,
            List<ItemPedido> itens) {
        return reconstituir(
                id,
                clienteId,
                dataPedido,
                status,
                natureza,
                observacao,
                descontoPercentual,
                dataEntrega,
                null,
                null,
                null,
                null,
                1,
                null,
                null,
                null,
                itens);
    }

    public static Pedido reconstituir(
            UUID id,
            UUID clienteId,
            LocalDate dataPedido,
            StatusPedido status,
            NaturezaPedido natureza,
            String observacao,
            PercentualDesconto descontoPercentual,
            LocalDate dataEntrega,
            FormaPagamento formaPagamento,
            CondicaoPagamento condicaoPagamento,
            BigDecimal valorEntrada,
            LocalDate dataPagamentoRestante,
            Integer numeroParcelas,
            StatusPagamento statusPagamento,
            StatusEntrega statusEntrega,
            List<ItemPedido> itens) {
        return reconstituir(
                id,
                clienteId,
                dataPedido,
                status,
                natureza,
                observacao,
                descontoPercentual,
                dataEntrega,
                formaPagamento,
                condicaoPagamento,
                valorEntrada,
                dataPagamentoRestante,
                numeroParcelas,
                statusPagamento,
                null,
                statusEntrega,
                itens);
    }

    public static Pedido reconstituir(
            UUID id,
            UUID clienteId,
            LocalDate dataPedido,
            StatusPedido status,
            NaturezaPedido natureza,
            String observacao,
            PercentualDesconto descontoPercentual,
            LocalDate dataEntrega,
            FormaPagamento formaPagamento,
            CondicaoPagamento condicaoPagamento,
            BigDecimal valorEntrada,
            LocalDate dataPagamentoRestante,
            Integer numeroParcelas,
            StatusPagamento statusPagamento,
            LocalDate dataPagamento,
            StatusEntrega statusEntrega,
            List<ItemPedido> itens) {
        return new Pedido(
                id,
                clienteId,
                dataPedido,
                status,
                natureza,
                observacao,
                descontoPercentual,
                dataEntrega,
                formaPagamento,
                condicaoPagamento,
                Dinheiro.de(valorEntrada),
                dataPagamentoRestante,
                numeroParcelas == null ? 1 : numeroParcelas,
                statusPagamento,
                dataPagamento,
                statusEntrega,
                itens);
    }

    public void adicionarItem(ItemPedido item) {
        garantirAlteravel();
        itens.add(item);
    }

    public void definirDescontoPedido(PercentualDesconto desconto) {
        garantirAlteravel();
        this.descontoPercentual = desconto == null ? PercentualDesconto.zero() : desconto;
    }

    /** Data combinada com a cliente. Pode ser ajustada mesmo depois da confirmação. */
    public void definirDataEntrega(LocalDate dataEntrega) {
        this.dataEntrega = dataEntrega;
    }

    public void definirPagamento(
            FormaPagamento forma,
            CondicaoPagamento condicao,
            BigDecimal valorEntrada,
            LocalDate dataPagamentoRestante,
            Integer numeroParcelas) {
        PedidoPagamento.aplicar(this, forma, condicao, valorEntrada, dataPagamentoRestante, numeroParcelas);
    }

    void definirDadosPagamentoInterno(
            FormaPagamento forma,
            CondicaoPagamento condicao,
            Dinheiro valorEntrada,
            LocalDate dataPagamentoRestante,
            int numeroParcelas,
            StatusPagamento statusPagamento) {
        this.formaPagamento = forma;
        this.condicaoPagamento = condicao;
        this.valorEntrada = valorEntrada;
        this.dataPagamentoRestante = dataPagamentoRestante;
        this.numeroParcelas = numeroParcelas;
        this.statusPagamento = statusPagamento;
    }

    void registrarDataPagamentoSeAusente(LocalDate data) {
        if (this.dataPagamento == null) {
            this.dataPagamento = data == null ? LocalDate.now() : data;
        }
    }

    void limparDataPagamento() {
        this.dataPagamento = null;
    }

    public void marcarComoEntregue() {
        if (status == StatusPedido.CANCELADO) {
            throw new RegraDeNegocioViolada("pedido cancelado não pode ser marcado como entregue");
        }
        this.statusEntrega = StatusEntrega.ENTREGUE;
    }

    public void reverterEntrega() {
        this.statusEntrega = StatusEntrega.PENDENTE;
    }

    /** Marca a venda como totalmente paga (zera restante e registra a data). */
    public void marcarComoPago(LocalDate dataPagamento) {
        if (status == StatusPedido.CANCELADO) {
            throw new RegraDeNegocioViolada("pedido cancelado não pode ser marcado como pago");
        }
        Dinheiro total = valorTotal();
        this.valorEntrada = total;
        this.dataPagamentoRestante = null;
        this.statusPagamento = StatusPagamento.PAGO;
        this.dataPagamento = dataPagamento == null ? LocalDate.now() : dataPagamento;
        if (this.condicaoPagamento == CondicaoPagamento.ENTRADA_E_RESTANTE) {
            this.condicaoPagamento = CondicaoPagamento.A_VISTA;
            this.numeroParcelas = 1;
        }
    }

    /** Reverte para pagamento pendente (sem entrada). */
    public void marcarComoPendente() {
        if (status == StatusPedido.CANCELADO) {
            throw new RegraDeNegocioViolada("pedido cancelado não pode alterar pagamento");
        }
        this.valorEntrada = Dinheiro.zero();
        this.statusPagamento = StatusPagamento.PENDENTE;
        this.dataPagamento = null;
    }

    public boolean estaPago() {
        return statusPagamento == StatusPagamento.PAGO;
    }

    public Dinheiro valorRestante() {
        return PedidoPagamento.valorRestante(this);
    }

    public boolean estaEntregue() {
        return statusEntrega == StatusEntrega.ENTREGUE;
    }

    public void confirmar() {
        if (itens.isEmpty()) {
            throw new RegraDeNegocioViolada("pedido sem itens não pode ser confirmado");
        }
        if (status == StatusPedido.CONFIRMADO) {
            throw new RegraDeNegocioViolada("pedido já está confirmado");
        }
        if (status == StatusPedido.CANCELADO) {
            throw new RegraDeNegocioViolada("pedido cancelado não pode ser confirmado");
        }
        this.status = StatusPedido.CONFIRMADO;
    }

    public void registrarComoOrcamento() {
        if (itens.isEmpty()) {
            throw new RegraDeNegocioViolada("pedido sem itens não pode ser salvo como orçamento");
        }
        if (status == StatusPedido.CONFIRMADO) {
            throw new RegraDeNegocioViolada("venda confirmada não pode voltar para orçamento");
        }
        if (status == StatusPedido.CANCELADO) {
            throw new RegraDeNegocioViolada("pedido cancelado não pode ser orçamento");
        }
        this.status = StatusPedido.ORCAMENTO;
    }

    public void concretizarVenda() {
        if (status != StatusPedido.ORCAMENTO) {
            throw new RegraDeNegocioViolada("somente orçamentos podem ser concretizados em venda");
        }
        confirmar();
    }

    public void cancelar() {
        if (status == StatusPedido.CANCELADO) {
            throw new RegraDeNegocioViolada("pedido já está cancelado");
        }
        this.status = StatusPedido.CANCELADO;
    }

    public Dinheiro subtotalItens() {
        return PedidoCalculos.subtotalItens(itens);
    }

    public Dinheiro valorTotal() {
        return PedidoCalculos.valorTotal(itens, descontoPercentual);
    }

    public Dinheiro custoTotal() {
        return itens.stream().map(ItemPedido::custoTotal).reduce(Dinheiro.zero(), Dinheiro::somar);
    }

    public Dinheiro receitaContabil() {
        if (status == StatusPedido.ORCAMENTO) {
            return Dinheiro.zero();
        }
        return switch (natureza) {
            case DOACAO, PARCERIA -> Dinheiro.zero();
            case VENDA, CONTRIBUICAO -> valorTotal();
        };
    }

    public Dinheiro lucroBruto() {
        return receitaContabil().subtrair(custoTotal());
    }

    public boolean estaConfirmado() {
        return status == StatusPedido.CONFIRMADO;
    }

    public boolean ehOrcamento() {
        return status == StatusPedido.ORCAMENTO;
    }

    private void garantirAlteravel() {
        if (status != StatusPedido.RASCUNHO && status != StatusPedido.ORCAMENTO) {
            throw new RegraDeNegocioViolada("somente orçamentos ou rascunhos podem ser alterados");
        }
    }

    public UUID id() {
        return id;
    }

    public UUID clienteId() {
        return clienteId;
    }

    public LocalDate dataPedido() {
        return dataPedido;
    }

    public StatusPedido status() {
        return status;
    }

    public NaturezaPedido natureza() {
        return natureza;
    }

    public String observacao() {
        return observacao;
    }

    public PercentualDesconto descontoPercentual() {
        return descontoPercentual;
    }

    public LocalDate dataEntrega() {
        return dataEntrega;
    }

    public FormaPagamento formaPagamento() {
        return formaPagamento;
    }

    public CondicaoPagamento condicaoPagamento() {
        return condicaoPagamento;
    }

    public Dinheiro valorEntrada() {
        return valorEntrada;
    }

    public LocalDate dataPagamentoRestante() {
        return dataPagamentoRestante;
    }

    public int numeroParcelas() {
        return numeroParcelas;
    }

    public StatusPagamento statusPagamento() {
        return statusPagamento;
    }

    public LocalDate dataPagamento() {
        return dataPagamento;
    }

    public StatusEntrega statusEntrega() {
        return statusEntrega;
    }

    public List<ItemPedido> itens() {
        return List.copyOf(itens);
    }
}