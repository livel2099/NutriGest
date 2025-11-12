package com.nutrigest.service;

import com.itextpdf.io.font.constants.StandardFonts;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.nutrigest.model.Evaluacion;

import java.io.File;
import java.util.List;

public class ReportService {
    public File exportEvaluacionesToPdf(int pacienteId, List<Evaluacion> evaluaciones, String outPath) throws Exception {
        File out = new File(outPath);
        try (PdfWriter writer = new PdfWriter(out)) {
            PdfDocument pdf = new PdfDocument(writer);
            Document doc = new Document(pdf);
            doc.add(new Paragraph("Historial de evaluaciones - Paciente " + pacienteId).setFont(PdfFontFactory.createFont(StandardFonts.HELVETICA_BOLD)));
            for (Evaluacion e : evaluaciones) {
                doc.add(new Paragraph(String.format("Fecha: %s - Peso: %.2f kg - Talla: %.2f m - IMC: %.2f (%s)", e.getFecha(), e.getPesoKg(), e.getTallaM(), e.getImc(), e.getCategoriaImc())));
                if (e.getObservaciones() != null) doc.add(new Paragraph("Observaciones: " + e.getObservaciones()));
                doc.add(new Paragraph(" "));
            }
            doc.close();
        }
        return out;
    }
}
