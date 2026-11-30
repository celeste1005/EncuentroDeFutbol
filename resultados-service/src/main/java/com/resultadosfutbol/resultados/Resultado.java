package com.resultadosfutbol.resultados;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "resultados", uniqueConstraints = @UniqueConstraint(name = "uk_resultados_encuentro", columnNames = "encuentro_id"))
public class Resultado {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "encuentro_id", nullable = false)
    private Long encuentroId;

    @Column(name = "goles_local", nullable = false)
    private Integer golesLocal;

    @Column(name = "goles_visitante", nullable = false)
    private Integer golesVisitante;

    @Column(name = "actualizado_en", nullable = false)
    private LocalDateTime actualizadoEn;

    protected Resultado() {
    }

    public Resultado(Long encuentroId) {
        this.encuentroId = encuentroId;
    }

    public void actualizar(int golesLocal, int golesVisitante) {
        this.golesLocal = golesLocal;
        this.golesVisitante = golesVisitante;
        this.actualizadoEn = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Long getEncuentroId() { return encuentroId; }
    public Integer getGolesLocal() { return golesLocal; }
    public Integer getGolesVisitante() { return golesVisitante; }
    public LocalDateTime getActualizadoEn() { return actualizadoEn; }
}
