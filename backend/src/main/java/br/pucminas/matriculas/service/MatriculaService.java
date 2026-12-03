package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.DisciplinaDisponivelResponse;
import br.pucminas.matriculas.dto.MatriculaRequest;
import br.pucminas.matriculas.dto.MatriculaResponse;
import br.pucminas.matriculas.enums.Perfil;
import br.pucminas.matriculas.enums.StatusDisciplina;
import br.pucminas.matriculas.enums.StatusMatricula;
import br.pucminas.matriculas.enums.TipoMatricula;
import br.pucminas.matriculas.exception.ConflitoException;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.PeriodoMatricula;
import br.pucminas.matriculas.model.Semestre;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;
import br.pucminas.matriculas.repository.PeriodoMatriculaRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class MatriculaService {

    private static final int MAX_OBRIGATORIAS = 4;
    private static final int MAX_OPTATIVAS = 2;

    private final MatriculaRepository matriculaRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final PeriodoMatriculaRepository periodoRepository;
    private final AlunoRepository alunoRepository;
    private final NotificacaoCobranca notificacaoCobranca;

    public MatriculaService(MatriculaRepository matriculaRepository,
                            DisciplinaRepository disciplinaRepository,
                            PeriodoMatriculaRepository periodoRepository,
                            AlunoRepository alunoRepository,
                            NotificacaoCobranca notificacaoCobranca) {
        this.matriculaRepository = matriculaRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.periodoRepository = periodoRepository;
        this.alunoRepository = alunoRepository;
        this.notificacaoCobranca = notificacaoCobranca;
    }

    /** Disciplinas do semestre vigente, não canceladas e com vaga restante. */
    public List<DisciplinaDisponivelResponse> disciplinasDisponiveis() {
        Semestre vigente = semestreVigente();
        return disciplinaRepository.findAll().stream()
                .filter(d -> d.getStatus() != StatusDisciplina.CANCELADA)
                .map(d -> DisciplinaDisponivelResponse.from(d, inscritosAtivos(d.getId())))
                .filter(dto -> dto.vagasRestantes() > 0)
                .toList();
    }

    public List<MatriculaResponse> minhasMatriculas(String alunoId) {
        obterAluno(alunoId);
        return matriculaRepository.findByAlunoId(alunoId).stream()
                .map(MatriculaResponse::from)
                .toList();
    }

    public MatriculaResponse matricular(String alunoId, MatriculaRequest req) {
        Aluno aluno = obterAluno(alunoId);
        PeriodoMatricula periodo = periodoAbertoVigente();
        Semestre semestre = periodo.getSemestre();

        Disciplina disciplina = disciplinaRepository.findById(req.disciplinaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Disciplina não encontrada"));
        if (disciplina.getStatus() == StatusDisciplina.CANCELADA) {
            throw new RegraNegocioException("Disciplina cancelada");
        }

        // Duplicada (ativa) na mesma disciplina/semestre
        Optional<Matricula> existente = matriculaRepository
                .findByAlunoIdAndDisciplinaIdAndSemestreIdAndStatus(
                        alunoId, disciplina.getId(), semestre.getId(), StatusMatricula.ATIVA);
        if (existente.isPresent()) {
            throw new ConflitoException("Você já está matriculado nesta disciplina");
        }

        // Limite por tipo no semestre
        long doTipo = matriculaRepository.countByAlunoIdAndSemestreIdAndTipoAndStatus(
                alunoId, semestre.getId(), req.tipo(), StatusMatricula.ATIVA);
        if (req.tipo() == TipoMatricula.OBRIGATORIA && doTipo >= MAX_OBRIGATORIAS) {
            throw new RegraNegocioException("Limite de " + MAX_OBRIGATORIAS + " disciplinas obrigatórias atingido");
        }
        if (req.tipo() == TipoMatricula.OPTATIVA && doTipo >= MAX_OPTATIVAS) {
            throw new RegraNegocioException("Limite de " + MAX_OPTATIVAS + " disciplinas optativas atingido");
        }

        // Capacidade da disciplina (bloqueia em vagasMaximas ativas)
        long inscritos = inscritosAtivos(disciplina.getId());
        if (inscritos >= disciplina.getVagasMaximas()) {
            throw new RegraNegocioException("Disciplina lotada; inscrições encerradas");
        }

        Matricula m = new Matricula();
        m.setAluno(aluno);
        m.setDisciplina(disciplina);
        m.setSemestre(semestre);
        m.setTipo(req.tipo());
        m.setStatus(StatusMatricula.ATIVA);
        m.setData(new Date());
        try {
            m = matriculaRepository.save(m);
        } catch (DuplicateKeyException ex) {
            // Corrida: índice único parcial (aluno+disciplina+semestre, status ATIVA) barrou a segunda gravação.
            throw new ConflitoException("Você já está matriculado nesta disciplina");
        }

        notificacaoCobranca.notificar(aluno, semestre);
        return MatriculaResponse.from(m);
    }

    public void cancelar(String alunoId, String matriculaId) {
        obterAluno(alunoId);
        Matricula m = matriculaRepository.findById(matriculaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Matrícula não encontrada"));
        if (m.getAluno() == null || !alunoId.equals(m.getAluno().getId())) {
            throw new RegraNegocioException("Você só pode cancelar suas próprias matrículas");
        }
        if (m.getStatus() == StatusMatricula.CANCELADA) {
            throw new RegraNegocioException("Matrícula já cancelada");
        }
        // Só com período aberto do semestre da matrícula
        periodoAbertoDoSemestre(m.getSemestre() != null ? m.getSemestre().getId() : null);
        m.setStatus(StatusMatricula.CANCELADA);
        matriculaRepository.save(m);
    }

    private long inscritosAtivos(String disciplinaId) {
        return matriculaRepository.countByDisciplinaIdAndStatus(disciplinaId, StatusMatricula.ATIVA);
    }

    /** Período atualmente aberto (aberto=true e agora entre inicio e fim). */
    private PeriodoMatricula periodoAbertoVigente() {
        Date agora = new Date();
        return periodoRepository.findAll().stream()
                .filter(PeriodoMatricula::isAberto)
                .filter(p -> p.getInicio() != null && p.getFim() != null)
                .filter(p -> !agora.before(p.getInicio()) && !agora.after(p.getFim()))
                .findFirst()
                .orElseThrow(() -> new RegraNegocioException("Não há período de matrículas aberto"));
    }

    private void periodoAbertoDoSemestre(String semestreId) {
        Date agora = new Date();
        boolean aberto = periodoRepository.findAll().stream()
                .filter(PeriodoMatricula::isAberto)
                .filter(p -> p.getSemestre() != null && p.getSemestre().getId().equals(semestreId))
                .anyMatch(p -> p.getInicio() != null && p.getFim() != null
                        && !agora.before(p.getInicio()) && !agora.after(p.getFim()));
        if (!aberto) {
            throw new RegraNegocioException("Não há período de matrículas aberto");
        }
    }

    private Semestre semestreVigente() {
        return periodoAbertoVigente().getSemestre();
    }

    /** Garante que o id do token corresponde a um Aluno (coleção usuarios é compartilhada). */
    private Aluno obterAluno(String alunoId) {
        return alunoRepository.findById(alunoId)
                .filter(a -> a.getPerfil() == Perfil.ALUNO)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aluno não encontrado"));
    }
}
