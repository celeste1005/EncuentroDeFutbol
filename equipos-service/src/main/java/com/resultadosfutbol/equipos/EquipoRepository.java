package com.resultadosfutbol.equipos;

import org.springframework.data.jpa.repository.JpaRepository;

public interface EquipoRepository extends JpaRepository<Equipo, Long> {
    boolean existsByNombreIgnoreCaseAndPaisIgnoreCase(String nombre, String pais);
}
