package com.construmoveis.backend.service;

import com.construmoveis.backend.entity.*;
import com.construmoveis.backend.exception.*;
import com.construmoveis.backend.observer.EstoqueEvento;
import com.construmoveis.backend.observer.EstoqueNotificado;
import com.construmoveis.backend.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class EstoqueService {

    private final PecaRepository pecaRepository;
    private final EstoqueRepository estoqueRepository;
    private final EstoqueVendedorRepository estoqueVendedorRepository;
    private final MovimentacaoEstoqueRepository movimentacaoRepository;
    private final FuncionarioRepository funcionarioRepository;
    private final EstoqueNotificado estoqueNotificado;

    public EstoqueService(
            PecaRepository pecaRepository,
            EstoqueRepository estoqueRepository,
            EstoqueVendedorRepository estoqueVendedorRepository,
            MovimentacaoEstoqueRepository movimentacaoRepository,
            FuncionarioRepository funcionarioRepository,
            EstoqueNotificado estoqueNotificado
    ) {
        this.pecaRepository = pecaRepository;
        this.estoqueRepository = estoqueRepository;
        this.estoqueVendedorRepository = estoqueVendedorRepository;
        this.movimentacaoRepository = movimentacaoRepository;
        this.funcionarioRepository = funcionarioRepository;
        this.estoqueNotificado = estoqueNotificado;
    }

    public List<Estoque> listarTodos() {
        return estoqueRepository.findAll();
    }

    public List<EstoqueVendedor> listarEstoquePorVendedor(Integer funcionarioId) {
        return estoqueVendedorRepository.findByFuncionarioId(funcionarioId);
    }

    @Transactional
    public Estoque cadastrarEstoque(Estoque estoqueCriado, Integer pecaId) {
        Peca peca = buscarPecaOuFalhar(pecaId);

        if (estoqueRepository.existsByPecaId(pecaId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Já existe um registro de estoque para esta peça.");
        }

        estoqueCriado.setPeca(peca);
        Estoque salvo = estoqueRepository.save(estoqueCriado);

        movimentacaoRepository.save(
                new MovimentacaoEstoque(null, peca, TipoMovimentacao.CADASTRO_INICIAL, salvo.getQuantidade())
        );

        estoqueNotificado.notificar(
                new EstoqueEvento(salvo, 0, salvo.getQuantidade(), null, TipoMovimentacao.CADASTRO_INICIAL.name())
        );

        return salvo;
    }

    @Transactional
    public Estoque registrarEntrada(Integer pecaId, Integer quantidade, Integer funcionarioId) {
        validarQuantidadePositiva(quantidade);
        Estoque estoque = buscarEstoquePorPecaOuFalhar(pecaId);
        Funcionario funcionario = buscarFuncionarioOpcional(funcionarioId);

        int quantidadeAnterior = estoque.getQuantidade();
        int quantidadeAtual = quantidadeAnterior + quantidade;

        estoque.setQuantidade(quantidadeAtual);
        Estoque salvo = estoqueRepository.save(estoque);

        movimentacaoRepository.save(
                new MovimentacaoEstoque(funcionario, estoque.getPeca(), TipoMovimentacao.ENTRADA, quantidade)
        );

        estoqueNotificado.notificar(
                new EstoqueEvento(salvo, quantidadeAnterior, quantidadeAtual, funcionario, TipoMovimentacao.ENTRADA.name())
        );

        return salvo;
    }

    @Transactional
    public Estoque registrarSaida(Integer pecaId, Integer quantidade, Integer funcionarioId) {
        validarQuantidadePositiva(quantidade);
        Estoque estoque = buscarEstoquePorPecaOuFalhar(pecaId);
        Funcionario funcionario = buscarFuncionarioOpcional(funcionarioId);

        if (estoque.getQuantidade() < quantidade) {
            throw new EstoqueInsuficienteException();
        }

        int quantidadeAnterior = estoque.getQuantidade();
        int quantidadeAtual = quantidadeAnterior - quantidade;

        estoque.setQuantidade(quantidadeAtual);
        Estoque salvo = estoqueRepository.save(estoque);

        movimentacaoRepository.save(
                new MovimentacaoEstoque(funcionario, estoque.getPeca(), TipoMovimentacao.SAIDA, quantidade)
        );

        estoqueNotificado.notificar(
                new EstoqueEvento(salvo, quantidadeAnterior, quantidadeAtual, funcionario, TipoMovimentacao.SAIDA.name())
        );

        return salvo;
    }

    @Transactional
    public Estoque transferirParaVendedor(Integer pecaId, Integer funcionarioId, Integer quantidade) {
        validarQuantidadePositiva(quantidade);
        Estoque estoqueCentral = buscarEstoquePorPecaOuFalhar(pecaId);

        Funcionario vendedor = funcionarioRepository.findById(funcionarioId)
                .orElseThrow(FuncionarioNaoExiste::new);

        if (estoqueCentral.getQuantidade() < quantidade) {
            throw new EstoqueInsuficienteException();
        }

        int quantidadeAnterior = estoqueCentral.getQuantidade();
        int quantidadeAtual = quantidadeAnterior - quantidade;

        estoqueCentral.setQuantidade(quantidadeAtual);
        Estoque salvo = estoqueRepository.save(estoqueCentral);

        EstoqueVendedor estoqueVendedor = estoqueVendedorRepository
                .findByFuncionarioIdAndPecaId(funcionarioId, pecaId)
                .orElseGet(() -> new EstoqueVendedor(vendedor, estoqueCentral.getPeca(), 0));

        estoqueVendedor.setQuantidade(estoqueVendedor.getQuantidade() + quantidade);
        estoqueVendedorRepository.save(estoqueVendedor);

        movimentacaoRepository.save(
                new MovimentacaoEstoque(vendedor, estoqueCentral.getPeca(), TipoMovimentacao.TRANSFERENCIA_VENDEDOR, quantidade)
        );

        estoqueNotificado.notificar(
                new EstoqueEvento(salvo, quantidadeAnterior, quantidadeAtual, vendedor, TipoMovimentacao.TRANSFERENCIA_VENDEDOR.name())
        );

        return salvo;
    }

    private Peca buscarPecaOuFalhar(Integer pecaId) {
        return pecaRepository.findById(pecaId)
                .orElseThrow(PecaNaoExisteException::new);
    }

    private Estoque buscarEstoquePorPecaOuFalhar(Integer pecaId) {
        return estoqueRepository.findByPecaId(pecaId)
                .orElseThrow(EstoqueNaoEncontradoException::new);
    }

    private Funcionario buscarFuncionarioOpcional(Integer funcionarioId) {
        if (funcionarioId == null) {
            return null;
        }
        return funcionarioRepository.findById(funcionarioId)
                .orElseThrow(FuncionarioNaoExiste::new);
    }

    private void validarQuantidadePositiva(Integer quantidade) {
        if (quantidade == null || quantidade <= 0) {
            throw new QuantidadeInvalidaException();
        }
    }
}