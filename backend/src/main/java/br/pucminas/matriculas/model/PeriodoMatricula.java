package br.pucminas.matriculas.model;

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
@Document(collection = "periodos_matricula")
public class PeriodoMatricula {

    @Id
    private String id;

    private Date inicio;

    private Date fim;

    private boolean aberto;

    /** Semestre ao qual o período se refere. */
    @DocumentReference
    private Semestre semestre;

    /** Indica se a data informada está dentro do período aberto. */
    public boolean estaAberto(Date data) {
        if (!aberto || data == null || inicio == null || fim == null) {
            return false;
        }
        return !data.before(inicio) && !data.after(fim);
    }

    /** Encerra o período de matrículas. */
    public void encerrar() {
        this.aberto = false;
    }
}
