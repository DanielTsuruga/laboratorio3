package br.pucminas.matriculas.model;

import br.pucminas.matriculas.enums.StatusMatricula;
import br.pucminas.matriculas.enums.TipoMatricula;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@Document(collection = "matriculas")
public class Matricula {

    @Id
    private String id;

    /** Aluno inscrito. */
    @DocumentReference
    private Aluno aluno;

    /** Disciplina da inscrição. */
    @DocumentReference
    private Disciplina disciplina;

    /** Semestre da inscrição. */
    @DocumentReference
    private Semestre semestre;

    private TipoMatricula tipo;

    private StatusMatricula status = StatusMatricula.ATIVA;

    private Date data;

    /** Cancela a matrícula. */
    public void cancelar() {
        throw new UnsupportedOperationException("TODO");
    }
}
