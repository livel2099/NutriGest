package com.nutrigest.dao.jdbc;

import com.nutrigest.dao.TurnoDAO;
import com.nutrigest.model.Turno;
import com.nutrigest.util.DBConfig;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JDBCTurnoDAO implements TurnoDAO {

    @Override
    public Turno create(Turno t) throws Exception {
        String sql = "INSERT INTO turno (paciente_id, profesional_id, fecha_hora, duracion_min, estado) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = DBConfig.getDataSource().getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, t.getPacienteId());
            ps.setInt(2, t.getProfesionalId());
            ps.setTimestamp(3, Timestamp.valueOf(t.getFechaHora()));
            ps.setInt(4, t.getDuracionMin() != null ? t.getDuracionMin() : 30);
            ps.setString(5, t.getEstado().name());

            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                t.setId(rs.getInt(1));
            }
            return t;
        }
    }

    @Override
    public Optional<Turno> findById(int id) throws Exception {
        String sql = "SELECT * FROM turno WHERE id = ?";
        try (Connection c = DBConfig.getDataSource().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of(mapTurno(rs));
            }
            return Optional.empty();
        }
    }

    @Override
    public List<Turno> findByProfesionalAndFecha(Integer profesionalId, LocalDateTime fechaInicio, LocalDateTime fechaFin) throws Exception {
        String sql = "SELECT * FROM turno WHERE profesional_id = ? AND fecha_hora BETWEEN ? AND ?";
        List<Turno> lista = new ArrayList<>();
        try (Connection c = DBConfig.getDataSource().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, profesionalId);
            ps.setTimestamp(2, Timestamp.valueOf(fechaInicio));
            ps.setTimestamp(3, Timestamp.valueOf(fechaFin));

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapTurno(rs));
            }
        }
        return lista;
    }

    @Override
    public List<Turno> findAll() throws Exception {
        String sql = "SELECT * FROM turno ORDER BY fecha_hora DESC";
        List<Turno> lista = new ArrayList<>();
        try (Connection c = DBConfig.getDataSource().getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapTurno(rs));
            }
        }
        return lista;
    }

    @Override
    public void update(Turno t) throws Exception {
        String sql = "UPDATE turno SET paciente_id=?, profesional_id=?, fecha_hora=?, duracion_min=?, estado=? WHERE id=?";
        try (Connection c = DBConfig.getDataSource().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, t.getPacienteId());
            ps.setInt(2, t.getProfesionalId());
            ps.setTimestamp(3, Timestamp.valueOf(t.getFechaHora()));
            ps.setInt(4, t.getDuracionMin());
            ps.setString(5, t.getEstado().name());
            ps.setInt(6, t.getId());

            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws Exception {
        String sql = "DELETE FROM turno WHERE id=?";
        try (Connection c = DBConfig.getDataSource().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // 🔹 Mapea un ResultSet a un objeto Turno
    private Turno mapTurno(ResultSet rs) throws SQLException {
        Turno t = new Turno();
        t.setId(rs.getInt("id"));
        t.setPacienteId(rs.getInt("paciente_id"));
        t.setProfesionalId(rs.getInt("profesional_id"));
        Timestamp ts = rs.getTimestamp("fecha_hora");
        if (ts != null) t.setFechaHora(ts.toLocalDateTime());
        t.setDuracionMin(rs.getInt("duracion_min"));
        t.setEstado(Turno.Estado.valueOf(rs.getString("estado")));
        return t;
    }
}
