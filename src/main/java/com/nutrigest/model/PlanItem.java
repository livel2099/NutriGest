package com.nutrigest.model;

public class PlanItem {
    private Integer id;
    private Integer planId;
    private int semana;        // 1,2,3...
    private int dia;           // 1=Lunes ... 7=Domingo
    private String desayuno;
    private String colacionManana;
    private String almuerzo;
    private String colacionTarde;
    private String merienda;
    private String cena;
    private Integer caloriasEstimadas;

    public PlanItem() {}

    // Getters y Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getPlanId() { return planId; }
    public void setPlanId(Integer planId) { this.planId = planId; }

    public int getSemana() { return semana; }
    public void setSemana(int semana) { this.semana = semana; }

    public int getDia() { return dia; }
    public void setDia(int dia) { this.dia = dia; }

    public String getDesayuno() { return desayuno; }
    public void setDesayuno(String desayuno) { this.desayuno = desayuno; }

    public String getColacionManana() { return colacionManana; }
    public void setColacionManana(String colacionManana) { this.colacionManana = colacionManana; }

    public String getAlmuerzo() { return almuerzo; }
    public void setAlmuerzo(String almuerzo) { this.almuerzo = almuerzo; }

    public String getColacionTarde() { return colacionTarde; }
    public void setColacionTarde(String colacionTarde) { this.colacionTarde = colacionTarde; }

    public String getMerienda() { return merienda; }
    public void setMerienda(String merienda) { this.merienda = merienda; }

    public String getCena() { return cena; }
    public void setCena(String cena) { this.cena = cena; }

    public Integer getCaloriasEstimadas() { return caloriasEstimadas; }
    public void setCaloriasEstimadas(Integer caloriasEstimadas) { this.caloriasEstimadas = caloriasEstimadas; }
}

