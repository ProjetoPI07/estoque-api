package com.construmoveis.backend.dto.estoquevendedor;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class EstoqueVendedorRequest {

    @NotNull
    @Positive
    private Integer funcionarioId;

    @NotNull
    @Positive
    private Integer pecaId;

    @NotNull
    @Positive
    private Integer quantidade;

    public EstoqueVendedorRequest() {
    }

    public Integer getFuncionarioId() {
        return funcionarioId;
    }

    public void setFuncionarioId(Integer funcionarioId) {
        this.funcionarioId = funcionarioId;
    }

    public Integer getPecaId() {
        return pecaId;
    }

    public void setPecaId(Integer pecaId) {
        this.pecaId = pecaId;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }
}
