package com.tassisfernando.chamegoapi.application.cliente;

import com.tassisfernando.chamegoapi.domain.cliente.Cliente;
import com.tassisfernando.chamegoapi.domain.cliente.ClienteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static com.tassisfernando.chamegoapi.suporte.FixturesDominio.cliente;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DesativarClienteUseCaseTest {

    @Mock
    private ClienteRepository clienteRepository;

    private DesativarClienteUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new DesativarClienteUseCase(clienteRepository);
    }

    @Test
    void deveDesativarClienteAtivo() {
        Cliente existente = cliente("Cliente Desativar");
        when(clienteRepository.buscarPorId(existente.id())).thenReturn(Optional.of(existente));
        when(clienteRepository.salvar(any(Cliente.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Cliente resultado = useCase.executar(existente.id());

        assertFalse(resultado.ativo());
        verify(clienteRepository).salvar(existente);
    }
}