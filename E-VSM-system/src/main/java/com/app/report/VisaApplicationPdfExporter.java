package com.app.report;

import java.awt.Color;
import java.io.IOException;
import java.util.List;

import com.app.model.VisaApplication;
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;

import jakarta.servlet.http.HttpServletResponse;

public class VisaApplicationPdfExporter {

    private List<VisaApplication> applications;

    public VisaApplicationPdfExporter(List<VisaApplication> applications) {
        this.applications = applications;
    }

    public void export(HttpServletResponse response) throws IOException {
        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, response.getOutputStream());

        document.open();

        Font fontTitle = FontFactory.getFont(FontFactory.HELVETICA_BOLD);
        fontTitle.setSize(18);
        fontTitle.setColor(Color.BLUE);
        Paragraph title = new Paragraph("Visa Applications Report", fontTitle);
        title.setAlignment(Paragraph.ALIGN_CENTER);
        document.add(title);

        document.add(new Paragraph(" "));

        Font staticFont = FontFactory.getFont(FontFactory.HELVETICA, 11, Color.DARK_GRAY);
        Paragraph issuedBy = new Paragraph("Issued by: Visa Management Authority", staticFont);
        Paragraph note = new Paragraph("Note: This document is system generated and does not require a signature.", staticFont);
        issuedBy.setAlignment(Paragraph.ALIGN_LEFT);
        note.setAlignment(Paragraph.ALIGN_LEFT);
        document.add(issuedBy);
        document.add(note);

        document.add(new Paragraph(" "));

        PdfPTable table = new PdfPTable(6);
        table.setWidthPercentage(100f);
        table.setSpacingBefore(10f);
        table.setWidths(new float[]{1.5f, 3f, 3f, 2.5f, 2.5f, 2.5f});

        writeTableHeader(table);
        writeTableData(table);

        document.add(table);
        document.close();
    }

    private void writeTableHeader(PdfPTable table) {
        PdfPCell cell = new PdfPCell();
        cell.setBackgroundColor(Color.LIGHT_GRAY);
        cell.setPadding(5);

        Font font = FontFactory.getFont(FontFactory.HELVETICA_BOLD);
        font.setColor(Color.BLACK);

        cell.setPhrase(new Phrase("ID", font));
        table.addCell(cell);

        cell.setPhrase(new Phrase("Full Name", font));
        table.addCell(cell);

        cell.setPhrase(new Phrase("Passport No", font));
        table.addCell(cell);

        cell.setPhrase(new Phrase("Visa Type", font));
        table.addCell(cell);

        cell.setPhrase(new Phrase("Status", font));
        table.addCell(cell);

        cell.setPhrase(new Phrase("Application Date", font));
        table.addCell(cell);
    }

    private void writeTableData(PdfPTable table) {
        for (VisaApplication app : applications) {
            table.addCell(String.valueOf(app.getId()));
            table.addCell(app.getFullName());
            table.addCell(app.getPassportNumber());
            table.addCell(app.getVisaType().getDisplayName());
            table.addCell(app.getStatus().getDisplayName());
            table.addCell(app.getApplicationDate().toString());
        }
    }
}
