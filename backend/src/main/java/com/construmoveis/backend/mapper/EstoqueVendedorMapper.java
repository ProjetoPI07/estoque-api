package com.construmoveis.backend.mapper;

import com.construmoveis.backend.dto.estoquevendedor.EstoqueVendedorResponse;
import com.construmoveis.backend.entity.EstoqueVendedor;

public class EstoqueVendedorMapper {

    public static EstoqueVendedorResponse toResponseDTO(
            EstoqueVendedor estoqueVendedor
    ) {

        return new EstoqueVendedorResponse(
                estoqueVendedor.getId(),
                estoqueVendedor.getFuncionario().getId(),
                estoqueVendedor.getPeca().getId(),
                estoqueVendedor.getPeca().getNome(),
                estoqueVendedor.getQuantidade()
        );
    }

    public static EstoqueVendedorResponse toVendedorResponse(EstoqueVendedor entity) {
        if (entity == null) {
            return null;
        }

        return new EstoqueVendedorResponse(
                entity.getId(),
                entity.getFuncionario() != null ? entity.getFuncionario().getId() : null,
                entity.getPeca() != null ? entity.getPeca().getId() : null,
                entity.getPeca() != null ? entity.getPeca().getNome() : null,
                entity.getQuantidade()
        );
    }
}
