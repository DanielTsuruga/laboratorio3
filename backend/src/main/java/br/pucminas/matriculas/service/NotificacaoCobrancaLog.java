package br.pucminas.matriculas.service;

import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Semestre;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/** Implementação simples da integração de cobrança: apenas registra em log (sem sistema externo real). */
@Service
public class NotificacaoCobrancaLog implements NotificacaoCobranca {

    private static final Logger log = LoggerFactory.getLogger(NotificacaoCobrancaLog.class);

    @Override
    public void notificar(Aluno aluno, Semestre semestre) {
        log.info("[COBRANCA] Matricula registrada para cobranca: aluno={} ({}), semestre={}/{}",
                aluno.getNome(),
                aluno.getId(),
                semestre != null ? semestre.getAno() : "?",
                semestre != null ? semestre.getPeriodo() : "?");
    }
}
