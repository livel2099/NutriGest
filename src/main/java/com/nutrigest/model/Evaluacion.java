package com.nutrigest.model;

import java.time.LocalDateTime;

public class Evaluacion {
    private Integer id;
    private Integer pacienteId;
    private LocalDateTime fecha;
    private double pesoKg;
    private double tallaM;
    private double imc;
    private String categoriaImc;
    private Double circunferenciaCintura;
    private Double circunferenciaCadera;
    private String observaciones;

    public Evaluacion() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getPacienteId() { return pacienteId; }
    public void setPacienteId(Integer pacienteId) { this.pacienteId = pacienteId; }
    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }
    public double getPesoKg() { return pesoKg; }
    public void setPesoKg(double pesoKg) { this.pesoKg = pesoKg; }
    public double getTallaM() { return tallaM; }
    public void setTallaM(double tallaM) { this.tallaM = tallaM; }
    public double getImc() { return imc; }
    public void setImc(double imc) { this.imc = imc; }
    public String getCategoriaImc() { return categoriaImc; }
    public void setCategoriaImc(String categoriaImc) { this.categoriaImc = categoriaImc; }
    public Double getCircunferenciaCintura() { return circunferenciaCintura; }
    public void setCircunferenciaCintura(Double circunferenciaCintura) { this.circunferenciaCintura = circunferenciaCintura; }
    public Double getCircunferenciaCadera() { return circunferenciaCadera; }
    public void setCircunferenciaCadera(Double circunferenciaCadera) { this.circunferenciaCadera = circunferenciaCadera; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
}
