package com.nutrigest.dao.jdbc;

import com.nutrigest.dao.UsuarioDAO;
import com.nutrigest.model.Usuario;
import com.nutrigest.util.DBConfig;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JDBCUsuarioDAO implements UsuarioDAO {

    @Override
    public Optional<Usuario> findByUsername(String username) throws Exception {
        try (Connection c = DBConfig.getDataSource().getConnection()) {
            String sql = "SELECT id, username, password_hash, rol, nombre, apellido, creado_en FROM usuario WHERE username = ?";
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(map(rs));
            return Optional.empty();
        }
    }

    @Override
    public Optional<Usuario> findById(int id) throws Exception {
        try (Connection c = DBConfig.getDataSource().getConnection()) {
            String sql = "SELECT id, username, password_hash, rol, nombre, apellido, creado_en FROM usuario WHERE id = ?";
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(map(rs));
            return Optional.empty();
        }
    }

    @Override
    public void create(Usuario u) throws Exception {
        try (Connection c = DBConfig.getDataSource().getConnection()) {
            String sql = "INSERT INTO usuario(username, password_hash, rol, nombre, apellido, creado_en) VALUES(?,?,?,?,?,?)";
            PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPasswordHash());
            ps.setString(3, u.getRol() != null ? u.getRol().name() : null);
            ps.setString(4, u.getNombre());
            ps.setString(5, u.getApellido());
            ps.setTimestamp(6, Timestamp.valueOf(u.getCreadoEn() != null ? u.getCreadoEn() : LocalDateTime.now()));
            ps.executeUpdate();

            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) u.setId(keys.getInt(1));
        }
    }

    @Override
    public void update(Usuario u) throws Exception {
        try (Connection c = DBConfig.getDataSource().getConnection()) {
            String sql = "UPDATE usuario SET username=?, password_hash=?, rol=?, nombre=?, apellido=? WHERE id=?";
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setString(1, u.getUsername());
            ps.setString(2, u.getPasswordHash());
            ps.setString(3, u.getRol() != null ? u.getRol().name() : null);
            ps.setString(4, u.getNombre());
            ps.setString(5, u.getApellido());
            ps.setInt(6, u.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws Exception {
        try (Connection c = DBConfig.getDataSource().getConnection()) {
            String sql = "DELETE FROM usuario WHERE id=?";
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public List<Usuario> findAll() throws Exception {
        List<Usuario> lista = new ArrayList<>();
        try (Connection c = DBConfig.getDataSource().getConnection()) {
            String sql = "SELECT id, username, password_hash, rol, nombre, apellido, creado_en FROM usuario";
            Statement st = c.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                lista.add(map(rs));
            }
        }
        return lista;
    }

    // ----------------- Helpers -----------------
    private Usuario map(ResultSet rs) throws SQLException {
        Usuario u = new Usuario();
        u.setId(rs.getInt("id"));
        u.setUsername(rs.getString("username"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setNombre(rs.getString("nombre"));
        u.setApellido(rs.getString("apellido"));
        String role = rs.getString("rol");
        try {
            u.setRol(role != null ? Usuario.Role.valueOf(role) : Usuario.Role.SECRETARIO);
        } catch (Exception ex) {
            u.setRol(Usuario.Role.SECRETARIO);
        }
        Timestamp ts = rs.getTimestamp("creado_en");
        if (ts != null) u.setCreadoEn(ts.toLocalDateTime());
        return u;
    }
}
