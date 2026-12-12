package com.tassisfernando.chamegoapi.infrastructure.persistence.pedido;

import com.tassisfernando.chamegoapi.domain.compartilhado.Pagina;
import com.tassisfernando.chamegoapi.domain.pedido.ItemPedido;
import com.tassisfernando.chamegoapi.domain.pedido.NaturezaPedido;
import com.tassisfernando.chamegoapi.domain.pedido.Pedido;
import com.tassisfernando.chamegoapi.domain.pedido.SelecaoKitOpcional;
import com.tassisfernando.chamegoapi.domain.pedido.StatusPedido;
import com.tassisfernando.chamegoapi.domain.produto.CategoriaProduto;
import com.tassisfernando.chamegoapi.domain.produto.ItemKit;
import com.tassisfernando.chamegoapi.domain.produto.Produto;
import com.tassisfernando.chamegoapi.infrastructure.persistence.produto.ProdutoRepositoryAdapter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.flyway.autoconfigure.FlywayAutoConfiguration;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static com.tassisfernando.chamegoapi.suporte.FixturesDominio.brl;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace.ANY;

/**
 * Garante que a listagem paginada de pedidos com Kit (itens + opcionaisKit + kitItens)
 * não dispara MultipleBagFetchException nem LazyInitializationException.
 */
@DataJpaTest(excludeAutoConfiguration = FlywayAutoConfiguration.class)
@AutoConfigureTestDatabase(replace = ANY)
@Import({PedidoRepositoryAdapter.class, ProdutoRepositoryAdapter.class})
@TestPropertySource(properties = {
        "spring.flyway.enabled=false",
        "spring.jpa.open-in-view=false",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class PedidoListagemComKitIT {

    @Autowired
    private PedidoRepositoryAdapter pedidoRepository;

    @Autowired
    private ProdutoRepositoryAdapter produtoRepository;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @Test
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    void listaPedidosPaginadosComKitSemExcecaoDeFetch() {
        UUID velaId = UUID.randomUUID();
        UUID kitId = UUID.randomUUID();
        UUID clienteId = UUID.randomUUID();
        LocalDate dataPedido = LocalDate.of(2026, 12, 15);
        AtomicReference<UUID> pedidoId = new AtomicReference<>();

        TransactionTemplate escrita = new TransactionTemplate(transactionManager);
        escrita.executeWithoutResult(status -> {
            Produto vela = Produto.reconstituir(
                    velaId,
                    "Lavanda 100g",
                    null,
                    CategoriaProduto.VELA,
                    100,
                    brl("32.90"),
                    brl("16.45"),
                    10,
                    true,
                    List.of(),
                    List.of());
            produtoRepository.salvar(vela);

            Produto kit = Produto.reconstituir(
                    kitId,
                    "Kit Presente",
                    null,
                    CategoriaProduto.KIT,
                    null,
                    brl("89.90"),
                    brl("40.00"),
                    0,
                    true,
                    List.of(),
                    List.of(new ItemKit(UUID.randomUUID(), velaId, null, new BigDecimal("1"), false)));
            produtoRepository.salvar(kit);

            Pedido pedido = Pedido.reconstituir(
                    UUID.randomUUID(),
                    clienteId,
                    dataPedido,
                    StatusPedido.CONFIRMADO,
                    NaturezaPedido.VENDA,
                    "pedido com kit",
                    null,
                    dataPedido.plusDays(2),
                    List.of(new ItemPedido(
                            kitId,
                            1,
                            brl("89.90"),
                            brl("40.00"),
                            null,
                            List.of(new SelecaoKitOpcional(velaId, null)))));
            pedidoRepository.salvar(pedido);
            pedidoId.set(pedido.id());
        });

        Pagina<Pedido> pagina = pedidoRepository.listarPorPeriodo(
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 31),
                null,
                0,
                20);

        assertEquals(1, pagina.conteudo().size());
        Pedido carregado = pagina.conteudo().getFirst();
        assertEquals(pedidoId.get(), carregado.id());
        assertEquals(1, carregado.itens().size());
        ItemPedido item = carregado.itens().getFirst();
        assertEquals(kitId, item.produtoId());
        assertFalse(item.opcionaisSelecionados().isEmpty());
        assertEquals(velaId, item.opcionaisSelecionados().getFirst().itemProdutoId());

        Produto kitCarregado = produtoRepository.buscarPorId(kitId).orElseThrow();
        assertTrue(kitCarregado.possuiComposicaoKit());
        assertEquals(1, kitCarregado.kitItens().size());
    }
}
