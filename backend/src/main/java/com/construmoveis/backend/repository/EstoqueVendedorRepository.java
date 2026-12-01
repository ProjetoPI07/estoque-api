
package com.construmoveis.backend.repository;

import com.construmoveis.backend.entity.EstoqueVendedor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EstoqueVendedorRepository
        extends JpaRepository<EstoqueVendedor, Integer> {

    Optional<EstoqueVendedor> findByFuncionario_IdAndPeca_Id(
            Integer funcionarioId,
            Integer pecaId
    );

    List<EstoqueVendedor> findByFuncionario_Id(Integer funcionarioId);
}
