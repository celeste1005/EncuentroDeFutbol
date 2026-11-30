package com.resultadosfutbol.equipos;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/equipos")
public class EquipoController {
    private final EquipoService service;

    public EquipoController(EquipoService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Equipo> crear(@Valid @RequestBody EquipoRequest request) {
        Equipo creado = service.crear(request);
        return ResponseEntity.created(URI.create("/equipos/" + creado.getId())).body(creado);
    }

    @GetMapping
    public List<Equipo> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Equipo buscar(@PathVariable Long id) {
        return service.buscar(id);
    }
}
