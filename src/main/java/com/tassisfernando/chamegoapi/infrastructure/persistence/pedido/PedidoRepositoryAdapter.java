package com.tassisfernando.chamegoapi.infrastructure.persistence.pedido;

import com.tassisfernando.chamegoapi.domain.compartilhado.Dinheiro;
import com.tassisfernando.chamegoapi.domain.compartilhado.Pagina;
import com.tassisfernando.chamegoapi.domain.compartilhado.PercentualDesconto;
import com.tassisfernando.chamegoapi.domain.pedido.CondicaoPagamento;
import com.tassisfernando.chamegoapi.domain.pedido.FormaPagamento;
import com.tassisfernando.chamegoapi.domain.pedido.ItemPedido;
import com.tassisfernando.chamegoapi.domain.pedido.NaturezaPedido;
import com.tassisfernando.chamegoapi.domain.pedido.Pedido;
import com.tassisfernando.chamegoapi.domain.pedido.PedidoRepository;
import com.tassisfernando.chamegoapi.domain.pedido.SelecaoKitOpcional;
import com.tassisfernando.chamegoapi.domain.pedido.StatusEntrega;
import com.tassisfernando.chamegoapi.domain.pedido.StatusPagamento;
import com.tassisfernando.chamegoapi.domain.pedido.StatusPedido;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Repository
public class PedidoRepositoryAdapter implements PedidoRepository {

    private final PedidoJpaRepository jpaRepository;

    public PedidoRepositoryAdapter(PedidoJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    @Transactional
    public Pedido salvar(Pedido pedido) {
        PedidoJpaEntity salva = jpaRepository.save(paraJpa(pedido));
        inicializarColecoes(List.of(salva));
        return paraDominio(salva);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Pedido> buscarPorId(UUID id) {
        return jpaRepository.buscarComItens(id).map(entidade -> {
            inicializarColecoes(List.of(entidade));
            return paraDominio(entidade);
        });
    }

    @Override
    @Transactional(readOnly = true)
    public List<Pedido> listarPorPeriodo(LocalDate inicio, LocalDate fim) {
        List<PedidoJpaEntity> entidades = jpaRepository.listarPorPeriodo(inicio, fim);
        inicializarColecoes(entidades);
        return entidades.stream().map(this::paraDominio).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Pagina<Pedido> listarPorPeriodo(LocalDate inicio, LocalDate fim, int pagina, int tamanho) {
        Page<PedidoJpaEntity> page = jpaRepository.listarPorPeriodo(
                inicio, fim, PageRequest.of(pagina, tamanho, Sort.by("dataPedido").descending()));
        return mapearPagina(page);
    }

    @Override
    @Transactional(readOnly = true)
    public Pagina<Pedido> listarPorPeriodo(
            LocalDate inicio, LocalDate fim, StatusPedido status, int pagina, int tamanho) {
        String statusFiltro = status == null ? null : status.name();
        Page<PedidoJpaEntity> page = jpaRepository.listarPorPeriodo(
                inicio,
                fim,
                statusFiltro,
                PageRequest.of(pagina, tamanho, Sort.by("dataPedido").descending()));
        return mapearPagina(page);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Pedido> listarPorCliente(UUID clienteId) {
        List<PedidoJpaEntity> entidades = jpaRepository.findByClienteId(clienteId);
        List<UUID> ids = entidades.stream().map(PedidoJpaEntity::getId).toList();
        return mapearNaOrdem(ids, jpaRepository.buscarComItensPorIds(ids));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Pedido> listarPorDataEntrega(LocalDate inicio, LocalDate fim) {
        List<PedidoJpaEntity> entidades = jpaRepository.listarPorDataEntrega(inicio, fim);
        inicializarColecoes(entidades);
        return entidades.stream().map(this::paraDominio).toList();
    }

    @Override
    @Transactional
    public void excluir(UUID id) {
        jpaRepository.deleteById(id);
    }

    private Pagina<Pedido> mapearPagina(Page<PedidoJpaEntity> page) {
        List<UUID> ids = page.getContent().stream().map(PedidoJpaEntity::getId).toList();
        List<Pedido> conteudo = mapearNaOrdem(ids, jpaRepository.buscarComItensPorIds(ids));
        return Pagina.de(conteudo, page.getNumber(), page.getSize(), page.getTotalElements());
    }

    private List<Pedido> mapearNaOrdem(List<UUID> idsNaOrdem, Collection<PedidoJpaEntity> carregados) {
        if (idsNaOrdem.isEmpty()) {
            return List.of();
        }
        Map<UUID, PedidoJpaEntity> porId = carregados.stream()
                .collect(Collectors.toMap(
                        PedidoJpaEntity::getId, Function.identity(), (a, b) -> a, LinkedHashMap::new));
        inicializarColecoes(porId.values());
        return idsNaOrdem.stream()
                .map(porId::get)
                .filter(entidade -> entidade != null)
                .map(this::paraDominio)
                .toList();
    }

    /** Dispara o batch load de {@code opcionaisKit} com a sessão ainda aberta. */
    private static void inicializarColecoes(Collection<PedidoJpaEntity> pedidos) {
        for (PedidoJpaEntity pedido : pedidos) {
            for (ItemPedidoJpaEntity item : pedido.getItens()) {
                item.getOpcionaisKit().size();
            }
        }
    }

    private PedidoJpaEntity paraJpa(Pedido pedido) {
        PedidoJpaEntity entidade = jpaRepository.findById(pedido.id()).orElseGet(PedidoJpaEntity::new);
        entidade.setId(pedido.id());
        entidade.setClienteId(pedido.clienteId());
        entidade.setDataPedido(pedido.dataPedido());
        entidade.setStatus(pedido.status().name());
        entidade.setNatureza(pedido.natureza().name());
        entidade.setObservacao(pedido.observacao());
        entidade.setDescontoPercentual(pedido.descontoPercentual().valor());
        entidade.setDataEntrega(pedido.dataEntrega());
        entidade.setFormaPagamento(pedido.formaPagamento().name());
        entidade.setCondicaoPagamento(pedido.condicaoPagamento().name());
        entidade.setValorEntrada(pedido.valorEntrada().valor());
        entidade.setDataPagamentoRestante(pedido.dataPagamentoRestante());
        entidade.setNumeroParcelas(pedido.numeroParcelas());
        entidade.setStatusPagamento(pedido.statusPagamento().name());
        entidade.setDataPagamento(pedido.dataPagamento());
        entidade.setStatusEntrega(pedido.statusEntrega().name());
        entidade.getItens().clear();
        for (ItemPedido item : pedido.itens()) {
            ItemPedidoJpaEntity linha = new ItemPedidoJpaEntity();
            linha.setId(UUID.randomUUID());
            linha.setPedido(entidade);
            linha.setProdutoId(item.produtoId());
            linha.setQuantidade(item.quantidade());
            linha.setPrecoUnitario(item.precoUnitario().valor());
            linha.setCustoUnitario(item.custoUnitario().valor());
            linha.setDescontoPercentual(item.descontoPercentual().valor());
            for (SelecaoKitOpcional opcional : item.opcionaisSelecionados()) {
                ItemPedidoKitOpcionalJpaEntity opc = new ItemPedidoKitOpcionalJpaEntity();
                opc.setId(UUID.randomUUID());
                opc.setItemPedido(linha);
                opc.setItemProdutoId(opcional.itemProdutoId());
                opc.setItemInsumoId(opcional.itemInsumoId());
                linha.getOpcionaisKit().add(opc);
            }
            entidade.getItens().add(linha);
        }
        return entidade;
    }

    private Pedido paraDominio(PedidoJpaEntity entidade) {
        List<ItemPedido> itens = entidade.getItens().stream()
                .map(item -> new ItemPedido(
                        item.getProdutoId(),
                        item.getQuantidade(),
                        Dinheiro.de(item.getPrecoUnitario()),
                        Dinheiro.de(item.getCustoUnitario()),
                        PercentualDesconto.de(item.getDescontoPercentual()),
                        item.getOpcionaisKit().stream()
                                .map(opc -> new SelecaoKitOpcional(opc.getItemProdutoId(), opc.getItemInsumoId()))
                                .toList()))
                .toList();
        return Pedido.reconstituir(
                entidade.getId(),
                entidade.getClienteId(),
                entidade.getDataPedido(),
                StatusPedido.valueOf(entidade.getStatus()),
                NaturezaPedido.valueOf(entidade.getNatureza()),
                entidade.getObservacao(),
                PercentualDesconto.de(entidade.getDescontoPercentual()),
                entidade.getDataEntrega(),
                FormaPagamento.valueOf(entidade.getFormaPagamento()),
                CondicaoPagamento.valueOf(entidade.getCondicaoPagamento()),
                entidade.getValorEntrada(),
                entidade.getDataPagamentoRestante(),
                entidade.getNumeroParcelas(),
                StatusPagamento.valueOf(entidade.getStatusPagamento()),
                entidade.getDataPagamento(),
                StatusEntrega.valueOf(entidade.getStatusEntrega()),
                itens);
    }
}
