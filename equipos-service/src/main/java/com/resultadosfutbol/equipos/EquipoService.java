package com.resultadosfutbol.equipos;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EquipoService {
    private final EquipoRepository repository;

    public EquipoService(EquipoRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Equipo crear(EquipoRequest request) {
        if (repository.existsByNombreIgnoreCaseAndPaisIgnoreCase(request.nombre().trim(), request.pais().trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese equipo ya está registrado en ese país");
        }
        return repository.save(new Equipo(request.nombre().trim(), request.pais().trim()));
    }

    @Transactional(readOnly = true)
    public List<Equipo> listar() {
        return repository.findAll().stream()
                .sorted((a, b) -> a.getNombre().compareToIgnoreCase(b.getNombre()))
                .toList();
    }

    @Transactional(readOnly = true)
    public Equipo buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipo no encontrado"));
    }
}
