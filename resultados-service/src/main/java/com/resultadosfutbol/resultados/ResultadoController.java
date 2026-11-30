package com.resultadosfutbol.resultados;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/resultados")
public class ResultadoController {
    private final ResultadoService service;

    public ResultadoController(ResultadoService service) {
        this.service = service;
    }

    @PutMapping("/{encuentroId}")
    public ResponseEntity<Resultado> registrar(@PathVariable Long encuentroId,
                                               @Valid @RequestBody ResultadoRequest request) {
        return ResponseEntity.ok(service.registrar(encuentroId, request));
    }

    @GetMapping
    public List<Resultado> listar() {
        return service.listar();
    }

    @GetMapping("/{encuentroId}")
    public Resultado buscar(@PathVariable Long encuentroId) {
        return service.buscarPorEncuentro(encuentroId);
    }
}
