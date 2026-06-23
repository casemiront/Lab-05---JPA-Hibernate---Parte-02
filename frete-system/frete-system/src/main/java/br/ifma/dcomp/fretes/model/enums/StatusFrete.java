package br.ifma.dcomp.fretes.model.enums;

/**
 * Enum que representa os possíveis status de um Frete.
 * A progressão válida é: PENDENTE -> EM_TRANSPORTE -> ENTREGUE
 * CANCELADO pode ser feito a partir de PENDENTE.
 */
public enum StatusFrete {
    PENDENTE(0),
    EM_TRANSPORTE(1),
    ENTREGUE(2),
    CANCELADO(3);

    private final int ordem;

    StatusFrete(int ordem) {
        this.ordem = ordem;
    }

    public int getOrdem() {
        return ordem;
    }

    /**
     * Verifica se a transição para o novo status é válida.
     * Regras:
     * - Não permite retrocesso de status
     * - CANCELADO não pode ser alterado
     * - EM_TRANSPORTE exige que o status atual seja PENDENTE
     */
    public boolean podeTransicionarPara(StatusFrete novoStatus) {
        if (this == CANCELADO) {
            return false; // Frete cancelado não pode ser alterado
        }
        if (novoStatus == CANCELADO) {
            return this == PENDENTE; // Só pode cancelar se estiver PENDENTE
        }
        if (novoStatus == EM_TRANSPORTE) {
            return this == PENDENTE; // EM_TRANSPORTE exige status PENDENTE
        }
        if (novoStatus == ENTREGUE) {
            return this == EM_TRANSPORTE; // ENTREGUE exige EM_TRANSPORTE
        }
        return false;
    }
}
