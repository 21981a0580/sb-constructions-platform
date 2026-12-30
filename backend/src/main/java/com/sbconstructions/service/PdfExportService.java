package com.sbconstructions.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.sbconstructions.entity.Invoice;
import com.sbconstructions.entity.InvoiceItem;
import com.sbconstructions.entity.Quotation;
import com.sbconstructions.entity.QuotationItem;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;

@Service
public class PdfExportService {

    private static final Color CHARCOAL = new Color(24, 24, 27);
    private static final Color GOLD = new Color(184, 145, 70);
    private static final Color LIGHT_BG = new Color(248, 246, 242);

    public byte[] generateQuotationPdf(Quotation q) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, 42, 42, 42, 42);
        PdfWriter.getInstance(doc, baos);
        doc.open();

        addHeader(doc, "QUOTATION", q.getQuotationNumber());
        addMeta(doc, "Client: " + q.getCustomer().getFullName() + " (" + q.getCustomer().getEmail() + ")");
        if (q.getProject() != null) {
            addMeta(doc, "Project: " + q.getProject().getTitle() + " [" + q.getProject().getProjectCode() + "]");
        }
        addMeta(doc, "Title: " + q.getTitle() + "  |  Status: " + q.getStatus()
                + (q.getValidUntil() != null ? "  |  Valid Until: " + q.getValidUntil() : ""));
        doc.add(new Paragraph(" "));

        PdfPTable table = new PdfPTable(new float[]{1.3f, 3.3f, 0.9f, 0.9f, 1.3f, 1.4f});
        table.setWidthPercentage(100);
        addTableHeaders(table, "Type", "Description", "Unit", "Qty", "Unit Price", "Total");

        for (QuotationItem item : q.getItems()) {
            addCell(table, item.getItemType());
            addCell(table, item.getDescription());
            addCell(table, item.getUnit());
            addCell(table, item.getQuantity().toPlainString());
            addCell(table, formatInr(item.getUnitPrice()));
            addCell(table, formatInr(item.getLineTotal()));
        }
        doc.add(table);
        doc.add(new Paragraph(" "));

        addSummaryLine(doc, "Subtotal", q.getSubtotal());
        addSummaryLine(doc, "Discount", q.getDiscountAmount().negate());
        addSummaryLine(doc, "GST (" + q.getGstPercent() + "%)", q.getGstAmount());
        addSummaryTotal(doc, "Grand Total", q.getTotalAmount());

        if (q.getNotes() != null && !q.getNotes().isBlank()) {
            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("Terms & Notes: " + q.getNotes(), FontFactory.getFont(FontFactory.HELVETICA, 9, Color.DARK_GRAY)));
        }

        doc.close();
        return baos.toByteArray();
    }

    public byte[] generateInvoicePdf(Invoice inv) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, 42, 42, 42, 42);
        PdfWriter.getInstance(doc, baos);
        doc.open();

        addHeader(doc, "TAX INVOICE", inv.getInvoiceNumber());
        addMeta(doc, "Billed To: " + inv.getCustomer().getFullName() + " (" + inv.getCustomer().getEmail() + ")");
        if (inv.getProject() != null) {
            addMeta(doc, "Project: " + inv.getProject().getTitle());
        }
        addMeta(doc, "Status: " + inv.getStatus() + (inv.getDueDate() != null ? "  |  Due Date: " + inv.getDueDate() : ""));
        doc.add(new Paragraph(" "));

        PdfPTable table = new PdfPTable(new float[]{4.2f, 1.0f, 1.4f, 1.5f});
        table.setWidthPercentage(100);
        addTableHeaders(table, "Description", "Qty", "Unit Price", "Line Total");

        for (InvoiceItem item : inv.getItems()) {
            addCell(table, item.getDescription());
            addCell(table, item.getQuantity().toPlainString());
            addCell(table, formatInr(item.getUnitPrice()));
            addCell(table, formatInr(item.getLineTotal()));
        }
        doc.add(table);
        doc.add(new Paragraph(" "));

        addSummaryLine(doc, "Subtotal", inv.getSubtotal());
        addSummaryLine(doc, "GST (" + inv.getGstPercent() + "%)", inv.getGstAmount());
        addSummaryTotal(doc, "Invoice Total", inv.getTotalAmount());
        addSummaryLine(doc, "Paid Amount", inv.getPaidAmount());
        addSummaryTotal(doc, "Outstanding Balance", inv.getTotalAmount().subtract(inv.getPaidAmount()));

        doc.close();
        return baos.toByteArray();
    }

    private void addHeader(Document doc, String docType, String refNumber) {
        Font brandFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, CHARCOAL);
        Font subFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11, GOLD);
        doc.add(new Paragraph("SB CONSTRUCTIONS", brandFont));
        doc.add(new Paragraph("Architectural Design  |  Turnkey Construction  |  Interior & Structural Engineering", FontFactory.getFont(FontFactory.HELVETICA, 9, Color.GRAY)));
        doc.add(new Paragraph(docType + "  #" + refNumber, subFont));
        doc.add(new Paragraph(" "));
    }

    private void addMeta(Document doc, String line) {
        doc.add(new Paragraph(line, FontFactory.getFont(FontFactory.HELVETICA, 10, CHARCOAL)));
    }

    private void addTableHeaders(PdfPTable table, String... headers) {
        Font f = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
        for (String h : headers) {
            PdfPCell c = new PdfPCell(new Phrase(h, f));
            c.setBackgroundColor(CHARCOAL);
            c.setPadding(6);
            table.addCell(c);
        }
    }

    private void addCell(PdfPTable table, String text) {
        PdfPCell c = new PdfPCell(new Phrase(text == null ? "" : text, FontFactory.getFont(FontFactory.HELVETICA, 9, CHARCOAL)));
        c.setPadding(5);
        c.setBackgroundColor(LIGHT_BG);
        table.addCell(c);
    }

    private void addSummaryLine(Document doc, String label, BigDecimal amount) {
        Paragraph p = new Paragraph(label + ": " + formatInr(amount), FontFactory.getFont(FontFactory.HELVETICA, 10, CHARCOAL));
        p.setAlignment(Element.ALIGN_RIGHT);
        doc.add(p);
    }

    private void addSummaryTotal(Document doc, String label, BigDecimal amount) {
        Paragraph p = new Paragraph(label + ": " + formatInr(amount), FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, GOLD));
        p.setAlignment(Element.ALIGN_RIGHT);
        doc.add(p);
    }

    private String formatInr(BigDecimal val) {
        return "INR " + (val == null ? "0.00" : val.setScale(2).toPlainString());
    }
}
