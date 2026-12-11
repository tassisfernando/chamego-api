package com.tassisfernando.chamegoapi.infrastructure.persistence.pedido;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "item_pedido_kit_opcional")
public class ItemPedidoKitOpcionalJpaEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_pedido_id", nullable = false)
    private ItemPedidoJpaEntity itemPedido;

    @Column(name = "item_produto_id")
    private UUID itemProdutoId;

    @Column(name = "item_insumo_id")
    private UUID itemInsumoId;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public ItemPedidoJpaEntity getItemPedido() {
        return itemPedido;
    }

    public void setItemPedido(ItemPedidoJpaEntity itemPedido) {
        this.itemPedido = itemPedido;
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
}