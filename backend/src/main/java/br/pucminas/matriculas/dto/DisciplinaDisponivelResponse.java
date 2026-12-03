package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.Disciplina;

public record DisciplinaDisponivelResponse(
        String id,
        String nome,
        int creditos,
        int vagasMaximas,
        long inscritosAtivos,
        long vagasRestantes,
        String cursoNome,
        String professorNome
) {
    public static DisciplinaDisponivelResponse from(Disciplina d, long inscritosAtivos) {
        var curso = d.getCurso();
        var prof = d.getProfessor();
        return new DisciplinaDisponivelResponse(
                d.getId(),
                d.getNome(),
                d.getCreditos(),
                d.getVagasMaximas(),
                inscritosAtivos,
                Math.max(0, d.getVagasMaximas() - inscritosAtivos),
                curso != null ? curso.getNome() : null,
                prof != null ? prof.getNome() : null
        );
    }
}
