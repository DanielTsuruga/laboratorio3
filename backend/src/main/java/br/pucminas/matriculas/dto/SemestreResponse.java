package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.Semestre;

public record SemestreResponse(
        String id,
        int ano,
        int periodo
) {
    public static SemestreResponse from(Semestre semestre) {
        return new SemestreResponse(semestre.getId(), semestre.getAno(), semestre.getPeriodo());
    }
}
