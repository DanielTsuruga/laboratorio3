package br.pucminas.matriculas.controller;

import br.pucminas.matriculas.dto.DisciplinaDisponivelResponse;
import br.pucminas.matriculas.dto.MatriculaRequest;
import br.pucminas.matriculas.dto.MatriculaResponse;
import br.pucminas.matriculas.service.MatriculaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Área do aluno: disciplinas disponíveis e gestão das próprias matrículas. */
@RestController
@RequestMapping("/api/aluno")
public class MatriculaAlunoController {

    private final MatriculaService service;

    public MatriculaAlunoController(MatriculaService service) {
        this.service = service;
    }

    @GetMapping("/disciplinas")
    public List<DisciplinaDisponivelResponse> disponiveis() {
        return service.disciplinasDisponiveis();
    }

    @GetMapping("/matriculas")
    public List<MatriculaResponse> minhas(Authentication auth) {
        return service.minhasMatriculas((String) auth.getPrincipal());
    }

    @PostMapping("/matriculas")
    @ResponseStatus(HttpStatus.CREATED)
    public MatriculaResponse matricular(Authentication auth, @Valid @RequestBody MatriculaRequest req) {
        return service.matricular((String) auth.getPrincipal(), req);
    }

    @DeleteMapping("/matriculas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelar(Authentication auth, @PathVariable String id) {
        service.cancelar((String) auth.getPrincipal(), id);
    }
}
