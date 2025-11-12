package com.nutrigest.model;

import java.time.LocalDateTime;

public class Turno {
    private Integer id;
    private Integer pacienteId;
    private Integer profesionalId;
    private LocalDateTime fechaHora;
    private Integer duracionMin = 30;
    private Estado estado = Estado.AGENDADO;

    public enum Estado { AGENDADO, CANCELADO, ASISTIDO }

    public Turno() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getPacienteId() { return pacienteId; }
    public void setPacienteId(Integer pacienteId) { this.pacienteId = pacienteId; }
    public Integer getProfesionalId() { return profesionalId; }
    public void setProfesionalId(Integer profesionalId) { this.profesionalId = profesionalId; }
    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }
    public Integer getDuracionMin() { return duracionMin; }
    public void setDuracionMin(Integer duracionMin) { this.duracionMin = duracionMin; }
    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }
}
