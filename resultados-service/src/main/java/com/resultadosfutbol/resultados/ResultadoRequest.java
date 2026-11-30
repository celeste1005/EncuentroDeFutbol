package com.resultadosfutbol.resultados;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ResultadoRequest(
        @NotNull @Min(0) Integer golesLocal,
        @NotNull @Min(0) Integer golesVisitante) {
}
