package com.backus.registro.infrastructure.adapters.pdf;

import com.backus.registro.domain.model.ProductInfo;
import com.backus.registro.domain.model.Report;
import com.backus.registro.domain.ports.PdfGeneratorPort;
import com.backus.registro.infrastructure.dto.ReportMetaData;
import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class SacPdfAdapter implements PdfGeneratorPort {

    @Override
    public byte[] generate(Report report, ReportMetaData data) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document document = new Document(PageSize.A4, 20, 20, 20, 20);
            PdfWriter.getInstance(document, out);
            document.open();

            // --- CONFIGURACIÓN DE COLORES Y FUENTES ---
            Color blueHeader = new Color(29, 78, 216);
            Color grayBg = new Color(229, 231, 235);
            Color rowBg = new Color(249, 250, 251);
            float rowHeight = 18f;

            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 7);
            Font whiteFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, Color.WHITE);

            // 1. BARRA AZUL SUPERIOR
            PdfPTable topBar = new PdfPTable(1);
            topBar.setWidthPercentage(100);
            PdfPCell barCell = new PdfPCell();
            barCell.setFixedHeight(6);
            barCell.setBackgroundColor(blueHeader);
            barCell.setBorder(Rectangle.NO_BORDER);
            topBar.addCell(barCell);
            document.add(topBar);

            // 2. ENCABEZADO
            PdfPTable header = new PdfPTable(3);
            header.setWidthPercentage(100);
            header.setSpacingBefore(10);
            header.addCell(createCleanCell("Fecha: 2026", normalFont, Element.ALIGN_LEFT));
            header.addCell(createCleanCell("REPORTE SAC: " + report.getStore(), FontFactory.getFont(FontFactory.COURIER_BOLD, 10), Element.ALIGN_CENTER));
            header.addCell(createCleanCell("ID: " + report.getId().substring(0, 8), normalFont, Element.ALIGN_RIGHT));
            document.add(header);

            // 3. CUERPO (Layout 2 columnas)
            PdfPTable mainWrapper = new PdfPTable(2);
            mainWrapper.setWidthPercentage(100);
            mainWrapper.setWidths(new float[]{1.2f, 3.8f});
            mainWrapper.setSpacingBefore(15);

            // COLUMNA IZQUIERDA
            PdfPCell leftCol = new PdfPCell();
            leftCol.setBorder(Rectangle.NO_BORDER);
            leftCol.setPaddingRight(10);
            // Llamada desde el método principal de generación
            leftCol.addElement(crearTablaMiniPDF("ACTIVOS", new String[][]{
                    {"SEPARADOR", data.separador()},
                    {"PH-" + report.getStore(), data.phMass()},
                    {"PH-EAN", data.phEan()},
                    {"PH-FOTON", data.phFoton()},
                    {"CPC 630/650", data.cpc()}
            }, boldFont, normalFont));

            leftCol.addElement(new Paragraph(" "));

            leftCol.addElement(crearTablaMiniPDF("VALIDACIÓN", new String[][]{
                    {"PH-COMPL", data.phCompl()},
                    {"PH MIX", data.phMix()},
                    {"PH VACIAS", data.phVacias()},
                    {"TOTAL PH", data.totalPh()},
                    {"BAHIA", data.bahia()},
                    {"HORA INICIO", data.horaInicio()},
                    {"HORA FINAL", data.horaFinal()}
            }, boldFont, normalFont));
            mainWrapper.addCell(leftCol);

            // COLUMNA DERECHA (Tabla Principal)
            PdfPTable prodTable = new PdfPTable(8);
            prodTable.setWidths(new float[]{1.8f, 1.2f, 4.5f, 1.8f, 1f, 0.8f, 0.8f, 1f});

            String[] headers = {"Transporte", "Cod", "Descripción", "Vencimiento", "T.Cjas", "PH", "CAM", "CJ/UN"};
            for (String h : headers) {
                PdfPCell cell = new PdfPCell(new Phrase(h, boldFont));
                cell.setBackgroundColor(grayBg);
                cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                cell.setPadding(4);
                prodTable.addCell(cell);
            }

            Map<String, List<ProductInfo>> grouped = report.getItems().stream()
                    .collect(Collectors.groupingBy(p -> p.getGrupo() != null ? p.getGrupo() : "OTROS"));

            int totalRowsCount = report.getItems().size() + grouped.size() + 1;
            PdfPCell rowSpanCell = new PdfPCell();
            rowSpanCell.setRowspan(totalRowsCount);
            rowSpanCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            rowSpanCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            rowSpanCell.setBackgroundColor(rowBg);
            rowSpanCell.addElement(new Phrase("PLACA\n", normalFont));
            rowSpanCell.addElement(new Phrase(report.getPlacaTransporte() + "\n\n", boldFont));
            rowSpanCell.addElement(new Phrase("GUIA\n", normalFont));
            rowSpanCell.addElement(new Phrase(report.getCodigoTransporte(), normalFont));
            prodTable.addCell(rowSpanCell);

            double gBoxes = 0; int gPallets = 0, gCases = 0, gUnits = 0;

            for (Map.Entry<String, List<ProductInfo>> entry : grouped.entrySet()) {
                double sBoxes = 0; int sPallets = 0, sCases = 0, sUnits = 0;

                for (ProductInfo item : entry.getValue()) {
                    prodTable.addCell(new Phrase(item.getId(), normalFont));
                    prodTable.addCell(new Phrase(item.getNombre().toUpperCase(), boldFont));
                    prodTable.addCell(new Phrase(item.getFechaVencimiento() != null ? item.getFechaVencimiento().toString() : "-", normalFont));

                    var m = item.getMeasurements();
                    int vB = (m.getBoxes() != null) ? m.getBoxes() : 0;
                    int vP = (m.getPallets() != null) ? m.getPallets() : 0;
                    int vC = (m.getCases() != null) ? m.getCases() : 0;
                    int vU = (m.getUnits() != null) ? m.getUnits() : 0;

                    prodTable.addCell(createCenterCell(String.valueOf(vB), normalFont));
                    prodTable.addCell(createCenterCell(vP > 0 ? String.valueOf(vP) : "-", normalFont));
                    prodTable.addCell(createCenterCell(vC > 0 ? String.valueOf(vC) : "-", normalFont));
                    prodTable.addCell(createCenterCell(vU > 0 ? String.valueOf(vU) : "-", normalFont));

                    sBoxes += vB; sPallets += vP; sCases += vC; sUnits += vU;
                }

                // Subtotal
                PdfPCell subtotalLabel = new PdfPCell(new Phrase("SUBTOTAL " + entry.getKey(), boldFont));
                subtotalLabel.setColspan(3);
                subtotalLabel.setHorizontalAlignment(Element.ALIGN_RIGHT);
                subtotalLabel.setVerticalAlignment(Element.ALIGN_MIDDLE);
                subtotalLabel.setBackgroundColor(new Color(243, 244, 246));
                subtotalLabel.setFixedHeight(rowHeight);
                prodTable.addCell(subtotalLabel);

                prodTable.addCell(createCenterCellFixed(String.valueOf((int)sBoxes), boldFont, new Color(243, 244, 246), rowHeight));
                prodTable.addCell(createCenterCellFixed(String.valueOf(sPallets), boldFont, new Color(243, 244, 246), rowHeight));
                prodTable.addCell(createCenterCellFixed(String.valueOf(sCases), boldFont, new Color(243, 244, 246), rowHeight));
                prodTable.addCell(createCenterCellFixed(String.valueOf(sUnits), boldFont, new Color(243, 244, 246), rowHeight));

                gBoxes += sBoxes; gPallets += sPallets; gCases += sCases; gUnits += sUnits;
            }

            // Gran Total
            PdfPCell totalLabel = new PdfPCell(new Phrase("TOTAL GENERAL REPORTE", whiteFont));
            totalLabel.setColspan(3);
            totalLabel.setBackgroundColor(blueHeader);
            totalLabel.setHorizontalAlignment(Element.ALIGN_RIGHT);
            totalLabel.setVerticalAlignment(Element.ALIGN_MIDDLE);
            totalLabel.setFixedHeight(rowHeight);
            prodTable.addCell(totalLabel);

            prodTable.addCell(createCenterCellFixed(String.valueOf((int)gBoxes), whiteFont, blueHeader, rowHeight));
            prodTable.addCell(createCenterCellFixed(String.valueOf(gPallets), whiteFont, blueHeader, rowHeight));
            prodTable.addCell(createCenterCellFixed(String.valueOf(gCases), whiteFont, blueHeader, rowHeight));
            prodTable.addCell(createCenterCellFixed(String.valueOf(gUnits), whiteFont, blueHeader, rowHeight));

            PdfPCell rightColWrapper = new PdfPCell(prodTable);
            rightColWrapper.setBorder(Rectangle.NO_BORDER);
            mainWrapper.addCell(rightColWrapper);

            document.add(mainWrapper);

            // 4. FIRMA
            if (report.getSignatureBase64() != null) {
                document.add(new Paragraph("\n\n"));
                String cleanBase64 = report.getSignatureBase64().contains(",") ?
                        report.getSignatureBase64().split(",")[1] : report.getSignatureBase64();
                byte[] imgBytes = Base64.getDecoder().decode(cleanBase64);
                Image sign = Image.getInstance(imgBytes);
                sign.scaleToFit(100, 50);
                sign.setAlignment(Element.ALIGN_RIGHT);
                document.add(sign);
                Paragraph p = new Paragraph("Firma de Conformidad", normalFont);
                p.setAlignment(Element.ALIGN_RIGHT);
                document.add(p);
            }

            document.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error al generar PDF", e);
        }
    }

    // --- MÉTODOS DE APOYO ---
    private PdfPCell createCleanCell(String text, Font font, int align) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBorder(Rectangle.BOTTOM);
        cell.setHorizontalAlignment(align);
        cell.setPaddingBottom(5);
        return cell;
    }

    private PdfPCell createCenterCell(String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        return cell;
    }

    private PdfPCell createCenterCellFixed(String text, Font font, Color bg, float height) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setBackgroundColor(bg);
        cell.setFixedHeight(height); // Altura fija garantizada
        return cell;
    }

    private PdfPTable crearTablaMiniPDF(String titulo, String[][] filas, Font b, Font n) {
        PdfPTable table = new PdfPTable(2);
        try {
            table.setWidths(new float[]{3f, 1f}); // La etiqueta es más ancha que el valor
        } catch (Exception e) { /* handle */ }

        table.setWidthPercentage(100);

        // Header
        PdfPCell h = new PdfPCell(new Phrase(titulo, FontFactory.getFont(FontFactory.COURIER_BOLD, 8, Color.WHITE)));
        h.setColspan(2);
        h.setBackgroundColor(Color.BLACK);
        h.setHorizontalAlignment(Element.ALIGN_CENTER);
        h.setPadding(3);
        table.addCell(h);

        // Filas dinámicas
        for (String[] f : filas) {
            // Columna 1: El nombre del campo (ej. "SEPARADOR")
            table.addCell(new PdfPCell(new Phrase(f[0], n)));

            // Columna 2: El valor del DTO (Si es null, pone "")
            String valor = (f[1] != null) ? f[1] : "";
            PdfPCell valueCell = new PdfPCell(new Phrase(valor, n));
            valueCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            table.addCell(valueCell);
        }

        return table;
    }
}