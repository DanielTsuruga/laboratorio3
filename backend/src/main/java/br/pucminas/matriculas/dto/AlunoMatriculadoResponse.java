package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.enums.TipoMatricula;
import br.pucminas.matriculas.model.Matricula;

/** Aluno matriculado visto pelo professor (nome e email; nunca senhaHash). */
public record AlunoMatriculadoResponse(
        String alunoId,
        String nome,
        String email,
        String matriculaNumero,
        TipoMatricula tipo
) {
    public static AlunoMatriculadoResponse from(Matricula m) {
        var a = m.getAluno();
        return new AlunoMatriculadoResponse(
                a != null ? a.getId() : null,
                a != null ? a.getNome() : null,
                a != null ? a.getEmail() : null,
                a != null ? a.getMatriculaNumero() : null,
                m.getTipo()
        );
    }
}
