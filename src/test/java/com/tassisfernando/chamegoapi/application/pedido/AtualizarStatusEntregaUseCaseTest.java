package com.tassisfernando.chamegoapi.application.pedido;

import com.tassisfernando.chamegoapi.domain.pedido.Pedido;
import com.tassisfernando.chamegoapi.domain.pedido.PedidoRepository;
import com.tassisfernando.chamegoapi.domain.pedido.StatusEntrega;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.tassisfernando.chamegoapi.suporte.FixturesDominio.brl;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AtualizarStatusEntregaUseCaseTest {

    @Mock
    private PedidoRepository pedidoRepository;

    private AtualizarStatusEntregaUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new AtualizarStatusEntregaUseCase(pedidoRepository);
    }

    @Test
    void deveMarcarPedidoComoEntregue() {
        Pedido pedido = Pedido.reconstituir(
                UUID.randomUUID(),
                UUID.randomUUID(),
                LocalDate.now(),
                com.tassisfernando.chamegoapi.domain.pedido.StatusPedido.CONFIRMADO,
                com.tassisfernando.chamegoapi.domain.pedido.NaturezaPedido.VENDA,
                null,
                null,
                LocalDate.now().minusDays(1),
                List.of(new com.tassisfernando.chamegoapi.domain.pedido.ItemPedido(
                        UUID.randomUUID(), 1, brl("10.00"), brl("4.00"))));
        when(pedidoRepository.buscarPorId(pedido.id())).thenReturn(Optional.of(pedido));
        when(pedidoRepository.salvar(any(Pedido.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Pedido resultado = useCase.executar(pedido.id(), StatusEntrega.ENTREGUE);

        assertEquals(StatusEntrega.ENTREGUE, resultado.statusEntrega());
        assertTrue(resultado.estaEntregue());
        verify(pedidoRepository).salvar(pedido);
    }
}