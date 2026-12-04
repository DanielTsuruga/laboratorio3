package br.pucminas.matriculas.model;

import br.pucminas.matriculas.enums.Perfil;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class Secretaria extends Usuario {

    public Secretaria() {
        setPerfil(Perfil.SECRETARIA);
    }

    /** Associa as disciplinas ofertadas ao semestre informado (oferta do currículo). */
    public void gerarCurriculo(Semestre semestre, java.util.List<Disciplina> disciplinas) {
        if (semestre == null || disciplinas == null) {
            return;
        }
        disciplinas.forEach(d -> d.setStatus(br.pucminas.matriculas.enums.StatusDisciplina.EM_ANALISE));
    }

    /** Cria o período de matrículas (aberto) de um semestre. */
    public PeriodoMatricula definirPeriodoMatricula(Date inicio, Date fim, Semestre semestre) {
        PeriodoMatricula periodo = new PeriodoMatricula();
        periodo.setInicio(inicio);
        periodo.setFim(fim);
        periodo.setSemestre(semestre);
        periodo.setAberto(true);
        return periodo;
    }

    /**
     * Encerra o período de matrículas, avaliando a ativação de cada disciplina.
     * As disciplinas recebem o total de inscritos ativos antes da avaliação (feita
     * pelo serviço, dono da coleção de matrículas).
     */
    public void encerrarPeriodo(PeriodoMatricula periodo, java.util.List<Disciplina> disciplinas) {
        if (periodo != null) {
            periodo.encerrar();
        }
        if (disciplinas != null) {
            disciplinas.forEach(Disciplina::avaliarAtivacao);
        }
    }
}
