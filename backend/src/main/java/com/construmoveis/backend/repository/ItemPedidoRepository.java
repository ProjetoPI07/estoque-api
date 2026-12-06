package com.construmoveis.backend.repository;

import com.construmoveis.backend.entity.ItemPedido;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ItemPedidoRepository extends JpaRepository<ItemPedido, Integer> {

    /* Item/lote mais vendido */
    @Query("SELECT i.peca.id, i.peca.nome, SUM(i.quantidade) as totalVendido " +
            "FROM ItemPedido i " +
            "GROUP BY i.peca.id, i.peca.nome " +
            "ORDER BY totalVendido DESC")
    List<Object[]> findPecaMaisVendida(Pageable pageable);

    /* Comparação de peças mais vendidas */
    @Query("SELECT i.peca.nome, SUM(i.quantidade) " +
            "FROM ItemPedido i " +
            "GROUP BY i.peca.id, i.peca.nome " +
            "ORDER BY SUM(i.quantidade) DESC")
    List<Object[]> findRankingPecasMaisVendidas(Pageable pageable);
}