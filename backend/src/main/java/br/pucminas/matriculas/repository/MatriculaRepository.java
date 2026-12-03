package br.pucminas.matriculas.repository;

import br.pucminas.matriculas.enums.StatusMatricula;
import br.pucminas.matriculas.enums.TipoMatricula;
import br.pucminas.matriculas.model.Matricula;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface MatriculaRepository extends MongoRepository<Matricula, String> {

    List<Matricula> findByAlunoId(String alunoId);

    List<Matricula> findByAlunoIdAndStatus(String alunoId, StatusMatricula status);

    List<Matricula> findByDisciplinaIdAndStatus(String disciplinaId, StatusMatricula status);

    long countByDisciplinaIdAndStatus(String disciplinaId, StatusMatricula status);

    long countByAlunoIdAndSemestreIdAndTipoAndStatus(
            String alunoId, String semestreId, TipoMatricula tipo, StatusMatricula status);

    Optional<Matricula> findByAlunoIdAndDisciplinaIdAndSemestreIdAndStatus(
            String alunoId, String disciplinaId, String semestreId, StatusMatricula status);
}
