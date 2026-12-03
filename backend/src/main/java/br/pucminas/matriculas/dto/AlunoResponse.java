package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.Aluno;

public record AlunoResponse(
        String id,
        String nome,
        String email,
        String matriculaNumero,
        String cursoId,
        String cursoNome
) {
    public static AlunoResponse from(Aluno aluno) {
        var curso = aluno.getCurso();
        return new AlunoResponse(
                aluno.getId(),
                aluno.getNome(),
                aluno.getEmail(),
                aluno.getMatriculaNumero(),
                curso != null ? curso.getId() : null,
                curso != null ? curso.getNome() : null
        );
    }
}
