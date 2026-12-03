package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.PeriodoMatriculaRequest;
import br.pucminas.matriculas.dto.PeriodoMatriculaResponse;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.PeriodoMatricula;
import br.pucminas.matriculas.repository.PeriodoMatriculaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PeriodoMatriculaService {

    private final PeriodoMatriculaRepository periodoRepository;
    private final SemestreService semestreService;

    public PeriodoMatriculaService(PeriodoMatriculaRepository periodoRepository,
                                   SemestreService semestreService) {
        this.periodoRepository = periodoRepository;
        this.semestreService = semestreService;
    }

    public List<PeriodoMatriculaResponse> listar() {
        return periodoRepository.findAll().stream().map(PeriodoMatriculaResponse::from).toList();
    }

    public PeriodoMatriculaResponse buscar(String id) {
        return PeriodoMatriculaResponse.from(obter(id));
    }

    public PeriodoMatriculaResponse criar(PeriodoMatriculaRequest req) {
        validarDatas(req);
        PeriodoMatricula p = new PeriodoMatricula();
        aplicar(p, req, null);
        return PeriodoMatriculaResponse.from(periodoRepository.save(p));
    }

    public PeriodoMatriculaResponse atualizar(String id, PeriodoMatriculaRequest req) {
        validarDatas(req);
        PeriodoMatricula p = obter(id);
        aplicar(p, req, id);
        return PeriodoMatriculaResponse.from(periodoRepository.save(p));
    }

    public void excluir(String id) {
        periodoRepository.delete(obter(id));
    }

    private void validarDatas(PeriodoMatriculaRequest req) {
        if (!req.inicio().before(req.fim())) {
            throw new RegraNegocioException("A data de início deve ser anterior à data de fim");
        }
    }

    private void aplicar(PeriodoMatricula p, PeriodoMatriculaRequest req, String idAtual) {
        var semestre = semestreService.obter(req.semestreId());
        validarSemSobreposicao(req, idAtual);
        p.setInicio(req.inicio());
        p.setFim(req.fim());
        p.setSemestre(semestre);
        p.setAberto(req.aberto() != null ? req.aberto() : false);
    }

    /** Impede dois períodos sobrepostos no mesmo semestre. */
    private void validarSemSobreposicao(PeriodoMatriculaRequest req, String idAtual) {
        boolean sobrepoe = periodoRepository.findAll().stream()
                .filter(outro -> !outro.getId().equals(idAtual))
                .filter(outro -> outro.getSemestre() != null
                        && req.semestreId().equals(outro.getSemestre().getId()))
                .anyMatch(outro -> req.inicio().before(outro.getFim())
                        && outro.getInicio().before(req.fim()));
        if (sobrepoe) {
            throw new RegraNegocioException("Já existe um período sobreposto neste semestre");
        }
    }

    public PeriodoMatricula obter(String id) {
        return periodoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Período de matrícula não encontrado"));
    }
}
