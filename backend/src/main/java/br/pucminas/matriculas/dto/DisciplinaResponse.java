package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.enums.StatusDisciplina;
import br.pucminas.matriculas.model.Disciplina;

public record DisciplinaResponse(
        String id,
        String nome,
        int creditos,
        int vagasMaximas,
        int minimoAlunos,
        StatusDisciplina status,
        String cursoId,
        String cursoNome,
        String professorId,
        String professorNome
) {
    public static DisciplinaResponse from(Disciplina d) {
        var curso = d.getCurso();
        var prof = d.getProfessor();
        return new DisciplinaResponse(
                d.getId(),
                d.getNome(),
                d.getCreditos(),
                d.getVagasMaximas(),
                d.getMinimoAlunos(),
                d.getStatus(),
                curso != null ? curso.getId() : null,
                curso != null ? curso.getNome() : null,
                prof != null ? prof.getId() : null,
                prof != null ? prof.getNome() : null
        );
    }
}
