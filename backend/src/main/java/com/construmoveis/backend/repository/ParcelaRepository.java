package com.construmoveis.backend.repository;

import com.construmoveis.backend.entity.Parcela;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ParcelaRepository extends JpaRepository<Parcela, Integer> {
    List<Parcela> findByCobranca_Id(Integer cobrancaId);
    boolean existsByCobranca_Id(Integer cobrancaId);

    /* Quantidade de valores em débito */
    @Query("SELECT COALESCE(SUM(pa.valor), 0.0) FROM Parcela pa " +
            "WHERE pa.situacao = 'EM_ABERTO' OR pa.situacao = 'PENDENTE'")
    Double somarValoresEmDebito();

    /* Valor recebido no mês */
    @Query("SELECT COALESCE(SUM(pa.valor), 0.0) FROM Parcela pa " +
            "WHERE pa.situacao = 'PAGO' " +
            "AND MONTH(pa.dataPagamento) = :mes AND YEAR(pa.dataPagamento) = :ano")
    Double somarValorRecebidoNoMes(@Param("mes") int mes, @Param("ano") int ano);
}