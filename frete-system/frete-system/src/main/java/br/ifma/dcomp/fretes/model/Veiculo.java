package br.ifma.dcomp.fretes.model;

import jakarta.persistence.*;

/**
 * Entidade Veiculo - pertence obrigatoriamente a uma Filial.
 * Possui número de placa, peso máximo em Kg e um TipoVeiculo.
 */
@Entity
@Table(name = "veiculo")
public class Veiculo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_placa", nullable = false, unique = true, length = 10)
    private String numeroPlaca;

    @Column(name = "peso_maximo", nullable = false)
    private Integer pesoMaximo; // peso em Kg

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "filial_id", nullable = false)
    private Filial filial;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tipo_veiculo_id", nullable = false)
    private TipoVeiculo tipoVeiculo;

    public Veiculo() {}

    public Veiculo(String numeroPlaca, Integer pesoMaximo, Filial filial, TipoVeiculo tipoVeiculo) {
        this.numeroPlaca = numeroPlaca;
        this.pesoMaximo = pesoMaximo;
        this.filial = filial;
        this.tipoVeiculo = tipoVeiculo;
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNumeroPlaca() { return numeroPlaca; }
    public void setNumeroPlaca(String numeroPlaca) { this.numeroPlaca = numeroPlaca; }

    public Integer getPesoMaximo() { return pesoMaximo; }
    public void setPesoMaximo(Integer pesoMaximo) { this.pesoMaximo = pesoMaximo; }

    public Filial getFilial() { return filial; }
    public void setFilial(Filial filial) { this.filial = filial; }

    public TipoVeiculo getTipoVeiculo() { return tipoVeiculo; }
    public void setTipoVeiculo(TipoVeiculo tipoVeiculo) { this.tipoVeiculo = tipoVeiculo; }

    @Override
    public String toString() {
        return "Veiculo{id=" + id + ", placa='" + numeroPlaca + "', pesoMaximo=" + pesoMaximo + "}";
    }
}
