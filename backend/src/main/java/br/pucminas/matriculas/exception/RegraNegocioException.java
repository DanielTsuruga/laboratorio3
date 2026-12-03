package br.pucminas.matriculas.exception;

/** Lançada em violações de regra de validação de negócio (resulta em 400). */
public class RegraNegocioException extends RuntimeException {
    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
