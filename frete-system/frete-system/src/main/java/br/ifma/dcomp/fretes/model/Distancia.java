package br.ifma.dcomp.fretes.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * Entidade Distancia - representa a distância em km entre duas cidades.
 * Cada par (origem, destino) deve ter exatamente uma distância cadastrada.
 */
@Entity
@Table(name = "distancia",
       uniqueConstraints = @UniqueConstraint(columnNames = {"cidade_origem_id", "cidade_destino_id"}))
public class Distancia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private int quilometros;

    @Column(name = "adicional_km_rodado", precision = 10, scale = 2)
    private BigDecimal adicionalKmRodado = BigDecimal.ZERO;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cidade_origem_id", nullable = false)
    private Cidade origem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cidade_destino_id", nullable = false)
    private Cidade destino;

    public Distancia() {}

    public Distancia(Cidade origem, Cidade destino, int quilometros, BigDecimal adicionalKmRodado) {
        this.origem = origem;
        this.destino = destino;
        this.quilometros = quilometros;
        this.adicionalKmRodado = adicionalKmRodado != null ? adicionalKmRodado : BigDecimal.ZERO;
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public int getQuilometros() { return quilometros; }
    public void setQuilometros(int quilometros) { this.quilometros = quilometros; }

    public BigDecimal getAdicionalKmRodado() { return adicionalKmRodado; }
    public void setAdicionalKmRodado(BigDecimal adicionalKmRodado) { this.adicionalKmRodado = adicionalKmRodado; }

    public Cidade getOrigem() { return origem; }
    public void setOrigem(Cidade origem) { this.origem = origem; }

    public Cidade getDestino() { return destino; }
    public void setDestino(Cidade destino) { this.destino = destino; }

    @Override
    public String toString() {
        return "Distancia{id=" + id + ", origem=" + origem + ", destino=" + destino + ", km=" + quilometros + "}";
    }
}
