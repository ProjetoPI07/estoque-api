package com.construmoveis.backend.repository;

import com.construmoveis.backend.entity.Parcela;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface ParcelaRepository extends JpaRepository<Parcela, Integer> {
    List<Parcela> findByCobranca_Id(Integer cobrancaId);
    boolean existsByCobranca_Id(Integer cobrancaId);

    /* Quantidade de valores em débito */
    @Query("SELECT SUM(pa.valor) FROM Parcela pa WHERE pa.situacao = 'EM_ABERTO' OR pa.situacao = 'PENDENTE'")
    BigDecimal somarValoresEmDebito();

    /* Valor recebido no mês */
    @Query("SELECT SUM(pa.valor) FROM Parcela pa " +
            "WHERE pa.situacao = 'PAGO' " +
            "AND MONTH(pa.dataPagamento) = :mes AND YEAR(pa.dataPagamento) = :ano")
    BigDecimal somarValorRecebidoNoMes(@Param("mes") int mes, @Param("ano") int ano);
}