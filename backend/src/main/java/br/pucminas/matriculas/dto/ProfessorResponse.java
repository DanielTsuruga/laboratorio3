package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.Professor;

public record ProfessorResponse(
        String id,
        String nome,
        String email
) {
    public static ProfessorResponse from(Professor professor) {
        return new ProfessorResponse(professor.getId(), professor.getNome(), professor.getEmail());
    }
}
