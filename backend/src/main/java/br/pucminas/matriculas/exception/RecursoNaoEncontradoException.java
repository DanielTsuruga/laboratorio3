package br.pucminas.matriculas.exception;

/** Lançada quando um recurso referenciado por id não existe (resulta em 404). */
public class RecursoNaoEncontradoException extends RuntimeException {
    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
