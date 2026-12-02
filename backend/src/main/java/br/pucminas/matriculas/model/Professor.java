package br.pucminas.matriculas.model;

import br.pucminas.matriculas.enums.Perfil;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class Professor extends Usuario {

    public Professor() {
        setPerfil(Perfil.PROFESSOR);
    }

    /** Lista os alunos matriculados em uma disciplina lecionada pelo professor. */
    public List<Aluno> consultarAlunos(Disciplina disciplina) {
        throw new UnsupportedOperationException("TODO");
    }
}
