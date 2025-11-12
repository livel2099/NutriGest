package com.nutrigest.dao.jdbc;

import com.nutrigest.dao.PacienteDAO;
import com.nutrigest.model.Paciente;
import com.nutrigest.util.DBConfig;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JDBCPacienteDAO implements PacienteDAO {

    @Override
    public Paciente create(Paciente p) throws Exception {
        String sql = """
            INSERT INTO paciente (documento, nombre, apellido, fecha_nacimiento, sexo, contacto, email, direccion, antecedentes, alergias, activo)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;
        try (Connection c = DBConfig.getDataSource().getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, p.getDocumento());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getApellido());
            if (p.getFechaNacimiento() != null)
                ps.setDate(4, Date.valueOf(p.getFechaNacimiento()));
            else
                ps.setNull(4, Types.DATE);
            ps.setString(5, p.getSexo() != null ? p.getSexo().name() : "O");
            ps.setString(6, p.getContacto());
            ps.setString(7, p.getEmail());
            ps.setString(8, p.getDireccion());
            ps.setString(9, p.getAntecedentes());
            ps.setString(10, p.getAlergias());
            ps.setBoolean(11, p.getActivo() != null ? p.getActivo() : true);

            ps.executeUpdate();

            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) {
                p.setId(rs.getInt(1));
            }
            return p;
        }
    }

    @Override
    public Optional<Paciente> findById(int id) throws Exception {
        String sql = "SELECT * FROM paciente WHERE id = ?";
        try (Connection c = DBConfig.getDataSource().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapPaciente(rs));
            return Optional.empty();
        }
    }

    @Override
    public Optional<Paciente> findByDocumento(String documento) throws Exception {
        String sql = "SELECT * FROM paciente WHERE documento = ?";
        try (Connection c = DBConfig.getDataSource().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, documento);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapPaciente(rs));
            return Optional.empty();
        }
    }

    @Override
    public List<Paciente> findAll() throws Exception {
        String sql = "SELECT * FROM paciente WHERE activo = TRUE ORDER BY nombre, apellido";
        List<Paciente> lista = new ArrayList<>();
        try (Connection c = DBConfig.getDataSource().getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapPaciente(rs));
            }
        }
        return lista;
    }

    @Override
    public List<Paciente> searchByNombre(String term) throws Exception {
        String sql = "SELECT * FROM paciente WHERE (nombre LIKE ? OR apellido LIKE ?) AND activo = TRUE";
        List<Paciente> lista = new ArrayList<>();
        try (Connection c = DBConfig.getDataSource().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "%" + term + "%");
            ps.setString(2, "%" + term + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapPaciente(rs));
            }
        }
        return lista;
    }

    @Override
    public void update(Paciente p) throws Exception {
        String sql = """
            UPDATE paciente SET documento=?, nombre=?, apellido=?, fecha_nacimiento=?, sexo=?, contacto=?, 
            email=?, direccion=?, antecedentes=?, alergias=?, activo=? WHERE id=?
        """;
        try (Connection c = DBConfig.getDataSource().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, p.getDocumento());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getApellido());
            if (p.getFechaNacimiento() != null)
                ps.setDate(4, Date.valueOf(p.getFechaNacimiento()));
            else
                ps.setNull(4, Types.DATE);
            ps.setString(5, p.getSexo() != null ? p.getSexo().name() : "O");
            ps.setString(6, p.getContacto());
            ps.setString(7, p.getEmail());
            ps.setString(8, p.getDireccion());
            ps.setString(9, p.getAntecedentes());
            ps.setString(10, p.getAlergias());
            ps.setBoolean(11, p.getActivo());
            ps.setInt(12, p.getId());

            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws Exception {
        String sql = "DELETE FROM paciente WHERE id = ?";
        try (Connection c = DBConfig.getDataSource().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public void softDelete(int id) throws Exception {
        String sql = "UPDATE paciente SET activo = FALSE WHERE id = ?";
        try (Connection c = DBConfig.getDataSource().getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // 🔹 Método interno para mapear resultados SQL a objetos Paciente
    private Paciente mapPaciente(ResultSet rs) throws SQLException {
        Paciente p = new Paciente();
        p.setId(rs.getInt("id"));
        p.setDocumento(rs.getString("documento"));
        p.setNombre(rs.getString("nombre"));
        p.setApellido(rs.getString("apellido"));
        Date fecha = rs.getDate("fecha_nacimiento");
        if (fecha != null) p.setFechaNacimiento(fecha.toLocalDate());
        String sexo = rs.getString("sexo");
        if (sexo != null) p.setSexo(Paciente.Sexo.valueOf(sexo));
        p.setContacto(rs.getString("contacto"));
        p.setEmail(rs.getString("email"));
        p.setDireccion(rs.getString("direccion"));
        p.setAntecedentes(rs.getString("antecedentes"));
        p.setAlergias(rs.getString("alergias"));
        p.setActivo(rs.getBoolean("activo"));
        Timestamp creado = rs.getTimestamp("creado_en");
        if (creado != null) p.setCreadoEn(creado.toLocalDateTime());
        return p;
    }
}
