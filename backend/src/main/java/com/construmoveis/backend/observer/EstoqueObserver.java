package com.construmoveis.backend.observer;

import com.construmoveis.backend.entity.Estoque;

public interface EstoqueObserver {
    void atualizar(
            Estoque estoque,
            Integer quantidadeAnterior,
            Integer quantidadeAtual
    );
}
