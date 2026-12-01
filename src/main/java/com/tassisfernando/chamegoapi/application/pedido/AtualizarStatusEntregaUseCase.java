package com.tassisfernando.chamegoapi.application.pedido;

import com.tassisfernando.chamegoapi.domain.compartilhado.EntidadeNaoEncontrada;
import com.tassisfernando.chamegoapi.domain.compartilhado.RegraDeNegocioViolada;
import com.tassisfernando.chamegoapi.domain.pedido.Pedido;
import com.tassisfernando.chamegoapi.domain.pedido.PedidoRepository;
import com.tassisfernando.chamegoapi.domain.pedido.StatusEntrega;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class AtualizarStatusEntregaUseCase {

    private final PedidoRepository pedidoRepository;

    public AtualizarStatusEntregaUseCase(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    @Transactional
    public Pedido executar(UUID pedidoId, StatusEntrega statusEntrega) {
        if (statusEntrega == null) {
            throw new RegraDeNegocioViolada("status de entrega é obrigatório");
        }
        Pedido pedido = pedidoRepository
                .buscarPorId(pedidoId)
                .orElseThrow(() -> EntidadeNaoEncontrada.de("Pedido", pedidoId));
        if (statusEntrega == StatusEntrega.ENTREGUE) {
            pedido.marcarComoEntregue();
        } else {
            pedido.reverterEntrega();
        }
        return pedidoRepository.salvar(pedido);
    }
}