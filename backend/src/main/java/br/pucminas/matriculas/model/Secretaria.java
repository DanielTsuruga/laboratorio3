package br.pucminas.matriculas.model;

import br.pucminas.matriculas.enums.Perfil;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class Secretaria extends Usuario {

    public Secretaria() {
        setPerfil(Perfil.SECRETARIA);
    }

    /** Gera o currículo (disciplinas ofertadas) de um semestre. */
    public void gerarCurriculo(Semestre semestre) {
        throw new UnsupportedOperationException("TODO");
    }

    /** Define o período de matrículas de um semestre. */
    public PeriodoMatricula definirPeriodoMatricula(Date inicio, Date fim, Semestre semestre) {
        throw new UnsupportedOperationException("TODO");
    }

    /** Encerra o período de matrículas, avaliando a ativação das disciplinas. */
    public void encerrarPeriodo(PeriodoMatricula periodo) {
        throw new UnsupportedOperationException("TODO");
    }
}
