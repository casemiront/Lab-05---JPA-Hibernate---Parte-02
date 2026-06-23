package br.ifma.dcomp.fretes.model;

import jakarta.persistence.*;

/**
 * Entidade CategoriaFrete - define tipo/velocidade do frete e seu percentual adicional.
 * Ex: Normal (0%), Rápido (10%), Super-Rápido (30%).
 */
@Entity
@Table(name = "categoria_frete")
public class CategoriaFrete {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(length = 250)
    private String descricao;

    @Column(name = "percentual_adicional", nullable = false)
    private float percentualAdicional; // ex: 0.10 para 10%

    public CategoriaFrete() {}

    public CategoriaFrete(String nome, String descricao, float percentualAdicional) {
        this.nome = nome;
        this.descricao = descricao;
        this.percentualAdicional = percentualAdicional;
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public float getPercentualAdicional() { return percentualAdicional; }
    public void setPercentualAdicional(float percentualAdicional) { this.percentualAdicional = percentualAdicional; }

    @Override
    public String toString() {
        return "CategoriaFrete{id=" + id + ", nome='" + nome + "', percentual=" + percentualAdicional + "}";
    }
}
