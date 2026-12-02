package com.construmoveis.backend.repository;

import com.construmoveis.backend.entity.Estoque;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EstoqueRepository extends JpaRepository<Estoque, Integer> {
    Optional<Estoque> findByPecaId(Integer pecaId);
    boolean existsByPecaId(Integer pecaId);

}
