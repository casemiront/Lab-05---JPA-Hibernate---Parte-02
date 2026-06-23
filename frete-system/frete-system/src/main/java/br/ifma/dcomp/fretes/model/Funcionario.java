package br.ifma.dcomp.fretes.model;

import jakarta.persistence.*;
import java.util.Date;

/**
 * Entidade Funcionario - herda de PessoaFisica via JOINED.
 * Pode ser responsável por uma Filial ou por um Frete.
 */
@Entity
@Table(name = "funcionario")
@PrimaryKeyJoinColumn(name = "pessoa_fisica_id")
public class Funcionario extends PessoaFisica {

    @Column(nullable = false, unique = true)
    private int matricula;

    @Temporal(TemporalType.DATE)
    @Column(name = "data_admissao")
    private Date dataAdmissao;

    @Column(length = 100)
    private String cargo;

    public Funcionario() {}

    public Funcionario(String nome, String email, String telefone, String cpf,
                       int matricula, Date dataAdmissao, String cargo) {
        super(nome, email, telefone, cpf);
        this.matricula = matricula;
        this.dataAdmissao = dataAdmissao;
        this.cargo = cargo;
    }

    // Getters e Setters
    public int getMatricula() { return matricula; }
    public void setMatricula(int matricula) { this.matricula = matricula; }

    public Date getDataAdmissao() { return dataAdmissao; }
    public void setDataAdmissao(Date dataAdmissao) { this.dataAdmissao = dataAdmissao; }

    public String getCargo() { return cargo; }
    public void setCargo(String cargo) { this.cargo = cargo; }

    @Override
    public String toString() {
        return "Funcionario{id=" + getId() + ", nome='" + getNome() + "', matricula=" + matricula + ", cargo='" + cargo + "'}";
    }
}
