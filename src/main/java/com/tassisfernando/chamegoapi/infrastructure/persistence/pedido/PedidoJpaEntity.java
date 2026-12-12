package com.tassisfernando.chamegoapi.infrastructure.persistence.pedido;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import org.hibernate.annotations.BatchSize;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "pedido")
public class PedidoJpaEntity {

    @Id
    private UUID id;

    @Column(name = "cliente_id", nullable = false)
    private UUID clienteId;

    @Column(name = "data_pedido", nullable = false)
    private LocalDate dataPedido;

    @Column(nullable = false)
    private String status;

    @Column(nullable = false)
    private String natureza;

    private String observacao;

    @Column(name = "desconto_percentual", nullable = false)
    private java.math.BigDecimal descontoPercentual = java.math.BigDecimal.ZERO;

    @Column(name = "data_entrega")
    private LocalDate dataEntrega;

    @Column(name = "forma_pagamento", nullable = false)
    private String formaPagamento = "PIX";

    @Column(name = "condicao_pagamento", nullable = false)
    private String condicaoPagamento = "A_VISTA";

    @Column(name = "valor_entrada", nullable = false)
    private java.math.BigDecimal valorEntrada = java.math.BigDecimal.ZERO;

    @Column(name = "data_pagamento_restante")
    private LocalDate dataPagamentoRestante;

    @Column(name = "numero_parcelas", nullable = false)
    private int numeroParcelas = 1;

    @Column(name = "status_pagamento", nullable = false)
    private String statusPagamento = "PENDENTE";

    @Column(name = "status_entrega", nullable = false)
    private String statusEntrega = "PENDENTE";

    @Column(name = "data_pagamento")
    private LocalDate dataPagamento;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    @BatchSize(size = 50)
    private List<ItemPedidoJpaEntity> itens = new ArrayList<>();

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getClienteId() {
        return clienteId;
    }

    public void setClienteId(UUID clienteId) {
        this.clienteId = clienteId;
    }

    public LocalDate getDataPedido() {
        return dataPedido;
    }

    public void setDataPedido(LocalDate dataPedido) {
        this.dataPedido = dataPedido;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getNatureza() {
        return natureza;
    }

    public void setNatureza(String natureza) {
        this.natureza = natureza;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

    public java.math.BigDecimal getDescontoPercentual() {
        return descontoPercentual;
    }

    public void setDescontoPercentual(java.math.BigDecimal descontoPercentual) {
        this.descontoPercentual = descontoPercentual;
    }

    public LocalDate getDataEntrega() {
        return dataEntrega;
    }

    public void setDataEntrega(LocalDate dataEntrega) {
        this.dataEntrega = dataEntrega;
    }

    public String getFormaPagamento() {
        return formaPagamento;
    }

    public void setFormaPagamento(String formaPagamento) {
        this.formaPagamento = formaPagamento;
    }

    public String getCondicaoPagamento() {
        return condicaoPagamento;
    }

    public void setCondicaoPagamento(String condicaoPagamento) {
        this.condicaoPagamento = condicaoPagamento;
    }

    public java.math.BigDecimal getValorEntrada() {
        return valorEntrada;
    }

    public void setValorEntrada(java.math.BigDecimal valorEntrada) {
        this.valorEntrada = valorEntrada;
    }

    public LocalDate getDataPagamentoRestante() {
        return dataPagamentoRestante;
    }

    public void setDataPagamentoRestante(LocalDate dataPagamentoRestante) {
        this.dataPagamentoRestante = dataPagamentoRestante;
    }

    public int getNumeroParcelas() {
        return numeroParcelas;
    }

    public void setNumeroParcelas(int numeroParcelas) {
        this.numeroParcelas = numeroParcelas;
    }

    public String getStatusPagamento() {
        return statusPagamento;
    }

    public void setStatusPagamento(String statusPagamento) {
        this.statusPagamento = statusPagamento;
    }

    public String getStatusEntrega() {
        return statusEntrega;
    }

    public void setStatusEntrega(String statusEntrega) {
        this.statusEntrega = statusEntrega;
    }

    public LocalDate getDataPagamento() {
        return dataPagamento;
    }

    public void setDataPagamento(LocalDate dataPagamento) {
        this.dataPagamento = dataPagamento;
    }

    public List<ItemPedidoJpaEntity> getItens() {
        return itens;
    }
}
