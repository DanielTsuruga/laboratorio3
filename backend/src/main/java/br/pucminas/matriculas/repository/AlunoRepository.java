package br.pucminas.matriculas.repository;

import br.pucminas.matriculas.model.Aluno;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AlunoRepository extends MongoRepository<Aluno, String> {
}
