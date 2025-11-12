package com.nutrigest.service;

public class EvaluacionServiceTest {

    public static double calculateIMC(double pesoKg, double alturaM) {
        if (alturaM <= 0) throw new IllegalArgumentException("Altura debe ser > 0");
        return pesoKg / (alturaM * alturaM);
    }

    public static String categoriaIMC(double imc) {
        if (imc < 18.5) return "Bajo peso";
        else if (imc < 25) return "Normal";
        else if (imc < 30) return "Sobrepeso";
        else return "Obesidad";
    }
}
