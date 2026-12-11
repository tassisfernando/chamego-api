package com.tassisfernando.chamegoapi.application.pedido;

import com.tassisfernando.chamegoapi.domain.compartilhado.EntidadeNaoEncontrada;
import com.tassisfernando.chamegoapi.domain.compartilhado.Quantidade;
import com.tassisfernando.chamegoapi.domain.compartilhado.RegraDeNegocioViolada;
import com.tassisfernando.chamegoapi.domain.estoque.MovimentoEstoque;
import com.tassisfernando.chamegoapi.domain.estoque.MovimentoEstoqueRepository;
import com.tassisfernando.chamegoapi.domain.estoque.OrigemMovimento;
import com.tassisfernando.chamegoapi.domain.insumo.Insumo;
import com.tassisfernando.chamegoapi.domain.insumo.InsumoRepository;
import com.tassisfernando.chamegoapi.domain.pedido.ItemPedido;
import com.tassisfernando.chamegoapi.domain.pedido.Pedido;
import com.tassisfernando.chamegoapi.domain.pedido.SelecaoKitOpcional;
import com.tassisfernando.chamegoapi.domain.produto.ItemKit;
import com.tassisfernando.chamegoapi.domain.produto.Produto;
import com.tassisfernando.chamegoapi.domain.produto.ProdutoRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Service
public class PedidoEstoqueService {

    private final ProdutoRepository produtoRepository;
    private final InsumoRepository insumoRepository;
    private final MovimentoEstoqueRepository movimentoEstoqueRepository;

    public PedidoEstoqueService(
            ProdutoRepository produtoRepository,
            InsumoRepository insumoRepository,
            MovimentoEstoqueRepository movimentoEstoqueRepository) {
        this.produtoRepository = produtoRepository;
        this.insumoRepository = insumoRepository;
        this.movimentoEstoqueRepository = movimentoEstoqueRepository;
    }

    public void aplicarSaidaEstoque(Pedido pedido) {
        for (ItemPedido item : pedido.itens()) {
            Produto produto = produtoRepository
                    .buscarPorId(item.produtoId())
                    .orElseThrow(() -> EntidadeNaoEncontrada.de("Produto", item.produtoId()));
            if (produto.possuiComposicaoKit()) {
                aplicarSaidaKit(pedido, produto, item, false);
            } else {
                produto.sairEstoque(item.quantidade());
                produtoRepository.salvar(produto);
                movimentoEstoqueRepository.salvar(MovimentoEstoque.saidaProduto(
                        produto.id(),
                        Quantidade.unidades(item.quantidade()),
                        OrigemMovimento.VENDA,
                        pedido.id(),
                        pedido.dataPedido()));
            }
        }
    }

    public void reverterSaidaEstoque(Pedido pedido) {
        for (ItemPedido item : pedido.itens()) {
            Produto produto = produtoRepository
                    .buscarPorId(item.produtoId())
                    .orElseThrow(() -> EntidadeNaoEncontrada.de("Produto", item.produtoId()));
            if (produto.possuiComposicaoKit()) {
                aplicarSaidaKit(pedido, produto, item, true);
            } else {
                produto.entrarEstoque(item.quantidade());
                produtoRepository.salvar(produto);
                movimentoEstoqueRepository.salvar(MovimentoEstoque.entradaProduto(
                        produto.id(),
                        Quantidade.unidades(item.quantidade()),
                        OrigemMovimento.CANCELAMENTO,
                        pedido.id(),
                        pedido.dataPedido()));
            }
        }
    }

    private void aplicarSaidaKit(Pedido pedido, Produto kit, ItemPedido item, boolean reverter) {
        Set<UUID> opcionaisProduto = new HashSet<>();
        Set<UUID> opcionaisInsumo = new HashSet<>();
        for (SelecaoKitOpcional opc : item.opcionaisSelecionados()) {
            if (opc.itemProdutoId() != null) {
                opcionaisProduto.add(opc.itemProdutoId());
            }
            if (opc.itemInsumoId() != null) {
                opcionaisInsumo.add(opc.itemInsumoId());
            }
        }

        for (ItemKit componente : kit.kitItens()) {
            boolean incluir = componente.obrigatorio()
                    || (componente.ehProduto() && opcionaisProduto.contains(componente.itemProdutoId()))
                    || (componente.ehInsumo() && opcionaisInsumo.contains(componente.itemInsumoId()));
            if (!incluir) {
                continue;
            }
            BigDecimal quantidadeTotal = componente
                    .quantidade()
                    .multiply(BigDecimal.valueOf(item.quantidade()))
                    .setScale(3, RoundingMode.HALF_UP);
            if (componente.ehProduto()) {
                movimentarProdutoComponente(pedido, componente.itemProdutoId(), quantidadeTotal, reverter);
            } else {
                movimentarInsumoComponente(pedido, componente.itemInsumoId(), quantidadeTotal, reverter);
            }
        }

        for (SelecaoKitOpcional opc : item.opcionaisSelecionados()) {
            boolean existe = kit.kitItens().stream().anyMatch(c -> !c.obrigatorio()
                    && ((opc.itemProdutoId() != null && opc.itemProdutoId().equals(c.itemProdutoId()))
                            || (opc.itemInsumoId() != null && opc.itemInsumoId().equals(c.itemInsumoId()))));
            if (!existe) {
                throw new RegraDeNegocioViolada("item opcional selecionado não pertence ao kit " + kit.nome());
            }
        }
    }

    private void movimentarProdutoComponente(
            Pedido pedido, UUID produtoId, BigDecimal quantidade, boolean reverter) {
        int unidades = quantidade.setScale(0, RoundingMode.UP).intValue();
        if (unidades <= 0) {
            return;
        }
        Produto produto = produtoRepository
                .buscarPorId(produtoId)
                .orElseThrow(() -> EntidadeNaoEncontrada.de("Produto", produtoId));
        if (reverter) {
            produto.entrarEstoque(unidades);
            produtoRepository.salvar(produto);
            movimentoEstoqueRepository.salvar(MovimentoEstoque.entradaProduto(
                    produto.id(),
                    Quantidade.unidades(unidades),
                    OrigemMovimento.CANCELAMENTO,
                    pedido.id(),
                    pedido.dataPedido()));
        } else {
            produto.sairEstoque(unidades);
            produtoRepository.salvar(produto);
            movimentoEstoqueRepository.salvar(MovimentoEstoque.saidaProduto(
                    produto.id(),
                    Quantidade.unidades(unidades),
                    OrigemMovimento.VENDA,
                    pedido.id(),
                    pedido.dataPedido()));
        }
    }

    private void movimentarInsumoComponente(
            Pedido pedido, UUID insumoId, BigDecimal quantidade, boolean reverter) {
        if (quantidade.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        Insumo insumo = insumoRepository
                .buscarPorId(insumoId)
                .orElseThrow(() -> EntidadeNaoEncontrada.de("Insumo", insumoId));
        Quantidade qtd = Quantidade.de(quantidade, insumo.unidadeMedida());
        if (reverter) {
            insumo.registrarEntrada(qtd, insumo.custoMedio());
            insumoRepository.salvar(insumo);
            movimentoEstoqueRepository.salvar(MovimentoEstoque.entradaInsumo(
                    insumo.id(),
                    qtd,
                    OrigemMovimento.CANCELAMENTO,
                    pedido.id(),
                    pedido.dataPedido()));
        } else {
            insumo.registrarSaida(qtd);
            insumoRepository.salvar(insumo);
            movimentoEstoqueRepository.salvar(MovimentoEstoque.saidaInsumo(
                    insumo.id(),
                    qtd,
                    OrigemMovimento.VENDA,
                    pedido.id(),
                    pedido.dataPedido()));
        }
    }
}