package com.nutrigest.dao;

import com.nutrigest.model.Paciente;
import java.util.List;
import java.util.Optional;

public interface PacienteDAO {
    Paciente create(Paciente p) throws Exception;
    Optional<Paciente> findById(int id) throws Exception;
    Optional<Paciente> findByDocumento(String documento) throws Exception;
    List<Paciente> findAll() throws Exception;
    List<Paciente> searchByNombre(String term) throws Exception;
    void update(Paciente p) throws Exception;
    void delete(int id) throws Exception;
    void softDelete(int id) throws Exception;
}
