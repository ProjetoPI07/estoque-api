package com.construmoveis.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(
        name = "estoque_vendedor",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"fk_id_funcionario", "fk_id_peca"}
                )
        }
)
public class EstoqueVendedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_estoque_vendedor")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "fk_id_funcionario")
    private Funcionario funcionario;

    @ManyToOne
    @JoinColumn(name = "fk_id_peca")
    private Peca peca;

    private Integer quantidade;

    public EstoqueVendedor() {
    }

    public EstoqueVendedor(Funcionario funcionario, Peca peca, Integer quantidade) {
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