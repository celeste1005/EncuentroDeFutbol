package com.example.EncuentrosDeFutbol;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/encuentros")
public class EncuentroController {
    private final EncuentroService service;

    public EncuentroController(EncuentroService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Encuentro> crear(@Valid @RequestBody EncuentroRequest request) {
        Encuentro creado = service.crear(request);
        return ResponseEntity.created(URI.create("/encuentros/" + creado.getId())).body(creado);
    }

    @GetMapping
    public List<Encuentro> listar(@RequestParam(required = false) LocalDate fecha,
                                  @RequestParam(required = false) EstadoEncuentro estado) {
        return service.listar(fecha, estado);
    }

    @GetMapping("/{id}")
    public Encuentro buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping("/{id}/finalizar")
    public Encuentro finalizar(@PathVariable Long id) {
        return service.finalizar(id);
    }
}
