package com.construmoveis.backend.observer;

import com.construmoveis.backend.entity.Notificacao;
import com.construmoveis.backend.entity.Peca;
import com.construmoveis.backend.repository.NotificacaoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class AlertaEstoqueObserver implements EstoqueObserver {

    private static final Logger log = LoggerFactory.getLogger(AlertaEstoqueObserver.class);
    private final NotificacaoRepository notificacaoRepository;

    public AlertaEstoqueObserver(NotificacaoRepository notificacaoRepository) {
        this.notificacaoRepository = notificacaoRepository;
    }

    @Override
    public void atualizar(EstoqueEvento evento) {
        Peca peca = evento.estoque().getPeca();
        Integer limite = peca.getLimiteEstoque();

        if (limite == null) {
            return;
        }

        boolean cruzouLimiteMinimo = evento.quantidadeAnterior() > limite && evento.quantidadeAtual() <= limite;

        if (cruzouLimiteMinimo) {
            String titulo = "Alerta de Reposição: " + peca.getNome();
            String mensagem = String.format(
                    "A peça '%s' atingiu %d unidades em estoque (limite mínimo configurado: %d)",
                    peca.getNome(),
                    evento.quantidadeAtual(),
                    limite
            );

            log.warn("[ALERTA ESTOQUE] {}", mensagem);

            Notificacao notificacao = new Notificacao(titulo, mensagem, peca);
            notificacaoRepository.save(notificacao);
        }
    }
}