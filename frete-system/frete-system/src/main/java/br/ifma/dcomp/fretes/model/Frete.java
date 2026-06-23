package br.ifma.dcomp.fretes.model;

import br.ifma.dcomp.fretes.model.enums.StatusFrete;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidade principal Frete.
 * Representa um frete de cliente com todas as informações necessárias.
 * O valor é calculado com base na distância, valorKmRodado, categoria e peso.
 *
 * Fórmula: ValorFrete = (D × VKM) × (1 + P_peso) × (1 + P_categoria)
 */
@Entity
@Table(name = "frete")
public class Frete {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private int codigo;

    @Column(name = "numero_nota_fiscal")
    private int numeroNotaFiscal;

    @Column(name = "valor_km_rodado", precision = 10, scale = 2)
    private BigDecimal valorKmRodado = new BigDecimal("2.00"); // R$ 2,00 por km por padrão

    @Column(name = "valor_frete", precision = 10, scale = 2)
    private BigDecimal valorFrete;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_frete", nullable = false, length = 20)
    private StatusFrete statusFrete = StatusFrete.PENDENTE;

    // Relacionamentos obrigatórios
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "veiculo_id")
    private Veiculo veiculo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cidade_origem_id", nullable = false)
    private Cidade cidadeOrigem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cidade_destino_id", nullable = false)
    private Cidade cidadeDestino;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "funcionario_id")
    private Funcionario funcionario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_frete_id", nullable = false)
    private CategoriaFrete categoriaFrete;

    @OneToMany(mappedBy = "frete", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ItemFrete> itens = new ArrayList<>();

    public Frete() {}

    /**
     * Adiciona um item ao frete e estabelece o relacionamento bidirecional.
     */
    public void adicionarItem(ItemFrete item) {
        item.setFrete(this);
        this.itens.add(item);
    }

    /**
     * Remove um item do frete.
     */
    public void removerItem(ItemFrete item) {
        this.itens.remove(item);
        item.setFrete(null);
    }

    /**
     * Calcula o peso total dos itens do frete.
     */
    public float calcularPesoTotal() {
        return (float) itens.stream().mapToDouble(ItemFrete::getPeso).sum();
    }

    /**
     * Calcula o valor do frete usando a fórmula:
     * ValorFrete = (D × VKM + AD) × (1 + P_peso) × (1 + P_categoria)
     * Este método é utilitário - a lógica principal está no FreteService.
     */
    public BigDecimal calcularFrete() {
        return this.valorFrete;
    }

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public int getCodigo() { return codigo; }
    public void setCodigo(int codigo) { this.codigo = codigo; }

    public int getNumeroNotaFiscal() { return numeroNotaFiscal; }
    public void setNumeroNotaFiscal(int numeroNotaFiscal) { this.numeroNotaFiscal = numeroNotaFiscal; }

    public BigDecimal getValorKmRodado() { return valorKmRodado; }
    public void setValorKmRodado(BigDecimal valorKmRodado) { this.valorKmRodado = valorKmRodado; }

    public BigDecimal getValorFrete() { return valorFrete; }
    public void setValorFrete(BigDecimal valorFrete) { this.valorFrete = valorFrete; }

    public StatusFrete getStatusFrete() { return statusFrete; }
    public void setStatusFrete(StatusFrete statusFrete) { this.statusFrete = statusFrete; }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }

    public Veiculo getVeiculo() { return veiculo; }
    public void setVeiculo(Veiculo veiculo) { this.veiculo = veiculo; }

    public Cidade getCidadeOrigem() { return cidadeOrigem; }
    public void setCidadeOrigem(Cidade cidadeOrigem) { this.cidadeOrigem = cidadeOrigem; }

    public Cidade getCidadeDestino() { return cidadeDestino; }
    public void setCidadeDestino(Cidade cidadeDestino) { this.cidadeDestino = cidadeDestino; }

    public Funcionario getFuncionario() { return funcionario; }
    public void setFuncionario(Funcionario funcionario) { this.funcionario = funcionario; }

    public CategoriaFrete getCategoriaFrete() { return categoriaFrete; }
    public void setCategoriaFrete(CategoriaFrete categoriaFrete) { this.categoriaFrete = categoriaFrete; }

    public List<ItemFrete> getItens() { return itens; }
    public void setItens(List<ItemFrete> itens) { this.itens = itens; }

    @Override
    public String toString() {
        return "Frete{id=" + id + ", codigo=" + codigo + ", status=" + statusFrete
                + ", valor=" + valorFrete + "}";
    }
}
