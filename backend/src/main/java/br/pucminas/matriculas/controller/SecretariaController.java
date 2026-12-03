package br.pucminas.matriculas.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Área restrita ao perfil SECRETARIA (as operações serão implementadas nas próximas etapas). */
@RestController
@RequestMapping("/api/secretaria")
public class SecretariaController {

    @GetMapping("/ping")
    public Map<String, String> ping() {
        return Map.of("area", "secretaria", "status", "ok");
    }
}
