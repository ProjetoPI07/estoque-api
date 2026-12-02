package com.construmoveis.backend.observer;

import com.construmoveis.backend.entity.Estoque;
import com.construmoveis.backend.entity.Funcionario;

public record EstoqueEvento(
        Estoque estoque,
        Integer quantidadeAnterior,
        Integer quantidadeAtual,
        Funcionario funcionario,
        String tipoMovimentacao
) {
    public Integer getDiferencaMovimentada() {
        return Math.abs(quantidadeAtual - quantidadeAnterior);
    }
}