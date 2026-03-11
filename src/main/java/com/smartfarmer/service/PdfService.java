package com.smartfarmer.service;

import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.smartfarmer.model.Alert;
import com.smartfarmer.model.Animal;
import com.smartfarmer.model.AiReport;
import com.smartfarmer.model.Farmer;
import com.smartfarmer.model.HealthRecord;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class PdfService {
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault());

    public byte[] buildHealthAlertPdf(Farmer farmer, Animal animal, Alert alert, HealthRecord current, List<HealthRecord> trend, AiReport aiReport) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(out);
        PdfDocument pdf = new PdfDocument(writer);
        Document doc = new Document(pdf);

        doc.add(new Paragraph("Smart Farmer - Health Report").setBold().setFontSize(16));
        doc.add(new Paragraph("Farmer: " + safe(farmer.getName()) + " (" + safe(farmer.getUsername()) + ")"));
        doc.add(new Paragraph("Animal: " + safe(animal.getName()) + " (ID: " + safe(animal.getId()) + ", Type: " + safe(animal.getType()) + ")"));
        doc.add(new Paragraph("Generated at: " + TS.format(java.time.Instant.now())));
        doc.add(new Paragraph(" "));

        doc.add(new Paragraph("Alert").setBold());
        doc.add(new Paragraph("Type: " + safe(alert.getAlertType())));
        doc.add(new Paragraph("Problem: " + safe(alert.getProblem())));
        doc.add(new Paragraph("Reason: " + safe(alert.getReason())));
        doc.add(new Paragraph("Suggestion: " + safe(alert.getSuggestion())));
        doc.add(new Paragraph(" "));

        doc.add(new Paragraph("Current Readings").setBold());
        doc.add(new Paragraph("Temperature: " + safe(current.getTemperature())));
        doc.add(new Paragraph("Blood Pressure: " + safe(current.getBloodPressure())));
        doc.add(new Paragraph("SpO2: " + safe(current.getSpo2())));
        doc.add(new Paragraph("Battery: " + safe(current.getBattery())));
        doc.add(new Paragraph("Location: " + safe(current.getLatitude()) + ", " + safe(current.getLongitude())));
        doc.add(new Paragraph("Timestamp: " + (current.getTimestamp() == null ? "" : TS.format(current.getTimestamp()))));
        doc.add(new Paragraph(" "));

        if (aiReport != null && aiReport.getReport() != null && !aiReport.getReport().isBlank()) {
            doc.add(new Paragraph("AI Report").setBold());
            doc.add(new Paragraph(aiReport.getReport()));
            doc.add(new Paragraph(" "));
        }

        if (trend != null && !trend.isEmpty()) {
            doc.add(new Paragraph("Recent Trend (last " + trend.size() + " readings)").setBold());
            for (HealthRecord r : trend) {
                String line = (r.getTimestamp() == null ? "" : TS.format(r.getTimestamp()))
                        + " | temp=" + safe(r.getTemperature())
                        + " spo2=" + safe(r.getSpo2())
                        + " battery=" + safe(r.getBattery());
                doc.add(new Paragraph(line).setFontSize(10));
            }
        }

        doc.close();
        return out.toByteArray();
    }

    private static String safe(Object o) {
        return o == null ? "" : String.valueOf(o);
    }
}

