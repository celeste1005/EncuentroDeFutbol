package com.example.EncuentrosDeFutbol;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "encuentros")
public class Encuentro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fecha_hora", nullable = false)
    private LocalDateTime fechaHora;

    @Column(name = "equipo_local_id", nullable = false)
    private Long equipoLocalId;

    @Column(name = "equipo_visitante_id", nullable = false)
    private Long equipoVisitanteId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoEncuentro estado;

    protected Encuentro() {
    }

    public Encuentro(LocalDateTime fechaHora, Long equipoLocalId, Long equipoVisitanteId) {
        this.fechaHora = fechaHora;
        this.equipoLocalId = equipoLocalId;
        this.equipoVisitanteId = equipoVisitanteId;
        this.estado = EstadoEncuentro.PROGRAMADO;
    }

    public Long getId() { return id; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public Long getEquipoLocalId() { return equipoLocalId; }
    public Long getEquipoVisitanteId() { return equipoVisitanteId; }
    public EstadoEncuentro getEstado() { return estado; }
    public void setEstado(EstadoEncuentro estado) { this.estado = estado; }
}
