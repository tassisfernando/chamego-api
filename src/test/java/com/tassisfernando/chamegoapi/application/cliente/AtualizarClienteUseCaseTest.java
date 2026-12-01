package com.tassisfernando.chamegoapi.application.cliente;

import com.tassisfernando.chamegoapi.domain.cliente.Cliente;
import com.tassisfernando.chamegoapi.domain.cliente.ClienteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static com.tassisfernando.chamegoapi.suporte.FixturesDominio.cliente;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AtualizarClienteUseCaseTest {

    @Mock
    private ClienteRepository clienteRepository;

    private AtualizarClienteUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new AtualizarClienteUseCase(clienteRepository);
    }

    @Test
    void deveAtualizarClienteAtivoSemAlterarIdentidade() {
        Cliente existente = cliente("Maressa");
        when(clienteRepository.buscarPorId(existente.id())).thenReturn(Optional.of(existente));
        when(clienteRepository.salvar(any(Cliente.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Cliente atualizado = useCase.executar(new AtualizarClienteComando(
                existente.id(),
                "Maressa Atualizada",
                "31900001111",
                "Ipatinga",
                "MG",
                LocalDate.of(1992, 5, 10)));

        assertEquals("Maressa Atualizada", atualizado.nome());
        assertTrue(atualizado.ativo());
        ArgumentCaptor<Cliente> captor = ArgumentCaptor.forClass(Cliente.class);
        verify(clienteRepository).salvar(captor.capture());
        assertEquals(existente.id(), captor.getValue().id());
    }
}