package br.pucminas.matriculas.model;

import br.pucminas.matriculas.enums.StatusDisciplina;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;

@Getter
@Setter
@NoArgsConstructor
@Document(collection = "disciplinas")
public class Disciplina {

    @Id
    private String id;

    @NotBlank
    private String nome;

    @PositiveOrZero
    private int creditos;

    private int vagasMaximas = 60;

    private int minimoAlunos = 3;

    private StatusDisciplina status = StatusDisciplina.EM_ANALISE;

    /** Professor responsável (opcional). */
    @DocumentReference
    private Professor professor;

    /** Curso ao qual a disciplina pertence. */
    @DocumentReference
    private Curso curso;

    /** Indica se a disciplina atingiu a capacidade máxima (vagasMaximas). */
    public boolean estaLotada() {
        throw new UnsupportedOperationException("TODO");
    }

    /** Total de alunos com matrícula ativa na disciplina. */
    public int totalInscritos() {
        throw new UnsupportedOperationException("TODO");
    }

    /** Avalia a ativação/cancelamento da disciplina conforme o mínimo de alunos. */
    public void avaliarAtivacao() {
        throw new UnsupportedOperationException("TODO");
    }
}
