package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.Curso;

public record CursoResponse(
        String id,
        String nome,
        int creditos
) {
    public static CursoResponse from(Curso curso) {
        return new CursoResponse(curso.getId(), curso.getNome(), curso.getCreditos());
    }
}
