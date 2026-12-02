package br.pucminas.matriculas.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Getter
@Setter
@NoArgsConstructor
@Document(collection = "cursos")
public class Curso {

    @Id
    private String id;

    @NotBlank
    private String nome;

    @PositiveOrZero
    private int creditos;
}
