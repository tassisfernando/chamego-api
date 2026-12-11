package com.tassisfernando.chamegoapi.infrastructure.persistence.produto;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "kit_itens")
public class KitItemJpaEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kit_id", nullable = false)
    private ProdutoJpaEntity kit;

    @Column(name = "item_produto_id")
    private UUID itemProdutoId;

    @Column(name = "item_insumo_id")
    private UUID itemInsumoId;

    @Column(nullable = false)
    private BigDecimal quantidade;

    @Column(nullable = false)
    private boolean obrigatorio = true;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public ProdutoJpaEntity getKit() {
        return kit;
    }

    public void setKit(ProdutoJpaEntity kit) {
        this.kit = kit;
    }

    public UUID getItemProdutoId() {
        return itemProdutoId;
    }

    public void setItemProdutoId(UUID itemProdutoId) {
        this.itemProdutoId = itemProdutoId;
    }

    public UUID getItemInsumoId() {
        return itemInsumoId;
    }

    public void setItemInsumoId(UUID itemInsumoId) {
        this.itemInsumoId = itemInsumoId;
    }

    public BigDecimal getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(BigDecimal quantidade) {
        this.quantidade = quantidade;
    }

    public boolean isObrigatorio() {
        return obrigatorio;
    }

    public void setObrigatorio(boolean obrigatorio) {
        this.obrigatorio = obrigatorio;
    }
}