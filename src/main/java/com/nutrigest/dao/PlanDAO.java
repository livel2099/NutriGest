package com.nutrigest.dao;

import com.nutrigest.model.Plan;
import com.nutrigest.model.PlanItem;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PlanDAO {

    // ================= PLAN =================
    Plan create(Plan p) throws Exception;
    Optional<Plan> findById(int id) throws Exception;
    List<Plan> findAll() throws Exception;
    void update(Plan p) throws Exception;
    void delete(int id) throws Exception;

    // ================= ITEMS =================
    void addItem(int planId, PlanItem item) throws Exception;
    void updateItem(PlanItem item) throws Exception;
    void deleteItem(int itemId) throws Exception;
    Optional<PlanItem> findItemById(int itemId) throws Exception;
    List<PlanItem> findItemsByPlanId(int planId) throws Exception;

    // ================= ASIGNACIONES =================
    void assignPlanToPaciente(int planId, int pacienteId, LocalDate fechaAsignacion) throws Exception;
}
