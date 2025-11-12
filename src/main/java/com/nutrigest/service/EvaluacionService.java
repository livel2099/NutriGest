package com.nutrigest.service;

import com.nutrigest.dao.EvaluacionDAO;
import com.nutrigest.dao.jdbc.JDBCEvaluacionDAO;
import com.nutrigest.model.Evaluacion;

import java.util.List;

public class EvaluacionService {
    private final EvaluacionDAO evaluacionDAO = new JDBCEvaluacionDAO();

    public Evaluacion registrarEvaluacion(Evaluacion e) throws Exception {
        double imc = calculateIMC(e.getPesoKg(), e.getTallaM());
        e.setImc(round(imc,2));
        e.setCategoriaImc(categoriaIMC(imc));
        if (e.getFecha() == null) e.setFecha(java.time.LocalDateTime.now());
        return evaluacionDAO.create(e);
    }

    public List<Evaluacion> historialPaciente(int pacienteId) throws Exception { return evaluacionDAO.findByPacienteId(pacienteId); }

    public static double calculateIMC(double pesoKg, double tallaM) {
        if (tallaM <= 0) throw new IllegalArgumentException("talla_m debe ser > 0");
        return pesoKg / (tallaM * tallaM);
    }

    private static double round(double value, int places) {
        double scale = Math.pow(10, places);
        return Math.round(value * scale) / scale;
    }

    public static String categoriaIMC(double imc) {
        if (imc < 18.5) return "Bajo peso";
        if (imc < 25) return "Normal";
        if (imc < 30) return "Sobrepeso";
        return "Obesidad";
    }
}
