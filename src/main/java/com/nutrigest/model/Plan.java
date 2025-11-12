package com.nutrigest.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Plan {
    private Integer id;
    private String nombre;
    private String descripcion;
    private String tipo;
    private Integer creadoPor;           // Usuario que creó el plan
    private LocalDateTime fechaCreacion;
    private String notas;
    private List<PlanItem> items = new ArrayList<>();

    public Plan() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public Integer getCreadoPor() { return creadoPor; }
    public void setCreadoPor(Integer creadoPor) { this.creadoPor = creadoPor; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        if (fechaCreacion == null) this.fechaCreacion = LocalDateTime.now();
        else this.fechaCreacion = fechaCreacion;
    }

    public String getNotas() { return notas; }
    public void setNotas(String notas) { this.notas = notas; }

    public List<PlanItem> getItems() { return items; }
    public void setItems(List<PlanItem> items) { this.items = items; }

    // Helper para agregar items
    public void addItem(PlanItem item) {
        if (items == null) items = new ArrayList<>();
        items.add(item);
    }
}
