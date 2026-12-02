package br.pucminas.matriculas.repository;

import br.pucminas.matriculas.model.Professor;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ProfessorRepository extends MongoRepository<Professor, String> {
}
