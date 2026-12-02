package com.construmoveis.backend.repository;

import com.construmoveis.backend.entity.Notificacao;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificacaoRepository extends JpaRepository<Notificacao, Integer> {

    List<Notificacao> findByLidaFalseOrderByDataCriacaoDesc();

    List<Notificacao> findAllByOrderByDataCriacaoDesc();
}