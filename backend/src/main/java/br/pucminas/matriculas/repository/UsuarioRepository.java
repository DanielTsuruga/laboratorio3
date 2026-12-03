package br.pucminas.matriculas.repository;

import br.pucminas.matriculas.model.Usuario;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

/** Acesso à coleção de usuários (todos os perfis) para autenticação. */
public interface UsuarioRepository extends MongoRepository<Usuario, String> {

    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);
}
