package com.nutrigest.dao;

import com.nutrigest.model.Evaluacion;

import java.util.List;
import java.util.Optional;

public interface EvaluacionDAO {
    Evaluacion create(Evaluacion e) throws Exception;
    Optional<Evaluacion> findById(int id) throws Exception;
    List<Evaluacion> findByPacienteId(int pacienteId) throws Exception;
    void delete(int id) throws Exception;
}
