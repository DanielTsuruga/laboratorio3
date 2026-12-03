package br.pucminas.matriculas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

public record CursoRequest(
        @NotBlank String nome,
        @PositiveOrZero int creditos
) {
}
