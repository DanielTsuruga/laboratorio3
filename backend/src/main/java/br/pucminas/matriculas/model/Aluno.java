package br.pucminas.matriculas.model;

import br.pucminas.matriculas.enums.Perfil;
import br.pucminas.matriculas.enums.TipoMatricula;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.DocumentReference;

import java.util.List;

@Getter
@Setter
public class Aluno extends Usuario {

    private String matriculaNumero;

    /** Referência ao curso ao qual o aluno pertence. */
    @DocumentReference
    private Curso curso;

    public Aluno() {
        setPerfil(Perfil.ALUNO);
    }

    /** Matricula o aluno em uma disciplina com o tipo informado. */
    public Matricula matricular(Disciplina disciplina, TipoMatricula tipo) {
        throw new UnsupportedOperationException("TODO");
    }

    /** Cancela uma matrícula do aluno. */
    public void cancelarMatricula(Matricula matricula) {
        throw new UnsupportedOperationException("TODO");
    }

    /** Retorna as matrículas do aluno. */
    public List<Matricula> consultarMatriculas() {
        throw new UnsupportedOperationException("TODO");
    }
}
