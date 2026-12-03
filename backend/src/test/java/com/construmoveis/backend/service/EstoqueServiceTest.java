package com.construmoveis.backend.service;

import com.construmoveis.backend.entity.*;
import com.construmoveis.backend.exception.*;
import com.construmoveis.backend.observer.EstoqueEvento;
import com.construmoveis.backend.observer.EstoqueNotificado;
import com.construmoveis.backend.repository.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EstoqueServiceTest {

    @Mock
    private PecaRepository pecaRepository;

    @Mock
    private EstoqueRepository estoqueRepository;

    @Mock
    private EstoqueVendedorRepository estoqueVendedorRepository;

    @Mock
    private MovimentacaoEstoqueRepository movimentacaoRepository;

    @Mock
    private FuncionarioRepository funcionarioRepository;

    @Mock
    private EstoqueNotificado estoqueNotificado;

    @InjectMocks
    private EstoqueService estoqueService;

    private Peca criarPeca(int id, String nome, int limite) {
        Peca peca = new Peca();
        peca.setId(id);
        peca.setNome(nome);
        peca.setLimiteEstoque(limite);
        return peca;
    }

    private Estoque criarEstoque(int id, Peca peca, int quantidade) {
        Estoque estoque = new Estoque();
        estoque.setId(id);
        estoque.setPeca(peca);
        estoque.setQuantidade(quantidade);
        return estoque;
    }

    private Funcionario criarFuncionario(int id, String nome) {
        Funcionario funcionario = new Funcionario();
        funcionario.setId(id);
        funcionario.setNome(nome);
        return funcionario;
    }

    @Nested
    @DisplayName("Deve verificar se lista os estoques corretamente")
    class ListarTeste {

        @Test
        @DisplayName("Deve listar todos os estoques")
        void deveListarTodos() {
            Peca peca = criarPeca(1, "Dobradiça 35mm", 10);
            Estoque estoque = criarEstoque(1, peca, 20);

            when(estoqueRepository.findAll()).thenReturn(List.of(estoque));

            List<Estoque> resultado = estoqueService.listarTodos();

            assertEquals(1, resultado.size());
            verify(estoqueRepository).findAll();
        }

        @ParameterizedTest(name = "Vendedor {0} com {2} unidades da peça {1}")
        @CsvSource({
                "1, Dobradiça 35mm, 5",
                "2, Corrediça Telescópica, 12"
        })
        @DisplayName("Deve listar estoque por vendedor")
        void deveListarEstoquePorVendedor(int funcionarioId, String nomePeca, int quantidade) {
            Peca peca = criarPeca(1, nomePeca, 10);
            Funcionario funcionario = criarFuncionario(funcionarioId, "Vendedor " + funcionarioId);
            EstoqueVendedor ev = new EstoqueVendedor(funcionario, peca, quantidade);

            when(estoqueVendedorRepository.findByFuncionarioId(funcionarioId)).thenReturn(List.of(ev));

            List<EstoqueVendedor> resultado = estoqueService.listarEstoquePorVendedor(funcionarioId);

            assertEquals(1, resultado.size());
            assertEquals(quantidade, resultado.get(0).getQuantidade());
            verify(estoqueVendedorRepository).findByFuncionarioId(funcionarioId);
        }
    }

    @Nested
    @DisplayName("Deve verificar se cadastra o estoque corretamente")
    class CadastrarEstoqueTeste {

        @ParameterizedTest(name = "Peça {0} ({1}) com estoque inicial {2}")
        @CsvSource({
                "1, Dobradiça 35mm, 15",
                "2, Puxador Alumínio, 40"
        })
        @DisplayName("Deve cadastrar estoque inicial, registrar movimentação e notificar observer")
        void deveCadastrarComSucesso(int pecaId, String nomePeca, int quantidadeInicial) {
            Peca peca = criarPeca(pecaId, nomePeca, 10);
            Estoque novoEstoque = new Estoque();
            novoEstoque.setQuantidade(quantidadeInicial);

            when(pecaRepository.findById(pecaId)).thenReturn(Optional.of(peca));
            when(estoqueRepository.existsByPecaId(pecaId)).thenReturn(false);
            when(estoqueRepository.save(any(Estoque.class))).thenAnswer(inv -> inv.getArgument(0));

            Estoque salvo = estoqueService.cadastrarEstoque(novoEstoque, pecaId);

            assertEquals(quantidadeInicial, salvo.getQuantidade());
            assertEquals(peca, salvo.getPeca());
            verify(movimentacaoRepository).save(any(MovimentacaoEstoque.class));
            verify(estoqueNotificado).notificar(any(EstoqueEvento.class));
        }

        @Test
        @DisplayName("Deve lançar PecaNaoExisteException quando peça não existir")
        void deveLancarQuandoPecaNaoExiste() {
            when(pecaRepository.findById(99)).thenReturn(Optional.empty());

            assertThrows(PecaNaoExisteException.class,
                    () -> estoqueService.cadastrarEstoque(new Estoque(), 99));
        }

        @Test
        @DisplayName("Deve lançar ResponseStatusException CONFLICT quando já existir estoque para a peça")
        void deveLancarConflitoQuandoEstoqueJaExiste() {
            Peca peca = criarPeca(1, "Dobradiça 35mm", 10);

            when(pecaRepository.findById(1)).thenReturn(Optional.of(peca));
            when(estoqueRepository.existsByPecaId(1)).thenReturn(true);

            assertThrows(ResponseStatusException.class,
                    () -> estoqueService.cadastrarEstoque(new Estoque(), 1));
        }
    }

    @Nested
    @DisplayName("Deve verificar se registra a entrada no estoque corretamente")
    class RegistrarEntradaTeste {

        @ParameterizedTest(name = "Saldo {0} + entrada {1} = {2}")
        @CsvSource({
                "20, 10, 30",
                "0, 15, 15",
                "5, 1, 6"
        })
        @DisplayName("Deve registrar entrada com funcionário informado")
        void deveRegistrarEntradaComFuncionario(int saldoInicial, int qtdEntrada, int saldoEsperado) {
            Peca peca = criarPeca(1, "Dobradiça 35mm", 10);
            Estoque estoque = criarEstoque(1, peca, saldoInicial);
            Funcionario funcionario = criarFuncionario(1, "Carlos Vendedor");

            when(estoqueRepository.findByPecaId(1)).thenReturn(Optional.of(estoque));
            when(funcionarioRepository.findById(1)).thenReturn(Optional.of(funcionario));
            when(estoqueRepository.save(any(Estoque.class))).thenAnswer(inv -> inv.getArgument(0));

            Estoque salvo = estoqueService.registrarEntrada(1, qtdEntrada, 1);

            assertEquals(saldoEsperado, salvo.getQuantidade());
            verify(movimentacaoRepository).save(any(MovimentacaoEstoque.class));
            verify(estoqueNotificado).notificar(any(EstoqueEvento.class));
        }

        @ParameterizedTest(name = "Saldo {0} + entrada {1} sem funcionário = {2}")
        @CsvSource({
                "20, 5, 25",
                "10, 10, 20"
        })
        @DisplayName("Deve registrar entrada sem funcionário informado (funcionarioId nulo)")
        void deveRegistrarEntradaSemFuncionario(int saldoInicial, int qtdEntrada, int saldoEsperado) {
            Peca peca = criarPeca(1, "Dobradiça 35mm", 10);
            Estoque estoque = criarEstoque(1, peca, saldoInicial);

            when(estoqueRepository.findByPecaId(1)).thenReturn(Optional.of(estoque));
            when(estoqueRepository.save(any(Estoque.class))).thenAnswer(inv -> inv.getArgument(0));

            Estoque salvo = estoqueService.registrarEntrada(1, qtdEntrada, null);

            assertEquals(saldoEsperado, salvo.getQuantidade());
            verifyNoInteractions(funcionarioRepository);
            verify(estoqueNotificado).notificar(any(EstoqueEvento.class));
        }

        @ParameterizedTest(name = "Quantidade inválida: {0}")
        @CsvSource(value = {"null", "0", "-5"}, nullValues = "null")
        @DisplayName("Deve lançar QuantidadeInvalidaException para quantidade nula, zero ou negativa")
        void deveLancarQuantidadeInvalida(Integer quantidadeInvalida) {
            assertThrows(QuantidadeInvalidaException.class,
                    () -> estoqueService.registrarEntrada(1, quantidadeInvalida, 1));
        }

        @Test
        @DisplayName("Deve lançar EstoqueNaoEncontradoException quando estoque da peça não existir")
        void deveLancarEstoqueNaoEncontrado() {
            when(estoqueRepository.findByPecaId(99)).thenReturn(Optional.empty());

            assertThrows(EstoqueNaoEncontradoException.class, () -> estoqueService.registrarEntrada(99, 5, 1));
        }

        @Test
        @DisplayName("Deve lançar FuncionarioNaoExiste quando funcionarioId informado não existir")
        void deveLancarFuncionarioNaoExiste() {
            Peca peca = criarPeca(1, "Dobradiça 35mm", 10);
            Estoque estoque = criarEstoque(1, peca, 20);

            when(estoqueRepository.findByPecaId(1)).thenReturn(Optional.of(estoque));
            when(funcionarioRepository.findById(99)).thenReturn(Optional.empty());

            assertThrows(FuncionarioNaoExiste.class, () -> estoqueService.registrarEntrada(1, 5, 99));
        }
    }

    @Nested
    @DisplayName("Deve verificar se registra a saída no estoque corretamente")
    class RegistrarSaidaTeste {

        @ParameterizedTest(name = "Saldo {0} - saída {1} = {2}")
        @CsvSource({
                "20, 12, 8",
                "20, 20, 0",
                "50, 15, 35"
        })
        @DisplayName("Deve registrar saída quando houver saldo suficiente")
        void deveRegistrarSaidaComSucesso(int saldoInicial, int qtdSaida, int saldoEsperado) {
            Peca peca = criarPeca(1, "Dobradiça 35mm", 10);
            Estoque estoque = criarEstoque(1, peca, saldoInicial);
            Funcionario funcionario = criarFuncionario(1, "Carlos Vendedor");

            when(estoqueRepository.findByPecaId(1)).thenReturn(Optional.of(estoque));
            when(funcionarioRepository.findById(1)).thenReturn(Optional.of(funcionario));
            when(estoqueRepository.save(any(Estoque.class))).thenAnswer(inv -> inv.getArgument(0));

            Estoque salvo = estoqueService.registrarSaida(1, qtdSaida, 1);

            assertEquals(saldoEsperado, salvo.getQuantidade());
            verify(movimentacaoRepository).save(any(MovimentacaoEstoque.class));
            verify(estoqueNotificado).notificar(any(EstoqueEvento.class));
        }

        @ParameterizedTest(name = "Saldo {0} insuficiente para saída de {1}")
        @CsvSource({
                "20, 25",
                "0, 1",
                "10, 11"
        })
        @DisplayName("Deve lançar EstoqueInsuficienteException quando saldo for menor que a saída")
        void deveLancarEstoqueInsuficiente(int saldoInicial, int qtdSaida) {
            Peca peca = criarPeca(1, "Dobradiça 35mm", 10);
            Estoque estoque = criarEstoque(1, peca, saldoInicial);
            Funcionario funcionario = criarFuncionario(1, "Carlos Vendedor");

            when(estoqueRepository.findByPecaId(1)).thenReturn(Optional.of(estoque));
            when(funcionarioRepository.findById(1)).thenReturn(Optional.of(funcionario));

            assertThrows(EstoqueInsuficienteException.class,
                    () -> estoqueService.registrarSaida(1, qtdSaida, 1));
            verify(estoqueRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Deve verificar se transfere o estoque para o vendedor corretamente")
    class TransferirParaVendedorTeste {

        @ParameterizedTest(name = "Central {0} -> transfere {1} (central fica com {2})")
        @CsvSource({
                "20, 6, 14",
                "15, 15, 0"
        })
        @DisplayName("Deve transferir criando novo registro de EstoqueVendedor quando ainda não existir")
        void deveTransferirCriandoNovoEstoqueVendedor(int saldoCentral, int qtdTransferida, int saldoCentralEsperado) {
            Peca peca = criarPeca(1, "Dobradiça 35mm", 10);
            Estoque estoque = criarEstoque(1, peca, saldoCentral);
            Funcionario funcionario = criarFuncionario(1, "Carlos Vendedor");

            when(estoqueRepository.findByPecaId(1)).thenReturn(Optional.of(estoque));
            when(funcionarioRepository.findById(1)).thenReturn(Optional.of(funcionario));
            when(estoqueVendedorRepository.findByFuncionarioIdAndPecaId(1, 1)).thenReturn(Optional.empty());
            when(estoqueRepository.save(any(Estoque.class))).thenAnswer(inv -> inv.getArgument(0));

            Estoque salvo = estoqueService.transferirParaVendedor(1, 1, qtdTransferida);

            assertEquals(saldoCentralEsperado, salvo.getQuantidade());
            verify(estoqueVendedorRepository).save(argThat(ev -> ev.getQuantidade() == qtdTransferida));
            verify(movimentacaoRepository).save(any(MovimentacaoEstoque.class));
            verify(estoqueNotificado).notificar(any(EstoqueEvento.class));
        }

        @ParameterizedTest(name = "Central {0}, vendedor {1} + transfere {2} -> central {3}, vendedor {4}")
        @CsvSource({
                "20, 4, 6, 14, 10",
                "30, 10, 5, 25, 15"
        })
        @DisplayName("Deve transferir somando ao EstoqueVendedor já existente")
        void deveTransferirSomandoEstoqueVendedorExistente(
                int saldoCentral,
                int saldoVendedorInicial,
                int qtdTransferida,
                int saldoCentralEsperado,
                int saldoVendedorEsperado
        ) {
            Peca peca = criarPeca(1, "Dobradiça 35mm", 10);
            Estoque estoque = criarEstoque(1, peca, saldoCentral);
            Funcionario funcionario = criarFuncionario(1, "Carlos Vendedor");
            EstoqueVendedor existente = new EstoqueVendedor(funcionario, peca, saldoVendedorInicial);

            when(estoqueRepository.findByPecaId(1)).thenReturn(Optional.of(estoque));
            when(funcionarioRepository.findById(1)).thenReturn(Optional.of(funcionario));
            when(estoqueVendedorRepository.findByFuncionarioIdAndPecaId(1, 1)).thenReturn(Optional.of(existente));
            when(estoqueRepository.save(any(Estoque.class))).thenAnswer(inv -> inv.getArgument(0));

            Estoque salvo = estoqueService.transferirParaVendedor(1, 1, qtdTransferida);

            assertEquals(saldoCentralEsperado, salvo.getQuantidade());
            assertEquals(saldoVendedorEsperado, existente.getQuantidade());
            verify(estoqueVendedorRepository).save(existente);
        }

        @Test
        @DisplayName("Deve lançar FuncionarioNaoExiste quando vendedor não existir")
        void deveLancarQuandoVendedorNaoExiste() {
            Peca peca = criarPeca(1, "Dobradiça 35mm", 10);
            Estoque estoque = criarEstoque(1, peca, 20);

            when(estoqueRepository.findByPecaId(1)).thenReturn(Optional.of(estoque));
            when(funcionarioRepository.findById(99)).thenReturn(Optional.empty());

            assertThrows(FuncionarioNaoExiste.class, () -> estoqueService.transferirParaVendedor(1, 99, 5));
        }

        @ParameterizedTest(name = "Central {0} insuficiente para transferir {1}")
        @CsvSource({
                "20, 50",
                "5, 6"
        })
        @DisplayName("Deve lançar EstoqueInsuficienteException quando estoque central não tiver saldo")
        void deveLancarQuandoSaldoCentralInsuficiente(int saldoCentral, int qtdTransferida) {
            Peca peca = criarPeca(1, "Dobradiça 35mm", 10);
            Estoque estoque = criarEstoque(1, peca, saldoCentral);
            Funcionario funcionario = criarFuncionario(1, "Carlos Vendedor");

            when(estoqueRepository.findByPecaId(1)).thenReturn(Optional.of(estoque));
            when(funcionarioRepository.findById(1)).thenReturn(Optional.of(funcionario));

            assertThrows(EstoqueInsuficienteException.class,
                    () -> estoqueService.transferirParaVendedor(1, 1, qtdTransferida));
        }
    }
}