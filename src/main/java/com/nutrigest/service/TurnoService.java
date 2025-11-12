package com.nutrigest.service;

import com.nutrigest.dao.TurnoDAO;
import com.nutrigest.dao.jdbc.JDBCTurnoDAO;
import com.nutrigest.model.Turno;

import java.time.LocalDateTime;
import java.util.List;

public class TurnoService {
    private final TurnoDAO turnoDAO = new JDBCTurnoDAO();

    public Turno agendarTurno(Turno t) throws Exception { return turnoDAO.create(t); }
    public List<Turno> buscarTurnosProfesional(Integer profesionalId, LocalDateTime desde, LocalDateTime hasta) throws Exception { return turnoDAO.findByProfesionalAndFecha(profesionalId, desde, hasta); }
}
