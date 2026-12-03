package br.pucminas.matriculas.controller;

import br.pucminas.matriculas.dto.AlunoMatriculadoResponse;
import br.pucminas.matriculas.dto.DisciplinaResponse;
import br.pucminas.matriculas.service.ProfessorConsultaService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Área do professor: consulta das próprias disciplinas e alunos matriculados. */
@RestController
@RequestMapping("/api/professor")
public class ProfessorConsultaController {

    private final ProfessorConsultaService service;

    public ProfessorConsultaController(ProfessorConsultaService service) {
        this.service = service;
    }

    @GetMapping("/disciplinas")
    public List<DisciplinaResponse> minhasDisciplinas(Authentication auth) {
        return service.minhasDisciplinas((String) auth.getPrincipal());
    }

    @GetMapping("/disciplinas/{id}/alunos")
    public List<AlunoMatriculadoResponse> alunos(Authentication auth, @PathVariable String id) {
        return service.alunosDaDisciplina((String) auth.getPrincipal(), id);
    }
}
