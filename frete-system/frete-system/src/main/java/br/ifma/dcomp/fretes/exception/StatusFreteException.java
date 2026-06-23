package br.ifma.dcomp.fretes.exception;

import br.ifma.dcomp.fretes.model.enums.StatusFrete;

/**
 * Exceção lançada quando uma transição de status de frete é inválida.
 */
public class StatusFreteException extends FreteException {

    private final StatusFrete statusAtual;
    private final StatusFrete novoStatus;

    public StatusFreteException(StatusFrete statusAtual, StatusFrete novoStatus) {
        super(construirMensagem(statusAtual, novoStatus));
        this.statusAtual = statusAtual;
        this.novoStatus = novoStatus;
    }

    private static String construirMensagem(StatusFrete atual, StatusFrete novo) {
        if (atual == StatusFrete.CANCELADO) {
            return "Não é possível alterar o status de um frete CANCELADO.";
        }
        return String.format(
            "Transição inválida de status: '%s' → '%s'. " +
            "Verifique a ordem das transições permitidas: PENDENTE → EM_TRANSPORTE → ENTREGUE.",
            atual, novo
        );
    }

    public StatusFrete getStatusAtual() { return statusAtual; }
    public StatusFrete getNovoStatus() { return novoStatus; }
}
