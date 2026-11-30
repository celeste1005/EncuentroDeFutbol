package com.example.EncuentrosDeFutbol;

import java.time.LocalDateTime;

import jakarta.validation.constraints.NotNull;

public record EncuentroRequest(
        @NotNull LocalDateTime fechaHora,
        @NotNull Long equipoLocalId,
        @NotNull Long equipoVisitanteId) {
}
