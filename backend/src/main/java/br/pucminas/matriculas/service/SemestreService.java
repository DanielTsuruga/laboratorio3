package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.SemestreRequest;
import br.pucminas.matriculas.dto.SemestreResponse;
import br.pucminas.matriculas.exception.ConflitoException;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.model.Semestre;
import br.pucminas.matriculas.repository.MatriculaRepository;
import br.pucminas.matriculas.repository.PeriodoMatriculaRepository;
import br.pucminas.matriculas.repository.SemestreRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SemestreService {

    private final SemestreRepository semestreRepository;
    private final PeriodoMatriculaRepository periodoRepository;
    private final MatriculaRepository matriculaRepository;

    public SemestreService(SemestreRepository semestreRepository,
                           PeriodoMatriculaRepository periodoRepository,
                           MatriculaRepository matriculaRepository) {
        this.semestreRepository = semestreRepository;
        this.periodoRepository = periodoRepository;
        this.matriculaRepository = matriculaRepository;
    }

    public List<SemestreResponse> listar() {
        return semestreRepository.findAll().stream().map(SemestreResponse::from).toList();
    }

    public SemestreResponse buscar(String id) {
        return SemestreResponse.from(obter(id));
    }

    public SemestreResponse criar(SemestreRequest req) {
        Semestre semestre = new Semestre();
        semestre.setAno(req.ano());
        semestre.setPeriodo(req.periodo());
        return SemestreResponse.from(semestreRepository.save(semestre));
    }

    public SemestreResponse atualizar(String id, SemestreRequest req) {
        Semestre semestre = obter(id);
        semestre.setAno(req.ano());
        semestre.setPeriodo(req.periodo());
        return SemestreResponse.from(semestreRepository.save(semestre));
    }

    public void excluir(String id) {
        Semestre semestre = obter(id);
        boolean temPeriodos = periodoRepository.findAll().stream()
                .anyMatch(p -> p.getSemestre() != null && id.equals(p.getSemestre().getId()));
        boolean temMatriculas = matriculaRepository.findAll().stream()
                .anyMatch(m -> m.getSemestre() != null && id.equals(m.getSemestre().getId()));
        if (temPeriodos || temMatriculas) {
            throw new ConflitoException("Semestre possui períodos ou matrículas vinculados");
        }
        semestreRepository.delete(semestre);
    }

    public Semestre obter(String id) {
        return semestreRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Semestre não encontrado"));
    }
}
