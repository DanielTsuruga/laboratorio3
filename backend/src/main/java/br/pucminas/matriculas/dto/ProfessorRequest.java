package br.pucminas.matriculas.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ProfessorRequest(
        @NotBlank String nome,
        @NotBlank @Email String email,
        /** Senha inicial; obrigatória na criação, opcional na edição (em branco mantém a atual). */
        String senha
) {
}
