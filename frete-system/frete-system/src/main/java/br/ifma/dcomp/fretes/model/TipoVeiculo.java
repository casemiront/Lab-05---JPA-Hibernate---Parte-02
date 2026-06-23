package br.ifma.dcomp.fretes.model;

import jakarta.persistence.*;

/**
 * Entidade TipoVeiculo - categoriza os veículos da transportadora.
 */
@Entity
@Table(name = "tipo_veiculo")
public class TipoVeiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String descricao;

    @Column(name = "peso_maximo", nullable = false)
    private float pesoMaximo;

    public TipoVeiculo() {}

    public TipoVeiculo(String descricao, float pesoMaximo) {
        this.descricao = descricao;
        this.pesoMaximo = pesoMaximo;
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public float getPesoMaximo() { return pesoMaximo; }
    public void setPesoMaximo(float pesoMaximo) { this.pesoMaximo = pesoMaximo; }

    @Override
    public String toString() {
        return "TipoVeiculo{id=" + id + ", descricao='" + descricao + "', pesoMaximo=" + pesoMaximo + "}";
    }
}
