package br.ifma.dcomp.fretes.model;

import jakarta.persistence.*;

/**
 * Entidade Cidade - representa cidades atendidas pela transportadora.
 */
@Entity
@Table(name = "cidade")
public class Cidade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(nullable = false, length = 2)
    private String uf;

    @Column(nullable = false, length = 100)
    private String estado;

    public Cidade() {}

    public Cidade(String nome, String uf, String estado) {
        this.nome = nome;
        this.uf = uf;
        this.estado = estado;
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getUf() { return uf; }
    public void setUf(String uf) { this.uf = uf; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    @Override
    public String toString() {
        return "Cidade{id=" + id + ", nome='" + nome + "', uf='" + uf + "'}";
    }
}
