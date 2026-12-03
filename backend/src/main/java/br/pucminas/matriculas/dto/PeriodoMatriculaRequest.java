package br.pucminas.matriculas.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Date;

public record PeriodoMatriculaRequest(
        @NotNull Date inicio,
        @NotNull Date fim,
        @NotBlank String semestreId,
        Boolean aberto
) {
}
