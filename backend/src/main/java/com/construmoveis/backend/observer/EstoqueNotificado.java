package com.construmoveis.backend.observer;

import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class EstoqueNotificado {

    private final List<EstoqueObserver> observers;

    public EstoqueNotificado(List<EstoqueObserver> observers) {
        this.observers = observers;
    }

    public void notificar(EstoqueEvento evento) {
        for (EstoqueObserver observer : observers) {
            observer.atualizar(evento);
        }
    }
}