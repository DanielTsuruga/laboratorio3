package br.pucminas.matriculas.controller;

import br.pucminas.matriculas.dto.DisciplinaRequest;
import br.pucminas.matriculas.dto.DisciplinaResponse;
import br.pucminas.matriculas.service.DisciplinaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/secretaria/disciplinas")
public class DisciplinaController {

    private final DisciplinaService service;

    public DisciplinaController(DisciplinaService service) {
        this.service = service;
    }

    @GetMapping
    public List<DisciplinaResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public DisciplinaResponse buscar(@PathVariable String id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DisciplinaResponse criar(@Valid @RequestBody DisciplinaRequest req) {
        return service.criar(req);
    }

    @PutMapping("/{id}")
    public DisciplinaResponse atualizar(@PathVariable String id, @Valid @RequestBody DisciplinaRequest req) {
        return service.atualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable String id) {
        service.excluir(id);
    }
}
