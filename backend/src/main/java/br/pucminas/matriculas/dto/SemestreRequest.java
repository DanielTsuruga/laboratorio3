package br.pucminas.matriculas.dto;

import jakarta.validation.constraints.Positive;

public record SemestreRequest(
        @Positive int ano,
        @Positive int periodo
) {
}
