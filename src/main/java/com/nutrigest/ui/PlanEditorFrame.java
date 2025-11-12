package com.nutrigest.ui;

import com.nutrigest.model.Plan;
import com.nutrigest.model.PlanItem;
import com.nutrigest.service.PlanService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;
import java.util.stream.Collectors;

public class PlanEditorFrame extends JFrame {

    private final Plan plan;
    private final PlanService planService;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextArea txtNotas;

    public PlanEditorFrame(Plan plan, PlanService planService) {
        super("Editor de Plan: " + plan.getNombre());
        this.plan = plan;
        this.planService = planService;

        setSize(900, 500);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Tabla
        String[] columns = {"Semana", "Día", "Desayuno", "Colación mañana", "Almuerzo",
                "Colación tarde", "Merienda", "Cena"};
        tableModel = new DefaultTableModel(columns, 0);
        table = new JTable(tableModel);
        JScrollPane scroll = new JScrollPane(table);
        add(scroll, BorderLayout.CENTER);

        // Panel inferior para notas y botones
        JPanel bottomPanel = new JPanel(new BorderLayout());
        txtNotas = new JTextArea(3, 80);
        txtNotas.setLineWrap(true);
        txtNotas.setWrapStyleWord(true);
        txtNotas.setText(plan.getNotas() != null ? plan.getNotas() : "");
        bottomPanel.add(new JLabel("Notas:"), BorderLayout.NORTH);
        bottomPanel.add(new JScrollPane(txtNotas), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnAgregarSemana = new JButton("Agregar Semana");
        btnAgregarSemana.addActionListener(this::agregarSemana);
        JButton btnGuardar = new JButton("Guardar Cambios");
        btnGuardar.addActionListener(this::guardarCambios);
        btnPanel.add(btnAgregarSemana);
        btnPanel.add(btnGuardar);

        bottomPanel.add(btnPanel, BorderLayout.SOUTH);
        add(bottomPanel, BorderLayout.SOUTH);

        cargarDatos();

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    private void cargarDatos() {
        tableModel.setRowCount(0);
        List<PlanItem> items = plan.getItems().stream()
                .sorted((a, b) -> {
                    int comp = Integer.compare(a.getSemana(), b.getSemana());
                    return comp != 0 ? comp : Integer.compare(a.getDia(), b.getDia());
                }).collect(Collectors.toList());

        for (PlanItem it : items) {
            tableModel.addRow(new Object[]{
                    it.getSemana(),
                    it.getDia(),
                    it.getDesayuno() != null ? it.getDesayuno() : "",
                    it.getColacionManana() != null ? it.getColacionManana() : "",
                    it.getAlmuerzo() != null ? it.getAlmuerzo() : "",
                    it.getColacionTarde() != null ? it.getColacionTarde() : "",
                    it.getMerienda() != null ? it.getMerienda() : "",
                    it.getCena() != null ? it.getCena() : ""
            });
        }
    }

    private void agregarSemana(ActionEvent e) {
        int maxSemana = plan.getItems().stream().mapToInt(PlanItem::getSemana).max().orElse(1);
        int nuevaSemana = maxSemana + 1;
        for (int dia = 1; dia <= 7; dia++) {
            PlanItem item = new PlanItem();
            item.setSemana(nuevaSemana);
            item.setDia(dia);
            item.setDesayuno(""); item.setColacionManana("");
            item.setAlmuerzo(""); item.setColacionTarde("");
            item.setMerienda(""); item.setCena("");
            plan.getItems().add(item);
        }
        cargarDatos();
    }

    private void guardarCambios(ActionEvent e) {
        // Leer la tabla y actualizar planItems
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            int semana = (int) tableModel.getValueAt(i, 0);
            int dia = (int) tableModel.getValueAt(i, 1);

            PlanItem it = plan.getItems().stream()
                    .filter(pi -> pi.getSemana() == semana && pi.getDia() == dia)
                    .findFirst().orElse(null);

            if (it != null) {
                it.setDesayuno(tableModel.getValueAt(i, 2).toString());
                it.setColacionManana(tableModel.getValueAt(i, 3).toString());
                it.setAlmuerzo(tableModel.getValueAt(i, 4).toString());
                it.setColacionTarde(tableModel.getValueAt(i, 5).toString());
                it.setMerienda(tableModel.getValueAt(i, 6).toString());
                it.setCena(tableModel.getValueAt(i, 7).toString());
            }
        }

        plan.setNotas(txtNotas.getText());

        try {
            planService.actualizarPlan(plan);
            JOptionPane.showMessageDialog(this, "Plan actualizado correctamente.");
            dispose();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al guardar plan: " + ex.getMessage());
        }
    }
}
