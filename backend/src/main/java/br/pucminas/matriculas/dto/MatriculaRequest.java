package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.enums.TipoMatricula;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MatriculaRequest(
        @NotBlank String disciplinaId,
        @NotNull TipoMatricula tipo
) {
}
