package com.resultadosfutbol.resultados;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ResultadoService {
    private final ResultadoRepository repository;
    private final RestClient restClient;
    private final String encuentrosServiceUrl;

    public ResultadoService(ResultadoRepository repository, @LoadBalanced RestClient.Builder restClientBuilder,
                            @Value("${encuentros.service.url}") String encuentrosServiceUrl) {
        this.repository = repository;
        this.restClient = restClientBuilder.build();
        this.encuentrosServiceUrl = encuentrosServiceUrl;
    }

    public Resultado registrar(Long encuentroId, ResultadoRequest request) {
        validarEncuentro(encuentroId);
        Resultado resultado = repository.findByEncuentroId(encuentroId)
                .orElseGet(() -> new Resultado(encuentroId));
        resultado.actualizar(request.golesLocal(), request.golesVisitante());
        Resultado guardado = repository.save(resultado);
        try {
            restClient.post().uri(encuentrosServiceUrl + "/encuentros/{id}/finalizar", encuentroId)
                    .retrieve().toBodilessEntity();
        } catch (ResourceAccessException exception) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "El marcador se guardó, pero no se pudo actualizar el estado del encuentro");
        }
        return guardado;
    }

    private void validarEncuentro(Long id) {
        try {
            EncuentroResumen encuentro = restClient.get().uri(encuentrosServiceUrl + "/encuentros/{id}", id)
                    .retrieve().body(EncuentroResumen.class);
            if (encuentro == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se encontró el encuentro " + id);
            }
        } catch (RestClientResponseException exception) {
            if (exception.getStatusCode().value() == 404) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se encontró el encuentro " + id);
            }
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "No se pudo validar el encuentro");
        } catch (ResourceAccessException exception) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "El servicio de encuentros no está disponible");
        }
    }

    public List<Resultado> listar() {
        return repository.findAll().stream()
                .sorted((a, b) -> b.getActualizadoEn().compareTo(a.getActualizadoEn()))
                .toList();
    }

    public Resultado buscarPorEncuentro(Long encuentroId) {
        return repository.findByEncuentroId(encuentroId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Resultado no encontrado"));
    }
}
