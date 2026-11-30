package com.resultadosfutbol.resultados;

import java.time.LocalDateTime;

public record EncuentroResumen(Long id, LocalDateTime fechaHora, Long equipoLocalId,
                               Long equipoVisitanteId, String estado) {
}
