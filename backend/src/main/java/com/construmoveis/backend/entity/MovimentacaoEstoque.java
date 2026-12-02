package com.construmoveis.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "movimentacao_estoque")
public class MovimentacaoEstoque {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_movimentacao")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "fk_id_funcionario")
    private Funcionario funcionario;

    @ManyToOne
    @JoinColumn(name = "fk_id_peca")
    private Peca peca;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_movimentacao")
    private TipoMovimentacao tipo;

    private Integer quantidade;

    @Column(name = "data_movimentacao")
    private LocalDateTime dataMovimentacao;

    public MovimentacaoEstoque() {
    }

    public MovimentacaoEstoque(Funcionario funcionario, Peca peca, TipoMovimentacao tipo, Integer quantidade) {
        this.funcionario = funcionario;
        this.peca = peca;
        this.tipo = tipo;
        this.quantidade = quantidade;
        this.dataMovimentacao = LocalDateTime.now();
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

    public TipoMovimentacao getTipo() {
        return tipo;
    }

    public void setTipo(TipoMovimentacao tipo) {
        this.tipo = tipo;
    }

    public Integer getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(Integer quantidade) {
        this.quantidade = quantidade;
    }

    public LocalDateTime getDataMovimentacao() {
        return dataMovimentacao;
    }

    public void setDataMovimentacao(LocalDateTime dataMovimentacao) {
        this.dataMovimentacao = dataMovimentacao;
    }
}