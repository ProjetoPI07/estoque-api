package com.construmoveis.backend.mapper;

import com.construmoveis.backend.dto.estoquevendedor.EstoqueVendedorResponse;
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
}
