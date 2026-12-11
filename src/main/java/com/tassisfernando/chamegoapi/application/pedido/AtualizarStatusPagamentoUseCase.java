package com.tassisfernando.chamegoapi.application.pedido;

import com.tassisfernando.chamegoapi.domain.compartilhado.EntidadeNaoEncontrada;
import com.tassisfernando.chamegoapi.domain.compartilhado.RegraDeNegocioViolada;
import com.tassisfernando.chamegoapi.domain.pedido.Pedido;
import com.tassisfernando.chamegoapi.domain.pedido.PedidoRepository;
import com.tassisfernando.chamegoapi.domain.pedido.StatusPagamento;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@Service
public class AtualizarStatusPagamentoUseCase {

    private final PedidoRepository pedidoRepository;

    public AtualizarStatusPagamentoUseCase(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    @Transactional
    public Pedido executar(UUID pedidoId, StatusPagamento statusPagamento, LocalDate dataPagamento) {
        if (statusPagamento == null) {
            throw new RegraDeNegocioViolada("status de pagamento é obrigatório");
        }
        if (statusPagamento == StatusPagamento.PARCIAL) {
            throw new RegraDeNegocioViolada(
                    "use a edição completa do pedido para registrar pagamento parcial (entrada)");
        }
        Pedido pedido = pedidoRepository
                .buscarPorId(pedidoId)
                .orElseThrow(() -> EntidadeNaoEncontrada.de("Pedido", pedidoId));
        if (statusPagamento == StatusPagamento.PAGO) {
            pedido.marcarComoPago(dataPagamento);
        } else {
            pedido.marcarComoPendente();
        }
        return pedidoRepository.salvar(pedido);
    }
}