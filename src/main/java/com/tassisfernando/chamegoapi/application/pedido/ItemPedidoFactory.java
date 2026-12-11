package com.tassisfernando.chamegoapi.application.pedido;

import com.tassisfernando.chamegoapi.domain.compartilhado.Dinheiro;
import com.tassisfernando.chamegoapi.domain.compartilhado.PercentualDesconto;
import com.tassisfernando.chamegoapi.domain.pedido.ItemPedido;
import com.tassisfernando.chamegoapi.domain.pedido.SelecaoKitOpcional;
import com.tassisfernando.chamegoapi.domain.produto.Produto;

import java.util.List;

final class ItemPedidoFactory {

    private ItemPedidoFactory() {}

    static ItemPedido criar(Produto produto, ItemPedidoComando comando) {
        Dinheiro preco = comando.precoUnitario() == null
                ? produto.precoVenda()
                : Dinheiro.de(comando.precoUnitario());
        List<SelecaoKitOpcional> opcionais = comando.opcionaisKit() == null
                ? List.of()
                : comando.opcionaisKit().stream()
                        .map(o -> new SelecaoKitOpcional(o.itemProdutoId(), o.itemInsumoId()))
                        .toList();
        return new ItemPedido(
                produto.id(),
                comando.quantidade(),
                preco,
                produto.custoPadrao(),
                PercentualDesconto.de(comando.descontoPercentual()),
                opcionais);
    }
}