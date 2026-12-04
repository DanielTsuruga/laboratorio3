package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.enums.StatusDisciplina;
import br.pucminas.matriculas.enums.StatusMatricula;
import br.pucminas.matriculas.enums.TipoMatricula;
import br.pucminas.matriculas.model.Matricula;

import java.util.Date;

public record MatriculaResponse(
        String id,
        String disciplinaId,
        String disciplinaNome,
        TipoMatricula tipo,
        StatusMatricula status,
        StatusDisciplina disciplinaStatus,
        Date data,
        String semestreId,
        Integer semestreAno,
        Integer semestrePeriodo
) {
    public static MatriculaResponse from(Matricula m) {
        var disc = m.getDisciplina();
        var sem = m.getSemestre();
        return new MatriculaResponse(
                m.getId(),
                disc != null ? disc.getId() : null,
                disc != null ? disc.getNome() : null,
                m.getTipo(),
                m.getStatus(),
                disc != null ? disc.getStatus() : null,
                m.getData(),
                sem != null ? sem.getId() : null,
                sem != null ? sem.getAno() : null,
                sem != null ? sem.getPeriodo() : null
        );
    }
}
