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

    /** Matrículas do aluno (preenchidas pelo serviço; não persistidas no documento do aluno). */
    @org.springframework.data.annotation.Transient
    private List<Matricula> matriculas = new java.util.ArrayList<>();

    /** Cria uma matrícula ATIVA deste aluno na disciplina, com o tipo informado. */
    public Matricula matricular(Disciplina disciplina, TipoMatricula tipo) {
        Matricula m = new Matricula();
        m.setAluno(this);
        m.setDisciplina(disciplina);
        m.setTipo(tipo);
        m.setStatus(br.pucminas.matriculas.enums.StatusMatricula.ATIVA);
        m.setData(new java.util.Date());
        matriculas.add(m);
        return m;
    }

    /** Cancela uma matrícula do aluno. */
    public void cancelarMatricula(Matricula matricula) {
        if (matricula != null) {
            matricula.cancelar();
        }
    }

    /** Retorna as matrículas do aluno. */
    public List<Matricula> consultarMatriculas() {
        return matriculas;
    }
}
