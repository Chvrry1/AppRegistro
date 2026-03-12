package com.backus.registro.infrastructure.adapters.excel;

import com.backus.registro.domain.model.*;
import com.backus.registro.domain.ports.ExcelParserPort;
import com.backus.registro.domain.ports.MasterInfoRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;

@Component
@RequiredArgsConstructor
public class SacExcelAdapter implements ExcelParserPort {

    @Override
    public List<Report> parseReport(InputStream inputStream, Stores store) {
        byte[] bytes;
        try {
            bytes = inputStream.readAllBytes();
        } catch (IOException e) {
            throw new RuntimeException("No se pudo leer el archivo");
        }

        try {
            return parseAsExcel(new ByteArrayInputStream(bytes), store);
        } catch (Exception e) {
            return parseAsFlatText(new ByteArrayInputStream(bytes), store);
        }
    }

    private List<Report> parseAsExcel(InputStream is, Stores store) throws Exception {
        // Mapa para agrupar: Key = "Placa-Codigo", Value = Report
        Map<String, Report> reportesMap = new LinkedHashMap<>();

        try (Workbook workbook = WorkbookFactory.create(is)) {
            Sheet sheet = workbook.getSheetAt(0);
            DataFormatter fmt = new DataFormatter();

            for (int i = 8; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                // Extraer datos de las celdas
                String id = fmt.formatCellValue(row.getCell(15)).trim();
                String nombre = fmt.formatCellValue(row.getCell(16)).trim();
                String placa = fmt.formatCellValue(row.getCell(9)).trim();
                String codTransp = fmt.formatCellValue(row.getCell(1)).trim();
                String boxesStr = fmt.formatCellValue(row.getCell(17));

                if (id.isEmpty()) continue; // Validar que no sea fila vacía

                String key = placa + "-" + codTransp;

                // 1. Obtener o crear el reporte para esta placa/transporte
                Report report = reportesMap.computeIfAbsent(key, k -> {
                    Report newReport = new Report(store, new ArrayList<>()); // Genera UUID + Status PENDING
                    newReport.setCodigoTransporte(codTransp);
                    newReport.setPlacaTransporte(placa);
                    return newReport;
                });

                Optional<ProductInfo> existingProduct = report.getItems().stream()
                        .filter(p -> p.getId().equals(id))
                        .findFirst();

                if (existingProduct.isPresent()) {
                    int currentBoxes = existingProduct.get().getMeasurements().getBoxes();
                    existingProduct.get().setMeasurements(ProductQuantity.builder()
                            .boxes(currentBoxes + parseInteger(boxesStr))
                            .build());
                } else {
                    report.getItems().add(buildProduct(id, nombre, boxesStr));
                }
            }
        }
        return new ArrayList<>(reportesMap.values());
    }

    private List<Report> parseAsFlatText(InputStream is, Stores store) {
        Map<String, Report> reportesMap = new LinkedHashMap<>();
        Scanner scanner = new Scanner(is, StandardCharsets.UTF_16);
        int rowCount = 0;

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            rowCount++;
            if (rowCount <= 8) continue;

            String[] cols = line.split("\\t");
            if (cols.length < 18) continue;

            String id = cols[15].trim();
            String nom = cols[16].trim();
            String placa = cols[9].trim();
            String codTransp = cols[1].trim();
            int newBoxes = parseInteger(cols[17]);

            String key = placa + "-" + codTransp;

            // 1. Agrupar por reporte (Transporte/Placa)
            Report report = reportesMap.computeIfAbsent(key, k -> {
                Report newReport = new Report(store, new ArrayList<>());
                newReport.setCodigoTransporte(codTransp);
                newReport.setPlacaTransporte(placa);
                return newReport;
            });

            // 2. Agrupar por producto dentro del reporte y SUMAR
            Optional<ProductInfo> existingProduct = report.getItems().stream()
                    .filter(p -> p.getId().equals(id))
                    .findFirst();

            if (existingProduct.isPresent()) {
                // Si el producto ya existe en este reporte, sumamos las cajas
                ProductInfo p = existingProduct.get();
                int currentBoxes = (p.getMeasurements() != null) ? p.getMeasurements().getBoxes() : 0;

                p.setMeasurements(ProductQuantity.builder()
                        .boxes(currentBoxes + newBoxes)
                        .build());
            } else {
                // Si es la primera vez que vemos el producto en este reporte
                report.getItems().add(buildProduct(id, nom, String.valueOf(newBoxes)));
            }
        }
        return new ArrayList<>(reportesMap.values());
    }
    // Método auxiliar para no repetir código de creación
    private ProductInfo buildProduct(String id, String nom, String boxes) {
        return ProductInfo.builder()
                .id(id.trim())
                .nombre(nom.trim())
                .measurements(ProductQuantity.builder()
                        .boxes(parseInteger(boxes))
                        .build())
                .build();
    }

    private int parseInteger(String value) {
        if (value == null || value.trim().isEmpty()) return 0;
        try {
            // Primero a Double por si trae decimales (.0), luego a int
            return (int) Double.parseDouble(value.trim().replaceAll(",", ""));
        } catch (Exception e) {
            System.out.println("❌ Error parseando número en: [" + value + "]");
            return 0;
        }
    }
    @Override
    public List<MasterProductInfo> parseMaster(InputStream inputStream) {
        List<MasterProductInfo> totalDetails = new ArrayList<>();

        try (Workbook workbook = WorkbookFactory.create(inputStream)) {
            // Iteramos todas las hojas del Excel
            for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
                Sheet sheet = workbook.getSheetAt(i);
                String sheetName = sheet.getSheetName().toUpperCase();

                // Buscamos si el nombre de la hoja coincide con algún Store del Enum
                Optional<Stores> storeMatch = Arrays.stream(Stores.values())
                        .filter(s -> sheetName.equals("MAESTRO-"+s.name()))
                        .findFirst();

                storeMatch.ifPresent(stores -> totalDetails.add(extractDetailsFromSheet(sheet, stores)));
            }
        } catch (Exception e) {
            throw new RuntimeException("Error procesando Excel Maestro", e);
        }
        return totalDetails;
    }

    private MasterProductInfo extractDetailsFromSheet(Sheet sheet, Stores store) {
        List<MasterProductInfo.MasterProductDetail> details = new ArrayList<>();
        DataFormatter formatter = new DataFormatter();

        // Debug: ¿Cuántas filas detecta POI?
        int lastRow = sheet.getLastRowNum();

        for (int i = 1; i <= lastRow; i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            if (i == 1) {
                for (int c = 0; c < row.getLastCellNum(); c++) {
                    System.out.println("Columna " + c + ": " + getVal(row.getCell(c), formatter));
                }
            }

            String idProd = getVal(row.getCell(0), formatter);

            if (idProd.isEmpty()) continue;

            try {
                // DEBUG: Vamos a ver qué hay en esas celdas antes de parsear
                String rawFecha = getVal(row.getCell(5), formatter);
                String rawGrupo = getVal(row.getCell(9), formatter);

                details.add(MasterProductInfo.MasterProductDetail.builder()
                        .idProducto(idProd)
                        .nombreProducto(getVal(row.getCell(1), formatter))
                        .boxesPerCases(parseSafeInt(getVal(row.getCell(2), formatter)))
                        .boxesPerPallets(parseSafeInt(getVal(row.getCell(3), formatter)))
                        .fechaVencimiento(parseSafeInt(rawFecha)) // Si es 0, sumará 0 días
                        .grupo(rawGrupo.isEmpty() ? "SIN GRUPO" : rawGrupo) // Para que no sea null
                        .build());
            } catch (Exception e) {
                System.err.println("Error parseando fila " + i + ": " + e.getMessage());
            }
        }

        return new MasterProductInfo(details, store);
    }

    private String getVal(Cell cell, DataFormatter df) {
        return cell == null ? "" : df.formatCellValue(cell).trim();
    }

    private String limpiar(String s) {
        return s == null ? "" : s.replace("\"", "").trim();
    }

    private int parseSafeInt(String s) {
        try { return Integer.parseInt(s.replaceAll("[^0-9]", "")); }
        catch (Exception e) { return 0; }
    }
}