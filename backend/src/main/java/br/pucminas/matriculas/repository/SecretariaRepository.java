package br.pucminas.matriculas.repository;

import br.pucminas.matriculas.model.Secretaria;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface SecretariaRepository extends MongoRepository<Secretaria, String> {
}
