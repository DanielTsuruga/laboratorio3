package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.AlunoRequest;
import br.pucminas.matriculas.dto.AlunoResponse;
import br.pucminas.matriculas.enums.Perfil;
import br.pucminas.matriculas.exception.ConflitoException;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;
import br.pucminas.matriculas.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlunoService {

    private final AlunoRepository alunoRepository;
    private final UsuarioRepository usuarioRepository;
    private final MatriculaRepository matriculaRepository;
    private final CursoService cursoService;
    private final PasswordEncoder passwordEncoder;

    public AlunoService(AlunoRepository alunoRepository,
                        UsuarioRepository usuarioRepository,
                        MatriculaRepository matriculaRepository,
                        CursoService cursoService,
                        PasswordEncoder passwordEncoder) {
        this.alunoRepository = alunoRepository;
        this.usuarioRepository = usuarioRepository;
        this.matriculaRepository = matriculaRepository;
        this.cursoService = cursoService;
        this.passwordEncoder = passwordEncoder;
    }

    public List<AlunoResponse> listar() {
        // A coleção "usuarios" é compartilhada; filtra pelo perfil ALUNO.
        return alunoRepository.findAll().stream()
                .filter(a -> a.getPerfil() == Perfil.ALUNO)
                .map(AlunoResponse::from)
                .toList();
    }

    public AlunoResponse buscar(String id) {
        return AlunoResponse.from(obter(id));
    }

    public AlunoResponse criar(AlunoRequest req) {
        if (req.senha() == null || req.senha().isBlank()) {
            throw new RegraNegocioException("Senha inicial é obrigatória");
        }
        if (usuarioRepository.existsByEmail(req.email())) {
            throw new ConflitoException("E-mail já cadastrado");
        }
        Aluno a = new Aluno();
        a.setNome(req.nome());
        a.setEmail(req.email());
        a.setMatriculaNumero(req.matriculaNumero());
        a.setSenhaHash(passwordEncoder.encode(req.senha()));
        aplicarCurso(a, req);
        return AlunoResponse.from(alunoRepository.save(a));
    }

    public AlunoResponse atualizar(String id, AlunoRequest req) {
        Aluno a = obter(id);
        if (!a.getEmail().equals(req.email()) && usuarioRepository.existsByEmail(req.email())) {
            throw new ConflitoException("E-mail já cadastrado");
        }
        a.setNome(req.nome());
        a.setEmail(req.email());
        a.setMatriculaNumero(req.matriculaNumero());
        if (req.senha() != null && !req.senha().isBlank()) {
            a.setSenhaHash(passwordEncoder.encode(req.senha()));
        }
        aplicarCurso(a, req);
        return AlunoResponse.from(alunoRepository.save(a));
    }

    public void excluir(String id) {
        Aluno a = obter(id);
        boolean temMatriculas = matriculaRepository.findAll().stream()
                .anyMatch(m -> m.getAluno() != null && id.equals(m.getAluno().getId()));
        if (temMatriculas) {
            throw new ConflitoException("Aluno possui matrículas vinculadas");
        }
        alunoRepository.delete(a);
    }

    private void aplicarCurso(Aluno a, AlunoRequest req) {
        if (req.cursoId() != null && !req.cursoId().isBlank()) {
            a.setCurso(cursoService.obter(req.cursoId()));
        } else {
            a.setCurso(null);
        }
    }

    public Aluno obter(String id) {
        return alunoRepository.findById(id)
                .filter(a -> a.getPerfil() == Perfil.ALUNO)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aluno não encontrado"));
    }
}
