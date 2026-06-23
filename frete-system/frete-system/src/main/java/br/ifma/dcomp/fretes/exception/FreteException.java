package br.ifma.dcomp.fretes.exception;

/**
 * Exceção base para erros de negócio do sistema de fretes.
 */
public class FreteException extends RuntimeException {

    public FreteException(String mensagem) {
        super(mensagem);
    }

    public FreteException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
