package br.pucminas.matriculas.service;

import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Semestre;

/** Integração com o sistema externo de cobrança. */
public interface NotificacaoCobranca {

    /** Notifica a cobrança após a matrícula de um aluno em um semestre. */
    void notificar(Aluno aluno, Semestre semestre);
}
