package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.PeriodoMatricula;

import java.util.Date;

public record PeriodoMatriculaResponse(
        String id,
        Date inicio,
        Date fim,
        boolean aberto,
        String semestreId,
        Integer semestreAno,
        Integer semestrePeriodo
) {
    public static PeriodoMatriculaResponse from(PeriodoMatricula p) {
        var s = p.getSemestre();
        return new PeriodoMatriculaResponse(
                p.getId(),
                p.getInicio(),
                p.getFim(),
                p.isAberto(),
                s != null ? s.getId() : null,
                s != null ? s.getAno() : null,
                s != null ? s.getPeriodo() : null
        );
    }
}
