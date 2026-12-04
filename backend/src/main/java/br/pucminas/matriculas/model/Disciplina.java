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

    /**
     * Total de alunos com matrícula ativa na disciplina. Não é persistido:
     * o serviço o preenche a partir da coleção de matrículas antes de avaliar a ativação.
     */
    @org.springframework.data.annotation.Transient
    private int inscritosAtivos;

    /** Indica se a disciplina atingiu a capacidade máxima (vagasMaximas). */
    public boolean estaLotada() {
        return inscritosAtivos >= vagasMaximas;
    }

    /** Total de alunos com matrícula ativa na disciplina. */
    public int totalInscritos() {
        return inscritosAtivos;
    }

    /**
     * Avalia a ativação/cancelamento da disciplina conforme o mínimo de alunos.
     * Com menos de {@code minimoAlunos} inscritos ativos a disciplina é CANCELADA;
     * caso contrário passa a ATIVA.
     */
    public void avaliarAtivacao() {
        this.status = inscritosAtivos < minimoAlunos
                ? StatusDisciplina.CANCELADA
                : StatusDisciplina.ATIVA;
    }
}
