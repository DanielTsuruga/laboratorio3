package br.pucminas.matriculas.config;

import br.pucminas.matriculas.enums.Perfil;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.model.Secretaria;
import br.pucminas.matriculas.model.Usuario;
import br.pucminas.matriculas.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Cria usuários de desenvolvimento no startup, apenas se ainda não existirem. */
@Component
public class SeedUsuarios implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(SeedUsuarios.class);

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final String senhaSecretaria;
    private final String senhaProfessor;
    private final String senhaAluno;

    public SeedUsuarios(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            @Value("${seed.secretaria.senha:secretaria123}") String senhaSecretaria,
            @Value("${seed.professor.senha:professor123}") String senhaProfessor,
            @Value("${seed.aluno.senha:aluno123}") String senhaAluno) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.senhaSecretaria = senhaSecretaria;
        this.senhaProfessor = senhaProfessor;
        this.senhaAluno = senhaAluno;
    }

    @Override
    public void run(String... args) {
        criarSecretaria();
        criarProfessor();
        criarAluno();
    }

    private void criarSecretaria() {
        String email = "secretaria@teste.com";
        if (usuarioRepository.existsByEmail(email)) {
            return;
        }
        Secretaria s = new Secretaria();
        preencher(s, "Secretaria Teste", email, senhaSecretaria, Perfil.SECRETARIA);
        usuarioRepository.save(s);
        log.info("Seed: secretaria criada ({})", email);
    }

    private void criarProfessor() {
        String email = "professor@teste.com";
        if (usuarioRepository.existsByEmail(email)) {
            return;
        }
        Professor p = new Professor();
        preencher(p, "Professor Teste", email, senhaProfessor, Perfil.PROFESSOR);
        usuarioRepository.save(p);
        log.info("Seed: professor criado ({})", email);
    }

    private void criarAluno() {
        String email = "aluno@teste.com";
        if (usuarioRepository.existsByEmail(email)) {
            return;
        }
        Aluno a = new Aluno();
        a.setMatriculaNumero("2026000001");
        preencher(a, "Aluno Teste", email, senhaAluno, Perfil.ALUNO);
        usuarioRepository.save(a);
        log.info("Seed: aluno criado ({})", email);
    }

    private void preencher(Usuario u, String nome, String email, String senha, Perfil perfil) {
        u.setNome(nome);
        u.setEmail(email);
        u.setSenhaHash(passwordEncoder.encode(senha));
        u.setPerfil(perfil);
    }
}
