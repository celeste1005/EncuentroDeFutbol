package com.example.EncuentrosDeFutbol;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EncuentroService {
    private final EncuentroRepository repository;
    private final RestClient restClient;
    private final String equiposServiceUrl;

    public EncuentroService(EncuentroRepository repository,
                            @org.springframework.cloud.client.loadbalancer.LoadBalanced RestClient.Builder restClientBuilder,
                            @Value("${equipos.service.url}") String equiposServiceUrl) {
        this.repository = repository;
        this.restClient = restClientBuilder.build();
        this.equiposServiceUrl = equiposServiceUrl;
    }

    @Transactional
    public Encuentro crear(EncuentroRequest request) {
        if (request.equipoLocalId().equals(request.equipoVisitanteId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Un equipo no puede jugar contra sí mismo");
        }
        validarEquipo(request.equipoLocalId());
        validarEquipo(request.equipoVisitanteId());
        return repository.save(new Encuentro(request.fechaHora(), request.equipoLocalId(), request.equipoVisitanteId()));
    }

    private void validarEquipo(Long id) {
        try {
            EquipoResumen equipo = restClient.get().uri(equiposServiceUrl + "/equipos/{id}", id)
                    .retrieve().body(EquipoResumen.class);
            if (equipo == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se encontró el equipo " + id);
            }
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() == 404) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se encontró el equipo " + id);
            }
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "No se pudo validar el equipo " + id);
        } catch (ResourceAccessException exception) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "El servicio de equipos no está disponible");
        }
    }

    @Transactional(readOnly = true)
    public List<Encuentro> listar(LocalDate fecha, EstadoEncuentro estado) {
        return repository.findAll().stream()
                .filter(encuentro -> fecha == null || encuentro.getFechaHora().toLocalDate().equals(fecha))
                .filter(encuentro -> estado == null || encuentro.getEstado() == estado)
                .sorted((a, b) -> a.getFechaHora().compareTo(b.getFechaHora()))
                .toList();
    }

    @Transactional(readOnly = true)
    public Encuentro buscar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Encuentro no encontrado"));
    }

    @Transactional
    public Encuentro finalizar(Long id) {
        Encuentro encuentro = buscar(id);
        encuentro.setEstado(EstadoEncuentro.FINALIZADO);
        return repository.save(encuentro);
    }
}
