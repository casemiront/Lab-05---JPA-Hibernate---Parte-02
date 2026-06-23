package br.ifma.dcomp.fretes.exception;

/**
 * Exceção lançada quando não há veículo disponível com capacidade
 * suficiente para o peso total dos itens do frete.
 */
public class VeiculoInsuficienteException extends FreteException {

    private final float pesoTotal;

    public VeiculoInsuficienteException(float pesoTotal) {
        super(String.format(
            "Não há veículo disponível com capacidade suficiente para o peso total de %.2f kg.",
            pesoTotal
        ));
        this.pesoTotal = pesoTotal;
    }

    public float getPesoTotal() { return pesoTotal; }
}
