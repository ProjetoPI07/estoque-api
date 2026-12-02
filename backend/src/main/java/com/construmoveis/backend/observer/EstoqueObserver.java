package com.construmoveis.backend.observer;

public interface EstoqueObserver {
    void atualizar(EstoqueEvento evento);
}