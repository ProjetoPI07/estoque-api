package com.construmoveis.backend.service;

import com.construmoveis.backend.dto.cliente.ClienteRequestDTO;
import com.construmoveis.backend.dto.cliente.ClienteResponseDTO;
import com.construmoveis.backend.entity.Cliente;
import com.construmoveis.backend.exception.ClienteNaoEncontradoException;
import com.construmoveis.backend.exception.EmailJaCadastradoException;
import com.construmoveis.backend.repository.ClienteRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private ClienteService clienteService;

    @Test
    @DisplayName("Deve retornar uma lista de clientes")
    void deveListarClientesComSucesso(){
        Cliente cliente1 = new Cliente();
        cliente1.setId(1);
        cliente1.setNome("Gabriel Silva");
        cliente1.setEmail("gabriel@email.com");
        cliente1.setTelefone("11999991111");

        Cliente cliente2 = new Cliente();
        cliente2.setId(2);
        cliente2.setNome("Ana Souza");
        cliente2.setEmail("ana@email.com");
        cliente2.setTelefone("11999992222");

        List<Cliente> clientes = List.of(cliente1, cliente2);

        when(clienteRepository.findAll()).thenReturn(clientes);

        List<ClienteResponseDTO> resultado = clienteService.listar();

        Assertions.assertEquals(2, resultado.size());
        Assertions.assertEquals("Gabriel Silva", resultado.get(0).getNome());
        Assertions.assertEquals("Ana Souza", resultado.get(1).getNome());
    }

    @Nested
    @DisplayName("Método Cadastrar Cliente")
    class Cadastrar {
        @Test
        @DisplayName("Deve cadastrar um novo cliente quando o e-mail ainda não estiver em uso")
        void deveCadastrarClienteComSucesso() {
            ClienteRequestDTO clienteDto = new ClienteRequestDTO();
            clienteDto.setNome("Marina Silva");
            clienteDto.setEmail("marina@email.com");
            clienteDto.setTelefone("11988887777");

            Cliente clienteSalvo = new Cliente();
            clienteSalvo.setId(1);
            clienteSalvo.setNome("Marina Silva");
            clienteSalvo.setEmail("marina@email.com");
            clienteSalvo.setTelefone("11988887777");

            Mockito.when(clienteRepository.existsByEmail("marina@email.com")).thenReturn(false);
            Mockito.when(clienteRepository.save(Mockito.any(Cliente.class))).thenReturn(clienteSalvo);

            ClienteResponseDTO resultado = clienteService.cadastrar(clienteDto);

            Assertions.assertEquals("Marina Silva", resultado.getNome());
            Assertions.assertEquals("marina@email.com", resultado.getEmail());
            Assertions.assertEquals("11988887777", resultado.getTelefone());
            Assertions.assertInstanceOf(Integer.class, resultado.getId());
        }

        @Test
        @DisplayName("Deve lançar EmailJaCadastradoException quando o e-mail já estiver cadastrado")
        void deveLancarExcecaoQuandoEmailJaCadastrado() {
            ClienteRequestDTO clienteDto = new ClienteRequestDTO();
            clienteDto.setNome("João Santos");
            clienteDto.setEmail("joao@email.com");
            clienteDto.setTelefone("11988887777");

            Mockito.when(clienteRepository.existsByEmail("joao@email.com")).thenReturn(true);

            Assertions.assertThrows(EmailJaCadastradoException.class, () -> clienteService.cadastrar(clienteDto));

            Mockito.verify(clienteRepository, Mockito.never()).save(Mockito.any(Cliente.class));
        }
    }

    @Nested
    @DisplayName("Método Atualizar Cliente")
    class Atualizar {

        @Test
        @DisplayName("Deve atualizar um cliente existente com sucesso")
        void deveAtualizarClienteComSucesso() {
            Integer id = 1;

            ClienteRequestDTO clienteDto = new ClienteRequestDTO();
            clienteDto.setNome("Marina Atualizada");
            clienteDto.setEmail("marina.nova@email.com");
            clienteDto.setTelefone("11977776666");

            Cliente clienteAtualizado = new Cliente();
            clienteAtualizado.setId(id);
            clienteAtualizado.setNome("Marina Atualizada");
            clienteAtualizado.setEmail("marina.nova@email.com");
            clienteAtualizado.setTelefone("11977776666");

            Mockito.when(clienteRepository.existsById(id)).thenReturn(true);
            Mockito.when(clienteRepository.existsByEmailAndIdNot("marina.nova@email.com", id)).thenReturn(false);
            Mockito.when(clienteRepository.save(Mockito.any(Cliente.class))).thenReturn(clienteAtualizado);

            ClienteResponseDTO resultado = clienteService.atualizar(id, clienteDto);

            Assertions.assertEquals(id, resultado.getId());
            Assertions.assertEquals("Marina Atualizada", resultado.getNome());
            Assertions.assertEquals("marina.nova@email.com", resultado.getEmail());
            Assertions.assertEquals("11977776666", resultado.getTelefone());
            Mockito.verify(clienteRepository, Mockito.times(1)).save(Mockito.any(Cliente.class));
        }

        @Test
        @DisplayName("Deve lançar ClienteNaoEncontradoException quando o ID não existir na atualização")
        void deveLancarExcecaoQuandoClienteNaoEncontradoParaAtualizar() {
            Integer idInexistente = 99;

            ClienteRequestDTO clienteDto = new ClienteRequestDTO();
            clienteDto.setNome("Marina Silva");
            clienteDto.setEmail("marina@email.com");
            clienteDto.setTelefone("11988887777");

            Mockito.when(clienteRepository.existsById(idInexistente)).thenReturn(false);

            ClienteNaoEncontradoException exception = Assertions.assertThrows(ClienteNaoEncontradoException.class, () -> clienteService.atualizar(idInexistente, clienteDto));

            Assertions.assertEquals("Cliente não encontrado", exception.getMessage());
            Mockito.verify(clienteRepository, Mockito.never()).existsByEmailAndIdNot(Mockito.anyString(), Mockito.anyInt());
            Mockito.verify(clienteRepository, Mockito.never()).save(Mockito.any(Cliente.class));
        }

        @Test
        @DisplayName("Deve lançar EmailJaCadastradoException ao atualizar com e-mail já pertencente a outro cliente")
        void deveLancarExcecaoQuandoEmailJaPertenceAOutroCliente() {
            Integer id = 1;

            ClienteRequestDTO clienteDto = new ClienteRequestDTO();
            clienteDto.setNome("Marina Silva");
            clienteDto.setEmail("outro@email.com");
            clienteDto.setTelefone("11988887777");

            Mockito.when(clienteRepository.existsById(id)).thenReturn(true);
            Mockito.when(clienteRepository.existsByEmailAndIdNot("outro@email.com", id)).thenReturn(true);

            Assertions.assertThrows(EmailJaCadastradoException.class, () -> clienteService.atualizar(id, clienteDto));

            Mockito.verify(clienteRepository, Mockito.never()).save(Mockito.any(Cliente.class));
        }
    }

    @Nested
    @DisplayName("Método Excluir Cliente")
    class Excluir {

        @Test
        @DisplayName("Deve excluir um cliente existente com sucesso")
        void deveExcluirClienteComSucesso() {
            Integer id = 1;

            Mockito.when(clienteRepository.existsById(id)).thenReturn(true);

            Assertions.assertDoesNotThrow(() -> clienteService.excluir(id));

            Mockito.verify(clienteRepository, Mockito.times(1)).deleteById(id);
        }

        @Test
        @DisplayName("Deve lançar ClienteNaoEncontradoException quando o ID não existir na exclusão")
        void deveLancarExcecaoQuandoClienteNaoEncontradoParaExcluir() {
            Integer idInexistente = 99;

            Mockito.when(clienteRepository.existsById(idInexistente)).thenReturn(false);

            Assertions.assertThrows(ClienteNaoEncontradoException.class, () -> clienteService.excluir(idInexistente));

            Mockito.verify(clienteRepository, Mockito.never()).deleteById(Mockito.anyInt());
        }
    }
}