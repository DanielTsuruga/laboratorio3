package br.pucminas.matriculas.model;

import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Setter
@NoArgsConstructor
@Document(collection = "semestres")
public class Semestre {

    @Id
    private String id;

    @Positive
    private int ano;

    @Positive
    private int periodo;
}
