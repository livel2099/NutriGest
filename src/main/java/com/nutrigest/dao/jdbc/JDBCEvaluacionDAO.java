package com.nutrigest.dao.jdbc;

import com.nutrigest.dao.EvaluacionDAO;
import com.nutrigest.model.Evaluacion;
import com.nutrigest.util.DBConfig;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JDBCEvaluacionDAO implements EvaluacionDAO {
    private final DataSource ds = DBConfig.getDataSource();

    @Override
    public Evaluacion create(Evaluacion e) throws Exception {
        String sql = "INSERT INTO evaluacion (paciente_id, fecha, peso_kg, talla_m, imc, categoria_imc, circunferencia_cintura, circunferencia_cadera, observaciones) VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, e.getPacienteId());
            ps.setTimestamp(2, Timestamp.valueOf(e.getFecha()));
            ps.setDouble(3, e.getPesoKg());
            ps.setDouble(4, e.getTallaM());
            ps.setDouble(5, e.getImc());
            ps.setString(6, e.getCategoriaImc());
            if (e.getCircunferenciaCintura() == null) ps.setNull(7, Types.DECIMAL); else ps.setDouble(7, e.getCircunferenciaCintura());
            if (e.getCircunferenciaCadera() == null) ps.setNull(8, Types.DECIMAL); else ps.setDouble(8, e.getCircunferenciaCadera());
            ps.setString(9, e.getObservaciones());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) { if (rs.next()) e.setId(rs.getInt(1)); }
            return e;
        }
    }

    @Override
    public Optional<Evaluacion> findById(int id) throws Exception {
        String sql = "SELECT * FROM evaluacion WHERE id = ?";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) return map(rs); }
        }
        return Optional.empty();
    }

    @Override
    public List<Evaluacion> findByPacienteId(int pacienteId) throws Exception {
        String sql = "SELECT * FROM evaluacion WHERE paciente_id = ? ORDER BY fecha DESC";
        List<Evaluacion> list = new ArrayList<>();
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, pacienteId);
            try (ResultSet rs = ps.executeQuery()) { while (rs.next()) list.add(map(rs).get()); }
        }
        return list;
    }

    @Override
    public void delete(int id) throws Exception {
        String sql = "DELETE FROM evaluacion WHERE id = ?";
        try (Connection c = ds.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) { ps.setInt(1, id); ps.executeUpdate(); }
    }

    private Optional<Evaluacion> map(ResultSet rs) throws SQLException {
        Evaluacion e = new Evaluacion();
        e.setId(rs.getInt("id"));
        e.setPacienteId(rs.getInt("paciente_id"));
        Timestamp t = rs.getTimestamp("fecha"); if (t != null) e.setFecha(t.toLocalDateTime());
        e.setPesoKg(rs.getDouble("peso_kg"));
        e.setTallaM(rs.getDouble("talla_m"));
        e.setImc(rs.getDouble("imc"));
        e.setCategoriaImc(rs.getString("categoria_imc"));
        double c1 = rs.getDouble("circunferencia_cintura"); if (!rs.wasNull()) e.setCircunferenciaCintura(c1);
        double c2 = rs.getDouble("circunferencia_cadera"); if (!rs.wasNull()) e.setCircunferenciaCadera(c2);
        e.setObservaciones(rs.getString("observaciones"));
        return Optional.of(e);
    }
}
