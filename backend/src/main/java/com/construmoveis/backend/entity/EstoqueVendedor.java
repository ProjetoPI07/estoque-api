package com.construmoveis.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(
        name = "estoque_vendedor",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"fk_idFuncionario", "fk_idPeca"}
                )
        }
)
public class EstoqueVendedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_estoque_vendedor")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "fk_idFuncionario")
    private Funcionario funcionario;

    @ManyToOne
    @JoinColumn(name = "fk_idPeca")
    private Peca peca;

    private Integer quantidade;

    public EstoqueVendedor() {
    }

    public EstoqueVendedor(Integer id, Funcionario funcionario, Peca peca, Integer quantidade) {
        this.id = id;
        this.funcionario = funcionario;
        this.peca = peca;
        this.quantidade = quantidade;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Funcionario getFuncionario() {
        return funcionario;
    }

    public void setFuncionario(Funcionario funcionario) {
        this.funcionario = funcionario;
    }

    public Peca getPeca() {
        return peca;
    }

    public void setPeca(Peca peca) {
        this.peca = peca;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }
}