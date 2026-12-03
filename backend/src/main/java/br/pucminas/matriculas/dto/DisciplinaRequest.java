package br.pucminas.matriculas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record DisciplinaRequest(
        @NotBlank String nome,
        @PositiveOrZero int creditos,
        @Positive Integer vagasMaximas,
        @Positive Integer minimoAlunos,
        @NotBlank String cursoId,
        String professorId
) {
}
