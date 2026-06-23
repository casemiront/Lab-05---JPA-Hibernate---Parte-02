package br.ifma.dcomp.fretes.model;

import jakarta.persistence.*;

/**
 * Entidade ItemFrete - representa cada objeto a ser transportado num frete.
 * Possui descrição e peso.
 */
@Entity
@Table(name = "item_frete")
public class ItemFrete {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 250)
    private String descricao;

    @Column(nullable = false)
    private float peso; // em kg

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "frete_id", nullable = false)
    private Frete frete;

    public ItemFrete() {}

    public ItemFrete(String descricao, float peso) {
        this.descricao = descricao;
        this.peso = peso;
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public float getPeso() { return peso; }
    public void setPeso(float peso) { this.peso = peso; }

    public Frete getFrete() { return frete; }
    public void setFrete(Frete frete) { this.frete = frete; }

    @Override
    public String toString() {
        return "ItemFrete{id=" + id + ", descricao='" + descricao + "', peso=" + peso + "}";
    }
}
