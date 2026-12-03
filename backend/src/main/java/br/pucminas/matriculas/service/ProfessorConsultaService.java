package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.AlunoMatriculadoResponse;
import br.pucminas.matriculas.dto.DisciplinaResponse;
import br.pucminas.matriculas.enums.Perfil;
import br.pucminas.matriculas.enums.StatusMatricula;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;
import br.pucminas.matriculas.repository.ProfessorRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProfessorConsultaService {

    private final DisciplinaRepository disciplinaRepository;
    private final MatriculaRepository matriculaRepository;
    private final ProfessorRepository professorRepository;

    public ProfessorConsultaService(DisciplinaRepository disciplinaRepository,
                                    MatriculaRepository matriculaRepository,
                                    ProfessorRepository professorRepository) {
        this.disciplinaRepository = disciplinaRepository;
        this.matriculaRepository = matriculaRepository;
        this.professorRepository = professorRepository;
    }

    public List<DisciplinaResponse> minhasDisciplinas(String professorId) {
        obterProfessor(professorId);
        return disciplinaRepository.findAll().stream()
                .filter(d -> d.getProfessor() != null && professorId.equals(d.getProfessor().getId()))
                .map(DisciplinaResponse::from)
                .toList();
    }

    /** Alunos com matrícula ativa na disciplina; só se a disciplina for do próprio professor. */
    public List<AlunoMatriculadoResponse> alunosDaDisciplina(String professorId, String disciplinaId) {
        obterProfessor(professorId);
        Disciplina disciplina = disciplinaRepository.findById(disciplinaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Disciplina não encontrada"));
        if (disciplina.getProfessor() == null || !professorId.equals(disciplina.getProfessor().getId())) {
            // Não é do professor: 404 para não revelar existência de disciplina alheia
            throw new RecursoNaoEncontradoException("Disciplina não encontrada");
        }
        return matriculaRepository.findByDisciplinaIdAndStatus(disciplinaId, StatusMatricula.ATIVA).stream()
                .map(AlunoMatriculadoResponse::from)
                .toList();
    }

    private Professor obterProfessor(String professorId) {
        return professorRepository.findById(professorId)
                .filter(p -> p.getPerfil() == Perfil.PROFESSOR)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Professor não encontrado"));
    }
}
