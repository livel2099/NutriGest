package com.nutrigest.service;

import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.nutrigest.dao.PlanDAO;
import com.nutrigest.model.Plan;
import com.nutrigest.model.PlanItem;

import java.io.File;
import java.util.List;

public class PlanService {

    private final PlanDAO planDAO;

    public PlanService(PlanDAO planDAO) {
        this.planDAO = planDAO;
    }

    // -------------------- CRUD --------------------
    public Plan crearPlan(Plan p) throws Exception {
        return planDAO.create(p);
    }

    public Plan obtenerPlan(int id) throws Exception {
        return planDAO.findById(id).orElse(null);
    }

    public List<Plan> listarPlanes() throws Exception {
        return planDAO.findAll();
    }

    public void borrarPlan(int id) throws Exception {
        planDAO.delete(id);
    }

    public void actualizarPlan(Plan p) throws Exception {
        planDAO.update(p);
    }

    // -------------------- Items --------------------
    public void addItem(int planId, PlanItem item) throws Exception {
        planDAO.addItem(planId, item);
    }

    public void updateItem(PlanItem item) throws Exception {
        planDAO.updateItem(item);
    }

    public void deleteItem(int itemId) throws Exception {
        planDAO.deleteItem(itemId);
    }

    public List<PlanItem> getItemsByPlan(int planId) throws Exception {
        return planDAO.findItemsByPlanId(planId);
    }

    // -------------------- EXPORTAR A PDF --------------------
    public File exportPlanToPdf(Plan plan, String outPath, String notas) throws Exception {
        if (plan == null) throw new IllegalArgumentException("El plan no puede ser nulo.");

        File out = new File(outPath);
        try (PdfWriter writer = new PdfWriter(out)) {
            PdfDocument pdf = new PdfDocument(writer);
            Document doc = new Document(pdf);

            // Encabezado
            doc.add(new Paragraph("Plan alimentario: " + safe(plan.getNombre()))
                    .setFont(PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD))
                    .setFontSize(16));

            doc.add(new Paragraph("Tipo: " + safe(plan.getTipo()))
                    .setFont(PdfFontFactory.createFont(StandardFonts.HELVETICA))
                    .setFontSize(12));
            doc.add(new Paragraph("Fecha de creación: " + safe(String.valueOf(plan.getFechaCreacion())))
                    .setFont(PdfFontFactory.createFont(StandardFonts.HELVETICA))
                    .setFontSize(12));
            doc.add(new Paragraph("Descripción: " + safe(plan.getDescripcion()))
                    .setFont(PdfFontFactory.createFont(StandardFonts.HELVETICA))
                    .setFontSize(12));
            doc.add(new Paragraph("\n"));

            // Items
            if (plan.getItems() != null && !plan.getItems().isEmpty()) {
                for (PlanItem item : plan.getItems()) {
                    String textoItem = String.format(
                            "Semana %d - Día %d | Desayuno: %s | Col. Mañana: %s | Almuerzo: %s | Col. Tarde: %s | Merienda: %s | Cena: %s | Calorías: %d",
                            item.getSemana(),
                            item.getDia(),
                            safe(item.getDesayuno()),
                            safe(item.getColacionManana()),
                            safe(item.getAlmuerzo()),
                            safe(item.getColacionTarde()),
                            safe(item.getMerienda()),
                            safe(item.getCena()),
                            item.getCaloriasEstimadas()
                    );
                    doc.add(new Paragraph(textoItem)
                            .setFont(PdfFontFactory.createFont(StandardFonts.HELVETICA))
                            .setFontSize(11));
                    doc.add(new Paragraph(" ")); // salto de línea
                }
            } else {
                doc.add(new Paragraph("Este plan no tiene ítems registrados.")
                        .setFont(PdfFontFactory.createFont(StandardFonts.HELVETICA))
                        .setFontSize(12));
            }

            // Notas generales
            if (notas != null && !notas.isBlank()) {
                doc.add(new Paragraph("Notas generales:")
                        .setFont(PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD))
                        .setFontSize(13));
                doc.add(new Paragraph(notas)
                        .setFont(PdfFontFactory.createFont(StandardFonts.HELVETICA))
                        .setFontSize(12));
            }

            doc.close();
        }

        return out;
    }

    // -------------------- UTIL --------------------
    private String safe(String s) {
        return s != null ? s : "";
    }
}
