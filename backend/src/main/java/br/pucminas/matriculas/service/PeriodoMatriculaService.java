package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.EncerramentoResponse;
import br.pucminas.matriculas.dto.PeriodoMatriculaRequest;
import br.pucminas.matriculas.dto.PeriodoMatriculaResponse;
import br.pucminas.matriculas.enums.StatusDisciplina;
import br.pucminas.matriculas.enums.StatusMatricula;
import br.pucminas.matriculas.exception.ConflitoException;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.PeriodoMatricula;
import br.pucminas.matriculas.model.Secretaria;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;
import br.pucminas.matriculas.repository.PeriodoMatriculaRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class PeriodoMatriculaService {

    private final PeriodoMatriculaRepository periodoRepository;
    private final SemestreService semestreService;
    private final DisciplinaRepository disciplinaRepository;
    private final MatriculaRepository matriculaRepository;

    public PeriodoMatriculaService(PeriodoMatriculaRepository periodoRepository,
                                   SemestreService semestreService,
                                   DisciplinaRepository disciplinaRepository,
                                   MatriculaRepository matriculaRepository) {
        this.periodoRepository = periodoRepository;
        this.semestreService = semestreService;
        this.disciplinaRepository = disciplinaRepository;
        this.matriculaRepository = matriculaRepository;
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

    /**
     * Encerra o período: marca aberto=false e, para cada disciplina do semestre, define
     * status ATIVA ou CANCELADA conforme o mínimo de alunos. Matrículas ATIVAS das
     * disciplinas canceladas passam a CANCELADA. Retorna o resumo da operação.
     * Encerrar um período já fechado dá 409 (ConflitoException).
     */
    public EncerramentoResponse encerrar(String id) {
        PeriodoMatricula periodo = obter(id);
        if (!periodo.isAberto()) {
            throw new ConflitoException("Período já encerrado");
        }
        String semestreId = periodo.getSemestre() != null ? periodo.getSemestre().getId() : null;

        // Matrículas ATIVAS do semestre, agrupadas por disciplina.
        List<Matricula> ativasDoSemestre = matriculaRepository.findAll().stream()
                .filter(m -> m.getStatus() == StatusMatricula.ATIVA)
                .filter(m -> m.getSemestre() != null && m.getSemestre().getId().equals(semestreId))
                .filter(m -> m.getDisciplina() != null)
                .toList();

        // Disciplinas do semestre = as que têm qualquer matrícula (qualquer status) no semestre.
        Map<String, Disciplina> disciplinasDoSemestre = new LinkedHashMap<>();
        Map<String, Integer> inscritosPorDisciplina = new LinkedHashMap<>();
        matriculaRepository.findAll().stream()
                .filter(m -> m.getSemestre() != null && m.getSemestre().getId().equals(semestreId))
                .filter(m -> m.getDisciplina() != null)
                .forEach(m -> disciplinasDoSemestre.putIfAbsent(m.getDisciplina().getId(), m.getDisciplina()));
        for (Matricula m : ativasDoSemestre) {
            inscritosPorDisciplina.merge(m.getDisciplina().getId(), 1, Integer::sum);
        }

        Secretaria secretaria = new Secretaria();
        List<Disciplina> disciplinas = new ArrayList<>(disciplinasDoSemestre.values());
        disciplinas.forEach(d -> d.setInscritosAtivos(inscritosPorDisciplina.getOrDefault(d.getId(), 0)));

        // Encerra o período e avalia a ativação de cada disciplina.
        secretaria.encerrarPeriodo(periodo, disciplinas);
        periodoRepository.save(periodo);

        List<String> nomesAtivas = new ArrayList<>();
        List<String> nomesCanceladas = new ArrayList<>();
        int matriculasCanceladas = 0;

        for (Disciplina d : disciplinas) {
            disciplinaRepository.save(d);
            if (d.getStatus() == StatusDisciplina.CANCELADA) {
                nomesCanceladas.add(d.getNome());
                // Cancela as matrículas ATIVAS da disciplina cancelada.
                for (Matricula m : ativasDoSemestre) {
                    if (d.getId().equals(m.getDisciplina().getId())) {
                        m.cancelar();
                        matriculaRepository.save(m);
                        matriculasCanceladas++;
                    }
                }
            } else {
                nomesAtivas.add(d.getNome());
            }
        }

        return new EncerramentoResponse(
                periodo.getId(),
                nomesAtivas.size(),
                nomesCanceladas.size(),
                matriculasCanceladas,
                nomesAtivas,
                nomesCanceladas
        );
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
