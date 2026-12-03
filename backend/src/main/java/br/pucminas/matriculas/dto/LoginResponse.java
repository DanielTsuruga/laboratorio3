package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.enums.Perfil;

public record LoginResponse(
        String token,
        Perfil perfil,
        String nome
) {
}
