package com.construmoveis.backend.mapper;

import com.construmoveis.backend.dto.movhistorico.MovimentacaoEstoqueRequestDTO;
import com.construmoveis.backend.dto.movhistorico.MovimentacaoEstoqueResponseDTO;
import com.construmoveis.backend.entity.MovimentacaoEstoque;
import com.construmoveis.backend.entity.Peca;
import com.construmoveis.backend.entity.TipoMovimentacao;
import com.construmoveis.backend.exception.TipoMovimentacaoInvalidoException;

public class MovimentacaoEstoqueMapper {

    public static MovimentacaoEstoque toEntity(
            MovimentacaoEstoqueRequestDTO dto,
            Peca peca
    ) {
        if (dto == null) {
            return null;
        }

        MovimentacaoEstoque movimentacao = new MovimentacaoEstoque();
        movimentacao.setPeca(peca);
        movimentacao.setQuantidade(dto.getQuantidade());

        if (dto.getTipo() != null) {
            try {
                movimentacao.setTipo(TipoMovimentacao.valueOf(dto.getTipo().toUpperCase()));
            } catch (IllegalArgumentException e) {
                throw new TipoMovimentacaoInvalidoException();
            }
        }

        return movimentacao;
    }

    public static MovimentacaoEstoqueResponseDTO toResponse(
            MovimentacaoEstoque movimentacao
    ) {
        if (movimentacao == null) {
            return null;
        }

        MovimentacaoEstoqueResponseDTO response = new MovimentacaoEstoqueResponseDTO();

        response.setId(movimentacao.getId());
        response.setTipo(movimentacao.getTipo() != null ? movimentacao.getTipo().name() : null);
        response.setQuantidade(movimentacao.getQuantidade());
        response.setDataMovimentacao(movimentacao.getDataMovimentacao());

        if (movimentacao.getPeca() != null) {
            response.setPecaId(movimentacao.getPeca().getId());
            response.setNomePeca(movimentacao.getPeca().getNome());
        }

        return response;
    }
}