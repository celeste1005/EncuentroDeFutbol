package com.resultadosfutbol.equipos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EquipoRequest(
        @NotBlank @Size(max = 100) String nombre,
        @NotBlank @Size(max = 80) String pais) {
}
