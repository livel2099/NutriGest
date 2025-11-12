package com.nutrigest.ui;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.nutrigest.model.Plan;
import com.nutrigest.model.PlanItem;
import com.nutrigest.service.PlanService;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PlanFrame extends JFrame {

    private final PlanService planService;
    private Plan plan;

    private final JTextField txtNombre = new JTextField(20);
    private final JTextField txtTipo = new JTextField(20);
    private final JTextArea txtDescripcion = new JTextArea(3, 20);

    private final JTable tableItems;
    private final DefaultTableModel modelItems;

    public PlanFrame(PlanService planService) {
        this.planService = planService;
        this.plan = new Plan();
        this.plan.setItems(new ArrayList<>());

        // Activar tema moderno de FlatLaf
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception e) {
            System.err.println("No se pudo aplicar FlatLaf: " + e.getMessage());
        }

        setTitle("Gestión de Plan");
        setSize(950, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // Panel de datos del plan
        JPanel panelDatos = new JPanel(new GridBagLayout());
        panelDatos.setBackground(Color.WHITE);
        panelDatos.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,5,5,5);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0; panelDatos.add(new JLabel("Nombre:"), gbc);
        gbc.gridx = 1; panelDatos.add(txtNombre, gbc);
        gbc.gridx = 0; gbc.gridy = 1; panelDatos.add(new JLabel("Tipo:"), gbc);
        gbc.gridx = 1; panelDatos.add(txtTipo, gbc);
        gbc.gridx = 0; gbc.gridy = 2; panelDatos.add(new JLabel("Descripción:"), gbc);
        gbc.gridx = 1; panelDatos.add(new JScrollPane(txtDescripcion), gbc);

        // Tabla de items
        modelItems = new DefaultTableModel(new String[]{
                "Semana", "Día", "Desayuno", "Col. Mañana", "Almuerzo",
                "Col. Tarde", "Merienda", "Cena", "Calorías"
        }, 0);
        tableItems = new JTable(modelItems);
        JScrollPane scrollItems = new JScrollPane(tableItems);
        scrollItems.setPreferredSize(new Dimension(900, 300));

        // Botones de items
        JButton btnAgregarItem = new JButton("Agregar Item");
        btnAgregarItem.setBackground(new Color(46, 204, 113));
        btnAgregarItem.setForeground(Color.WHITE);
        btnAgregarItem.addActionListener(e -> agregarItem());

        JButton btnBorrarItem = new JButton("Borrar Item");
        btnBorrarItem.setBackground(new Color(231, 76, 60));
        btnBorrarItem.setForeground(Color.WHITE);
        btnBorrarItem.addActionListener(e -> borrarItem());

        JPanel panelBotonesItems = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelBotonesItems.setBackground(Color.WHITE);
        panelBotonesItems.add(btnAgregarItem);
        panelBotonesItems.add(btnBorrarItem);

        // Botones finales
        JButton btnGuardarPlan = new JButton("Guardar Plan");
        btnGuardarPlan.setBackground(new Color(52, 152, 219));
        btnGuardarPlan.setForeground(Color.WHITE);
        btnGuardarPlan.addActionListener(e -> guardarPlan());

        JButton btnExportarPdf = new JButton("Exportar a PDF");
        btnExportarPdf.setBackground(new Color(155, 89, 182));
        btnExportarPdf.setForeground(Color.WHITE);
        btnExportarPdf.addActionListener(e -> exportarPdf());

        JPanel panelBotonesFinal = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBotonesFinal.setBackground(Color.WHITE);
        panelBotonesFinal.add(btnGuardarPlan);
        panelBotonesFinal.add(btnExportarPdf);

        // Layout principal
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(Color.WHITE);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.add(panelDatos, BorderLayout.NORTH);
        top.add(panelBotonesItems, BorderLayout.SOUTH);

        main.add(top, BorderLayout.NORTH);
        main.add(scrollItems, BorderLayout.CENTER);
        main.add(panelBotonesFinal, BorderLayout.SOUTH);

        add(main);
    }

    // -------------------- Métodos --------------------

    private void agregarItem() {
        modelItems.addRow(new Object[]{1, 1, "", "", "", "", "", "", 0});
    }

    private void borrarItem() {
        int fila = tableItems.getSelectedRow();
        if (fila >= 0) {
            modelItems.removeRow(fila);
        } else {
            JOptionPane.showMessageDialog(this, "Seleccione un item para borrar.");
        }
    }

    private void guardarPlan() {
        try {
            plan.setNombre(txtNombre.getText());
            plan.setTipo(txtTipo.getText());
            plan.setDescripcion(txtDescripcion.getText());
            plan.setFechaCreacion(LocalDateTime.now());

            List<PlanItem> items = new ArrayList<>();
            for (int i = 0; i < modelItems.getRowCount(); i++) {
                PlanItem it = new PlanItem();
                it.setSemana(parseInteger(modelItems.getValueAt(i, 0)));
                it.setDia(parseInteger(modelItems.getValueAt(i, 1)));
                it.setDesayuno(getString(modelItems.getValueAt(i, 2)));
                it.setColacionManana(getString(modelItems.getValueAt(i, 3)));
                it.setAlmuerzo(getString(modelItems.getValueAt(i, 4)));
                it.setColacionTarde(getString(modelItems.getValueAt(i, 5)));
                it.setMerienda(getString(modelItems.getValueAt(i, 6)));
                it.setCena(getString(modelItems.getValueAt(i, 7)));
                it.setCaloriasEstimadas(parseInteger(modelItems.getValueAt(i, 8)));
                items.add(it);
            }
            plan.setItems(items);

            if (plan.getId() == null) {
                planService.crearPlan(plan);
            } else {
                planService.actualizarPlan(plan);
            }

            JOptionPane.showMessageDialog(this, "Plan guardado correctamente.");
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al guardar plan: " + ex.getMessage());
        }
    }

    private int parseInteger(Object value) {
        if (value == null) return 0;
        try {
            return Integer.parseInt(value.toString());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String getString(Object value) {
        return value != null ? value.toString() : "";
    }

    public void cargarPlanExistente(Plan p) {
        this.plan = p;
        txtNombre.setText(p.getNombre());
        txtTipo.setText(p.getTipo());
        txtDescripcion.setText(p.getDescripcion());
        modelItems.setRowCount(0);
        if (p.getItems() != null) {
            for (PlanItem it : p.getItems()) {
                modelItems.addRow(new Object[]{
                        it.getSemana(), it.getDia(), it.getDesayuno(), it.getColacionManana(),
                        it.getAlmuerzo(), it.getColacionTarde(), it.getMerienda(), it.getCena(),
                        it.getCaloriasEstimadas()
                });
            }
        }
    }

    // -------------------- Exportar a PDF --------------------
    private void exportarPdf() {
        if (plan.getItems() == null || plan.getItems().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay items para exportar.");
            return;
        }

        try {
            JFileChooser chooser = new JFileChooser();
            chooser.setSelectedFile(new File("plan.pdf"));
            if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

            File outFile = chooser.getSelectedFile();

            try (PdfWriter writer = new PdfWriter(outFile)) {
                PdfDocument pdf = new PdfDocument(writer);
                Document doc = new Document(pdf);

                doc.add(new Paragraph("Plan: " + plan.getNombre()).setBold().setFontSize(16));
                doc.add(new Paragraph("Tipo: " + plan.getTipo()));
                doc.add(new Paragraph("Descripción: " + plan.getDescripcion()));
                doc.add(new Paragraph("Fecha creación: " + plan.getFechaCreacion()));
                doc.add(new Paragraph("\n"));

                float[] widths = {50f, 50f, 80f, 80f, 80f, 80f, 80f, 80f, 60f};
                Table table = new Table(widths);

                String[] headers = {"Semana", "Día", "Desayuno", "Col. Mañana", "Almuerzo", 
                                    "Col. Tarde", "Merienda", "Cena", "Calorías"};
                for (String h : headers) table.addHeaderCell(new Cell().add(new Paragraph(h).setBold()));

                for (PlanItem item : plan.getItems()) {
                    table.addCell(String.valueOf(item.getSemana()));
                    table.addCell(String.valueOf(item.getDia()));
                    table.addCell(item.getDesayuno());
                    table.addCell(item.getColacionManana());
                    table.addCell(item.getAlmuerzo());
                    table.addCell(item.getColacionTarde());
                    table.addCell(item.getMerienda());
                    table.addCell(item.getCena());
                    table.addCell(String.valueOf(item.getCaloriasEstimadas()));
                }

                doc.add(table);
                doc.close();
            }

            JOptionPane.showMessageDialog(this, "PDF exportado correctamente:\n" + outFile.getAbsolutePath());

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al exportar PDF: " + e.getMessage());
        }
    }
}
