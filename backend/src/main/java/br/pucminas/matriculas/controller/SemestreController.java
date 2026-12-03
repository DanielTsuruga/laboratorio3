package br.pucminas.matriculas.controller;

import br.pucminas.matriculas.dto.SemestreRequest;
import br.pucminas.matriculas.dto.SemestreResponse;
import br.pucminas.matriculas.service.SemestreService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/secretaria/semestres")
public class SemestreController {

    private final SemestreService service;

    public SemestreController(SemestreService service) {
        this.service = service;
    }

    @GetMapping
    public List<SemestreResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public SemestreResponse buscar(@PathVariable String id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SemestreResponse criar(@Valid @RequestBody SemestreRequest req) {
        return service.criar(req);
    }

    @PutMapping("/{id}")
    public SemestreResponse atualizar(@PathVariable String id, @Valid @RequestBody SemestreRequest req) {
        return service.atualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable String id) {
        service.excluir(id);
    }
}
