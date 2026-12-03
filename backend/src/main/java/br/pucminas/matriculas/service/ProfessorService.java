package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.ProfessorRequest;
import br.pucminas.matriculas.dto.ProfessorResponse;
import br.pucminas.matriculas.enums.Perfil;
import br.pucminas.matriculas.exception.ConflitoException;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.ProfessorRepository;
import br.pucminas.matriculas.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProfessorService {

    private final ProfessorRepository professorRepository;
    private final UsuarioRepository usuarioRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final PasswordEncoder passwordEncoder;

    public ProfessorService(ProfessorRepository professorRepository,
                            UsuarioRepository usuarioRepository,
                            DisciplinaRepository disciplinaRepository,
                            PasswordEncoder passwordEncoder) {
        this.professorRepository = professorRepository;
        this.usuarioRepository = usuarioRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<ProfessorResponse> listar() {
        // A coleção "usuarios" é compartilhada; filtra pelo perfil PROFESSOR.
        return professorRepository.findAll().stream()
                .filter(p -> p.getPerfil() == Perfil.PROFESSOR)
                .map(ProfessorResponse::from)
                .toList();
    }

    public ProfessorResponse buscar(String id) {
        return ProfessorResponse.from(obter(id));
    }

    public ProfessorResponse criar(ProfessorRequest req) {
        if (req.senha() == null || req.senha().isBlank()) {
            throw new RegraNegocioException("Senha inicial é obrigatória");
        }
        if (usuarioRepository.existsByEmail(req.email())) {
            throw new ConflitoException("E-mail já cadastrado");
        }
        Professor p = new Professor();
        p.setNome(req.nome());
        p.setEmail(req.email());
        p.setSenhaHash(passwordEncoder.encode(req.senha()));
        return ProfessorResponse.from(professorRepository.save(p));
    }

    public ProfessorResponse atualizar(String id, ProfessorRequest req) {
        Professor p = obter(id);
        if (!p.getEmail().equals(req.email()) && usuarioRepository.existsByEmail(req.email())) {
            throw new ConflitoException("E-mail já cadastrado");
        }
        p.setNome(req.nome());
        p.setEmail(req.email());
        if (req.senha() != null && !req.senha().isBlank()) {
            p.setSenhaHash(passwordEncoder.encode(req.senha()));
        }
        return ProfessorResponse.from(professorRepository.save(p));
    }

    public void excluir(String id) {
        Professor p = obter(id);
        boolean temDisciplinas = disciplinaRepository.findAll().stream()
                .anyMatch(d -> d.getProfessor() != null && id.equals(d.getProfessor().getId()));
        if (temDisciplinas) {
            throw new ConflitoException("Professor está vinculado a disciplinas");
        }
        professorRepository.delete(p);
    }

    public Professor obter(String id) {
        return professorRepository.findById(id)
                .filter(p -> p.getPerfil() == Perfil.PROFESSOR)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Professor não encontrado"));
    }
}
