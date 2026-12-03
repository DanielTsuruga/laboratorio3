package br.pucminas.matriculas.controller;

import br.pucminas.matriculas.dto.AlunoRequest;
import br.pucminas.matriculas.dto.AlunoResponse;
import br.pucminas.matriculas.service.AlunoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** CRUD de alunos pela secretaria (sob /api/secretaria para respeitar a regra de perfil). */
@RestController
@RequestMapping("/api/secretaria/alunos")
public class AlunoController {

    private final AlunoService service;

    public AlunoController(AlunoService service) {
        this.service = service;
    }

    @GetMapping
    public List<AlunoResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public AlunoResponse buscar(@PathVariable String id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AlunoResponse criar(@Valid @RequestBody AlunoRequest req) {
        return service.criar(req);
    }

    @PutMapping("/{id}")
    public AlunoResponse atualizar(@PathVariable String id, @Valid @RequestBody AlunoRequest req) {
        return service.atualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable String id) {
        service.excluir(id);
    }
}
