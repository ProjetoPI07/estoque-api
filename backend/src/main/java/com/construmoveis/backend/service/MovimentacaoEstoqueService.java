package com.construmoveis.backend.service;

import com.construmoveis.backend.dto.movhistorico.MovimentacaoEstoqueRequestDTO;
import com.construmoveis.backend.dto.movhistorico.MovimentacaoEstoqueResponseDTO;
import com.construmoveis.backend.entity.Estoque;
import com.construmoveis.backend.entity.MovimentacaoEstoque;
import com.construmoveis.backend.entity.Peca;
import com.construmoveis.backend.entity.TipoMovimentacao;
import com.construmoveis.backend.exception.EstoqueInsuficienteException;
import com.construmoveis.backend.exception.EstoqueNaoEncontradoException;
import com.construmoveis.backend.exception.PecaNaoExisteException;
import com.construmoveis.backend.exception.TipoMovimentacaoInvalidoException;
import com.construmoveis.backend.mapper.MovimentacaoEstoqueMapper;
import com.construmoveis.backend.observer.EstoqueEvento;
import com.construmoveis.backend.observer.EstoqueNotificado;
import com.construmoveis.backend.repository.EstoqueRepository;
import com.construmoveis.backend.repository.MovimentacaoEstoqueRepository;
import com.construmoveis.backend.repository.PecaRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Locale;

@Service
public class MovimentacaoEstoqueService {

    private final PecaRepository pecaRepository;
    private final EstoqueRepository estoqueRepository;
    private final MovimentacaoEstoqueRepository movimentacaoEstoqueRepository;
    private final EstoqueNotificado estoqueNotificado;

    public MovimentacaoEstoqueService(
            PecaRepository pecaRepository,
            EstoqueRepository estoqueRepository,
            MovimentacaoEstoqueRepository movimentacaoEstoqueRepository,
            EstoqueNotificado estoqueNotificado
    ) {
        this.pecaRepository = pecaRepository;
        this.estoqueRepository = estoqueRepository;
        this.movimentacaoEstoqueRepository = movimentacaoEstoqueRepository;
        this.estoqueNotificado = estoqueNotificado;
    }

    @Transactional
    public MovimentacaoEstoqueResponseDTO registrar(MovimentacaoEstoqueRequestDTO dto) {
        Peca peca = pecaRepository.findById(dto.getPecaId())
                .orElseThrow(PecaNaoExisteException::new);

        String tipoStr = dto.getTipo().toUpperCase(Locale.ROOT);
        if (!tipoStr.equals("ENTRADA") && !tipoStr.equals("SAIDA")) {
            throw new TipoMovimentacaoInvalidoException();
        }

        Estoque estoque = estoqueRepository.findByPecaId(peca.getId())
                .orElseThrow(EstoqueNaoEncontradoException::new);

        int quantidadeAnterior = estoque.getQuantidade();
        int quantidadeAtual;

        if (tipoStr.equals("ENTRADA")) {
            quantidadeAtual = quantidadeAnterior + dto.getQuantidade();
        } else {
            if (quantidadeAnterior < dto.getQuantidade()) {
                throw new EstoqueInsuficienteException();
            }
            quantidadeAtual = quantidadeAnterior - dto.getQuantidade();
        }

        estoque.setQuantidade(quantidadeAtual);
        Estoque estoqueSalvo = estoqueRepository.save(estoque);

        MovimentacaoEstoque movimentacao = MovimentacaoEstoqueMapper.toEntity(dto, peca);
        movimentacao.setTipo(TipoMovimentacao.valueOf(tipoStr));
        movimentacao.setDataMovimentacao(LocalDateTime.now());

        MovimentacaoEstoque movimentacaoSalva = movimentacaoEstoqueRepository.save(movimentacao);

        estoqueNotificado.notificar(
                new EstoqueEvento(estoqueSalvo, quantidadeAnterior, quantidadeAtual, null, tipoStr)
        );

        return MovimentacaoEstoqueMapper.toResponse(movimentacaoSalva);
    }
}