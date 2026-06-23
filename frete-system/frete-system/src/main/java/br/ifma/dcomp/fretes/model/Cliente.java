package br.ifma.dcomp.fretes.model;

import jakarta.persistence.*;

/**
 * Entidade Cliente - pessoa física que solicita fretes.
 * Herda de PessoaFisica via estratégia JOINED.
 */
@Entity
@Table(name = "cliente")
@PrimaryKeyJoinColumn(name = "pessoa_fisica_id")
public class Cliente extends PessoaFisica {

    @Column(length = 20)
    private String contato;

    @Column(nullable = false)
    private boolean ativo = true;

    public Cliente() {}

    public Cliente(String nome, String email, String telefone, String cpf, String contato) {
        super(nome, email, telefone, cpf);
        this.contato = contato;
        this.ativo = true;
    }

    // Getters e Setters
    public String getContato() { return contato; }
    public void setContato(String contato) { this.contato = contato; }

    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }

    @Override
    public String toString() {
        return "Cliente{id=" + getId() + ", nome='" + getNome() + "', cpf='" + getCpf() + "', ativo=" + ativo + "}";
    }
}
