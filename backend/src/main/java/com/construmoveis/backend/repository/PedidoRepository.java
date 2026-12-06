package com.construmoveis.backend.repository;

import com.construmoveis.backend.entity.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.awt.print.Pageable;
import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

    /* Maior venda do mês */
    @Query("SELECT p FROM Pedido p " +
            "WHERE MONTH(p.dataPedido) = :mes AND YEAR(p.dataPedido) = :ano " +
            "ORDER BY p.valorTotal DESC")
    List<Object[] /* ou Pedido */ > findMaiorVendaDoMes(@Param("mes") int mes, @Param("ano") int ano, Pageable pageable);

    /* Crescimento de vendas no mês */
    @Query("SELECT FUNCTION('DATE', p.dataPedido), SUM(p.valorTotal) " +
            "FROM Pedido p " +
            "WHERE MONTH(p.dataPedido) = :mes AND YEAR(p.dataPedido) = :ano " +
            "GROUP BY FUNCTION('DATE', p.dataPedido) " +
            "ORDER BY FUNCTION('DATE', p.dataPedido) ASC")
    List<Object[]> findCrescimentoVendasMensal(@Param("mes") int mes, @Param("ano") int ano);
}
