package br.pucminas.matriculas.repository;

import br.pucminas.matriculas.model.Matricula;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface MatriculaRepository extends MongoRepository<Matricula, String> {
}
