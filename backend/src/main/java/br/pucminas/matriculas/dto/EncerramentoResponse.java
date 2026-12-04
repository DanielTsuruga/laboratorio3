package br.pucminas.matriculas.dto;

import java.util.List;

/** Resumo do encerramento de um período de matrículas. */
public record EncerramentoResponse(
        String periodoId,
        int disciplinasAtivas,
        int disciplinasCanceladas,
        int matriculasCanceladas,
        List<String> nomesAtivas,
        List<String> nomesCanceladas
) {
}
