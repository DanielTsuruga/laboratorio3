package br.pucminas.matriculas.model;

import br.pucminas.matriculas.enums.StatusMatricula;
import br.pucminas.matriculas.enums.TipoMatricula;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@Document(collection = "matriculas")
// Índice único parcial: impede duas matrículas ATIVAS do mesmo aluno na mesma disciplina/semestre
// (corridas de concorrência), mas permite reatribuir após cancelamento (status CANCELADA fica fora do filtro).
@CompoundIndex(
        name = "uk_matricula_ativa",
        def = "{'aluno': 1, 'disciplina': 1, 'semestre': 1}",
        unique = true,
        partialFilter = "{ 'status': 'ATIVA' }"
)
public class Matricula {

    @Id
    private String id;

    /** Aluno inscrito. */
    @DocumentReference
    @Field("aluno")
    private Aluno aluno;

    /** Disciplina da inscrição. */
    @DocumentReference
    @Field("disciplina")
    private Disciplina disciplina;

    /** Semestre da inscrição. */
    @DocumentReference
    @Field("semestre")
    private Semestre semestre;

    private TipoMatricula tipo;

    private StatusMatricula status = StatusMatricula.ATIVA;

    private Date data;

    /** Cancela a matrícula. */
    public void cancelar() {
        throw new UnsupportedOperationException("TODO");
    }
}
