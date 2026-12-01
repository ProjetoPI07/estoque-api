package com.construmoveis.backend.dto.estoquevendedor;

public class EstoqueVendedorResponse {

    private Integer id;
    private Integer funcionarioId;
    private Integer pecaId;
    private String nomePeca;
    private Integer quantidade;

    public EstoqueVendedorResponse() {
    }

    public EstoqueVendedorResponse(
            Integer id,
            Integer funcionarioId,
            Integer pecaId,
            String nomePeca,
            Integer quantidade
    ) {
        this.id = id;
        this.funcionarioId = funcionarioId;
        this.pecaId = pecaId;
        this.nomePeca = nomePeca;
        this.quantidade = quantidade;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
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

    public String getNomePeca() {
        return nomePeca;
    }

    public void setNomePeca(String nomePeca) {
        this.nomePeca = nomePeca;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }
}
