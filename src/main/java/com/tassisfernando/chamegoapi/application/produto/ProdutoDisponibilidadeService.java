package com.tassisfernando.chamegoapi.application.produto;

import com.tassisfernando.chamegoapi.domain.insumo.InsumoRepository;
import com.tassisfernando.chamegoapi.domain.produto.ItemKit;
import com.tassisfernando.chamegoapi.domain.produto.KitDisponibilidade;
import com.tassisfernando.chamegoapi.domain.produto.Produto;
import com.tassisfernando.chamegoapi.domain.produto.ProdutoRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class ProdutoDisponibilidadeService {

    private final ProdutoRepository produtoRepository;
    private final InsumoRepository insumoRepository;

    public ProdutoDisponibilidadeService(ProdutoRepository produtoRepository, InsumoRepository insumoRepository) {
        this.produtoRepository = produtoRepository;
        this.insumoRepository = insumoRepository;
    }

    public KitDisponibilidade.Resultado calcular(Produto produto) {
        if (!produto.possuiComposicaoKit()) {
            return new KitDisponibilidade.Resultado(produto.estoqueAtual(), null, null);
        }
        Map<UUID, BigDecimal> estoquesProduto = new HashMap<>();
        Map<UUID, BigDecimal> estoquesInsumo = new HashMap<>();
        for (ItemKit item : produto.kitItens()) {
            if (!item.obrigatorio()) {
                continue;
            }
            if (item.ehProduto()) {
                estoquesProduto.computeIfAbsent(
                        item.itemProdutoId(),
                        id -> produtoRepository
                                .buscarPorId(id)
                                .map(p -> BigDecimal.valueOf(p.estoqueAtual()))
                                .orElse(BigDecimal.ZERO));
            } else {
                estoquesInsumo.computeIfAbsent(
                        item.itemInsumoId(),
                        id -> insumoRepository
                                .buscarPorId(id)
                                .map(i -> i.estoqueAtual().valor())
                                .orElse(BigDecimal.ZERO));
            }
        }
        return KitDisponibilidade.calcular(produto.kitItens(), estoquesProduto, estoquesInsumo);
    }
}