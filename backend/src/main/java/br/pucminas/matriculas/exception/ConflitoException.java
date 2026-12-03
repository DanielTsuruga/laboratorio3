package br.pucminas.matriculas.exception;

/** Lançada em conflitos de regra de negócio, ex.: email duplicado ou exclusão com vínculos (resulta em 409). */
public class ConflitoException extends RuntimeException {
    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}
