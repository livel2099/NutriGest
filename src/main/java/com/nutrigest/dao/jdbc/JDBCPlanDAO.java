package com.nutrigest.dao.jdbc;

import com.nutrigest.dao.PlanDAO;
import com.nutrigest.model.Plan;
import com.nutrigest.model.PlanItem;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JDBCPlanDAO implements PlanDAO {

    private final Connection conn;

    public JDBCPlanDAO() {
        try {
            conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/nutrigest", "root", "**Livel13579**");
        } catch (SQLException e) {
            throw new RuntimeException("Error al conectar con la base de datos", e);
        }
    }

    // ------------------ CRUD Plan ------------------
    @Override
    public Plan create(Plan p) {
        try {
            String sql = "INSERT INTO plan (nombre, tipo, descripcion, fecha_creacion) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, p.getNombre());
                ps.setString(2, p.getTipo());
                ps.setString(3, p.getDescripcion());
                ps.setTimestamp(4, Timestamp.valueOf(p.getFechaCreacion()));
                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) p.setId(rs.getInt(1));
                }
            }

            // Guardar items
            if (p.getItems() != null) {
                for (PlanItem item : p.getItems()) {
                    addItem(p.getId(), item);
                }
            }
            return p;
        } catch (SQLException e) {
            throw new RuntimeException("Error al crear plan", e);
        }
    }

    @Override
    public Optional<Plan> findById(int id) {
        try {
            String sql = "SELECT * FROM plan WHERE id = ?";
            Plan plan = null;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        plan = new Plan();
                        plan.setId(rs.getInt("id"));
                        plan.setNombre(rs.getString("nombre"));
                        plan.setTipo(rs.getString("tipo"));
                        plan.setDescripcion(rs.getString("descripcion"));
                        plan.setFechaCreacion(rs.getTimestamp("fecha_creacion").toLocalDateTime());
                        plan.setItems(findItemsByPlanId(plan.getId()));
                    }
                }
            }
            return Optional.ofNullable(plan);
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar plan por ID", e);
        }
    }

    @Override
    public List<Plan> findAll() {
        try {
            List<Plan> planes = new ArrayList<>();
            String sql = "SELECT * FROM plan";
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) {
                    Plan p = new Plan();
                    p.setId(rs.getInt("id"));
                    p.setNombre(rs.getString("nombre"));
                    p.setTipo(rs.getString("tipo"));
                    p.setDescripcion(rs.getString("descripcion"));
                    p.setFechaCreacion(rs.getTimestamp("fecha_creacion").toLocalDateTime());
                    p.setItems(findItemsByPlanId(p.getId()));
                    planes.add(p);
                }
            }
            return planes;
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener todos los planes", e);
        }
    }

    @Override
    public void update(Plan p) {
        try {
            String sql = "UPDATE plan SET nombre=?, tipo=?, descripcion=? WHERE id=?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, p.getNombre());
                ps.setString(2, p.getTipo());
                ps.setString(3, p.getDescripcion());
                ps.setInt(4, p.getId());
                ps.executeUpdate();
            }

            // Actualizar items: borrar existentes y agregar nuevos
            List<PlanItem> existentes = findItemsByPlanId(p.getId());
            for (PlanItem item : existentes) deleteItem(item.getId());
            if (p.getItems() != null) {
                for (PlanItem item : p.getItems()) addItem(p.getId(), item);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar plan", e);
        }
    }

    @Override
    public void delete(int id) {
        try {
            List<PlanItem> items = findItemsByPlanId(id);
            for (PlanItem item : items) deleteItem(item.getId());

            String sql = "DELETE FROM plan WHERE id=?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar plan", e);
        }
    }

    // ------------------ Items ------------------
    @Override
    public void addItem(int planId, PlanItem item) {
        try {
            String sql = "INSERT INTO plan_item (plan_id, semana, dia, desayuno, colacion_manana, almuerzo, colacion_tarde, merienda, cena, calorias_estimadas) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, planId);
                ps.setInt(2, item.getSemana());
                ps.setInt(3, item.getDia());
                ps.setString(4, item.getDesayuno());
                ps.setString(5, item.getColacionManana());
                ps.setString(6, item.getAlmuerzo());
                ps.setString(7, item.getColacionTarde());
                ps.setString(8, item.getMerienda());
                ps.setString(9, item.getCena());
                ps.setObject(10, item.getCaloriasEstimadas());
                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) item.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al agregar item", e);
        }
    }

    @Override
    public void updateItem(PlanItem item) {
        try {
            String sql = "UPDATE plan_item SET semana=?, dia=?, desayuno=?, colacion_manana=?, almuerzo=?, colacion_tarde=?, merienda=?, cena=?, calorias_estimadas=? WHERE id=?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, item.getSemana());
                ps.setInt(2, item.getDia());
                ps.setString(3, item.getDesayuno());
                ps.setString(4, item.getColacionManana());
                ps.setString(5, item.getAlmuerzo());
                ps.setString(6, item.getColacionTarde());
                ps.setString(7, item.getMerienda());
                ps.setString(8, item.getCena());
                ps.setObject(9, item.getCaloriasEstimadas());
                ps.setInt(10, item.getId());
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar item", e);
        }
    }

    @Override
    public void deleteItem(int itemId) {
        try {
            String sql = "DELETE FROM plan_item WHERE id=?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, itemId);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar item", e);
        }
    }

    @Override
    public Optional<PlanItem> findItemById(int itemId) {
        try {
            String sql = "SELECT * FROM plan_item WHERE id=?";
            PlanItem item = null;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, itemId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) item = mapPlanItem(rs);
                }
            }
            return Optional.ofNullable(item);
        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar item por ID", e);
        }
    }

    @Override
    public List<PlanItem> findItemsByPlanId(int planId) {
        try {
            List<PlanItem> items = new ArrayList<>();
            String sql = "SELECT * FROM plan_item WHERE plan_id=? ORDER BY semana, dia";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, planId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) items.add(mapPlanItem(rs));
                }
            }
            return items;
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener items por plan", e);
        }
    }

    private PlanItem mapPlanItem(ResultSet rs) throws SQLException {
        PlanItem item = new PlanItem();
        item.setId(rs.getInt("id"));
        item.setPlanId(rs.getInt("plan_id"));
        item.setSemana(rs.getInt("semana"));
        item.setDia(rs.getInt("dia"));
        item.setDesayuno(rs.getString("desayuno"));
        item.setColacionManana(rs.getString("colacion_manana"));
        item.setAlmuerzo(rs.getString("almuerzo"));
        item.setColacionTarde(rs.getString("colacion_tarde"));
        item.setMerienda(rs.getString("merienda"));
        item.setCena(rs.getString("cena"));
        item.setCaloriasEstimadas(rs.getObject("calorias_estimadas") != null ? rs.getInt("calorias_estimadas") : null);
        return item;
    }

    @Override
    public void assignPlanToPaciente(int planId, int pacienteId, LocalDate fechaAsignacion) {
        try {
            String sql = "INSERT INTO paciente_plan (plan_id, paciente_id, fecha_asignacion) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, planId);
                ps.setInt(2, pacienteId);
                ps.setDate(3, Date.valueOf(fechaAsignacion));
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al asignar plan al paciente", e);
        }
    }
}
