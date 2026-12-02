package com.construmoveis.backend.service;

import com.construmoveis.backend.entity.Estoque;
import com.construmoveis.backend.entity.Peca;
import com.construmoveis.backend.exception.PecaNaoExisteException;
import com.construmoveis.backend.observer.EstoqueEvento;
import com.construmoveis.backend.observer.EstoqueNotificado;
import com.construmoveis.backend.repository.EstoqueRepository;
import com.construmoveis.backend.repository.PecaRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class EstoqueService {

    private final PecaRepository pecaRepository;
    private final EstoqueRepository estoqueRepository;
    private final EstoqueNotificado estoqueNotificado;

    public EstoqueService(
            PecaRepository pecaRepository,
            EstoqueRepository estoqueRepository,
            EstoqueNotificado estoqueNotificado
    ) {
        this.pecaRepository = pecaRepository;
        this.estoqueRepository = estoqueRepository;
        this.estoqueNotificado = estoqueNotificado;
    }

    public Estoque cadastrarEstoque(Estoque estoqueCriado, Integer pecaId) {
        Optional<Peca> pecaOptional = pecaRepository.findById(pecaId);

        if (pecaOptional.isEmpty()) {
            throw new PecaNaoExisteException();
        }

        Peca peca = pecaOptional.get();
        estoqueCriado.setPeca(peca);
        Estoque salvo = estoqueRepository.save(estoqueCriado);

        estoqueNotificado.notificar(new EstoqueEvento(salvo, 0, salvo.getQuantidade(), null, "CADASTRO_INICIAL"));

        return salvo;
    }
}