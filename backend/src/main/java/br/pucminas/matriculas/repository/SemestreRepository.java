package br.pucminas.matriculas.repository;

import br.pucminas.matriculas.model.Semestre;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface SemestreRepository extends MongoRepository<Semestre, String> {
}
