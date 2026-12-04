package br.pucminas.matriculas.model;

import br.pucminas.matriculas.enums.Perfil;
import br.pucminas.matriculas.enums.StatusMatricula;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class Professor extends Usuario {

    public Professor() {
        setPerfil(Perfil.PROFESSOR);
    }

    /**
     * Lista os alunos com matrícula ATIVA na disciplina indicada, desde que ela
     * seja lecionada por este professor. As matrículas candidatas são informadas
     * pelo serviço (não há referência persistida do professor para matrículas).
     */
    public List<Aluno> consultarAlunos(Disciplina disciplina, List<Matricula> matriculas) {
        List<Aluno> alunos = new ArrayList<>();
        if (disciplina == null || disciplina.getProfessor() == null
                || !getId().equals(disciplina.getProfessor().getId()) || matriculas == null) {
            return alunos;
        }
        for (Matricula m : matriculas) {
            if (m.getStatus() == StatusMatricula.ATIVA
                    && m.getDisciplina() != null
                    && disciplina.getId().equals(m.getDisciplina().getId())
                    && m.getAluno() != null) {
                alunos.add(m.getAluno());
            }
        }
        return alunos;
    }
}
