package com.nutrigest.dao;

import com.nutrigest.model.Turno;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TurnoDAO {
    Turno create(Turno t) throws Exception;
    Optional<Turno> findById(int id) throws Exception;
    List<Turno> findByProfesionalAndFecha(Integer profesionalId, LocalDateTime fechaInicio, LocalDateTime fechaFin) throws Exception;
    List<Turno> findAll() throws Exception; // <-- AGREGAR ESTE MÉTODO
    void update(Turno t) throws Exception;
    void delete(int id) throws Exception;
    
}
