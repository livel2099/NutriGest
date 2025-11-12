package com.nutrigest.model;

import java.time.LocalDate;

public class PacientePlan {
    private Integer id;
    private Integer pacienteId;
    private Integer planId;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private Estado estado;

    public enum Estado { ACTIVO, FINALIZADO, SUSPENDIDO }

    public PacientePlan() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getPacienteId() { return pacienteId; }
    public void setPacienteId(Integer pacienteId) { this.pacienteId = pacienteId; }
    public Integer getPlanId() { return planId; }
    public void setPlanId(Integer planId) { this.planId = planId; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDate fechaInicio) { this.fechaInicio = fechaInicio; }
    public LocalDate getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDate fechaFin) { this.fechaFin = fechaFin; }
    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }
}
