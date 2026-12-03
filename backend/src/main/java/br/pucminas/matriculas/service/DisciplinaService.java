package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.DisciplinaRequest;
import br.pucminas.matriculas.dto.DisciplinaResponse;
import br.pucminas.matriculas.exception.ConflitoException;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;
import br.pucminas.matriculas.repository.ProfessorRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DisciplinaService {

    private final DisciplinaRepository disciplinaRepository;
    private final ProfessorRepository professorRepository;
    private final MatriculaRepository matriculaRepository;
    private final CursoService cursoService;

    public DisciplinaService(DisciplinaRepository disciplinaRepository,
                             ProfessorRepository professorRepository,
                             MatriculaRepository matriculaRepository,
                             CursoService cursoService) {
        this.disciplinaRepository = disciplinaRepository;
        this.professorRepository = professorRepository;
        this.matriculaRepository = matriculaRepository;
        this.cursoService = cursoService;
    }

    public List<DisciplinaResponse> listar() {
        return disciplinaRepository.findAll().stream().map(DisciplinaResponse::from).toList();
    }

    public DisciplinaResponse buscar(String id) {
        return DisciplinaResponse.from(obter(id));
    }

    public DisciplinaResponse criar(DisciplinaRequest req) {
        Disciplina d = new Disciplina();
        aplicar(d, req);
        return DisciplinaResponse.from(disciplinaRepository.save(d));
    }

    public DisciplinaResponse atualizar(String id, DisciplinaRequest req) {
        Disciplina d = obter(id);
        aplicar(d, req);
        return DisciplinaResponse.from(disciplinaRepository.save(d));
    }

    public void excluir(String id) {
        Disciplina d = obter(id);
        boolean temMatriculas = matriculaRepository.findAll().stream()
                .anyMatch(m -> m.getDisciplina() != null && id.equals(m.getDisciplina().getId()));
        if (temMatriculas) {
            throw new ConflitoException("Disciplina possui matrículas vinculadas");
        }
        disciplinaRepository.delete(d);
    }

    private void aplicar(Disciplina d, DisciplinaRequest req) {
        d.setNome(req.nome());
        d.setCreditos(req.creditos());
        d.setVagasMaximas(req.vagasMaximas() != null ? req.vagasMaximas() : 60);
        d.setMinimoAlunos(req.minimoAlunos() != null ? req.minimoAlunos() : 3);
        d.setCurso(cursoService.obter(req.cursoId()));
        if (req.professorId() != null && !req.professorId().isBlank()) {
            Professor professor = professorRepository.findById(req.professorId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Professor não encontrado"));
            d.setProfessor(professor);
        } else {
            d.setProfessor(null);
        }
    }

    public Disciplina obter(String id) {
        return disciplinaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Disciplina não encontrada"));
    }
}
