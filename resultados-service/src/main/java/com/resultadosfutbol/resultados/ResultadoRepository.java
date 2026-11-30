package com.resultadosfutbol.resultados;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ResultadoRepository extends JpaRepository<Resultado, Long> {
    Optional<Resultado> findByEncuentroId(Long encuentroId);
}
