package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.CursoRequest;
import br.pucminas.matriculas.dto.CursoResponse;
import br.pucminas.matriculas.exception.ConflitoException;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.CursoRepository;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CursoService {

    private final CursoRepository cursoRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final AlunoRepository alunoRepository;

    public CursoService(CursoRepository cursoRepository,
                        DisciplinaRepository disciplinaRepository,
                        AlunoRepository alunoRepository) {
        this.cursoRepository = cursoRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.alunoRepository = alunoRepository;
    }

    public List<CursoResponse> listar() {
        return cursoRepository.findAll().stream().map(CursoResponse::from).toList();
    }

    public CursoResponse buscar(String id) {
        return CursoResponse.from(obter(id));
    }

    public CursoResponse criar(CursoRequest req) {
        Curso curso = new Curso();
        curso.setNome(req.nome());
        curso.setCreditos(req.creditos());
        return CursoResponse.from(cursoRepository.save(curso));
    }

    public CursoResponse atualizar(String id, CursoRequest req) {
        Curso curso = obter(id);
        curso.setNome(req.nome());
        curso.setCreditos(req.creditos());
        return CursoResponse.from(cursoRepository.save(curso));
    }

    public void excluir(String id) {
        Curso curso = obter(id);
        boolean temDisciplinas = disciplinaRepository.findAll().stream()
                .anyMatch(d -> d.getCurso() != null && id.equals(d.getCurso().getId()));
        boolean temAlunos = alunoRepository.findAll().stream()
                .anyMatch(a -> a.getCurso() != null && id.equals(a.getCurso().getId()));
        if (temDisciplinas || temAlunos) {
            throw new ConflitoException("Curso possui disciplinas ou alunos vinculados");
        }
        cursoRepository.delete(curso);
    }

    public Curso obter(String id) {
        return cursoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Curso não encontrado"));
    }
}
