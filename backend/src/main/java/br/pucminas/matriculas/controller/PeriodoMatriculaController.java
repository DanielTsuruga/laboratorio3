package br.pucminas.matriculas.controller;

import br.pucminas.matriculas.dto.EncerramentoResponse;
import br.pucminas.matriculas.dto.PeriodoMatriculaRequest;
import br.pucminas.matriculas.dto.PeriodoMatriculaResponse;
import br.pucminas.matriculas.service.PeriodoMatriculaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/secretaria/periodos")
public class PeriodoMatriculaController {

    private final PeriodoMatriculaService service;

    public PeriodoMatriculaController(PeriodoMatriculaService service) {
        this.service = service;
    }

    @GetMapping
    public List<PeriodoMatriculaResponse> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public PeriodoMatriculaResponse buscar(@PathVariable String id) {
        return service.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PeriodoMatriculaResponse criar(@Valid @RequestBody PeriodoMatriculaRequest req) {
        return service.criar(req);
    }

    @PutMapping("/{id}")
    public PeriodoMatriculaResponse atualizar(@PathVariable String id, @Valid @RequestBody PeriodoMatriculaRequest req) {
        return service.atualizar(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable String id) {
        service.excluir(id);
    }

    @PostMapping("/{id}/encerrar")
    public EncerramentoResponse encerrar(@PathVariable String id) {
        return service.encerrar(id);
    }
}
