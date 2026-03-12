package com.backus.registro.application.service;

import com.backus.registro.domain.exception.DomainException;
import com.backus.registro.domain.model.*;
import com.backus.registro.domain.ports.MasterInfoRepository;
import com.backus.registro.domain.ports.ReportRepository;
import com.backus.registro.domain.ports.ExcelParserPort; // NUEVO
import com.backus.registro.domain.ports.PdfGeneratorPort; // NUEVO
import com.backus.registro.infrastructure.dto.DashboardSummary;
import com.backus.registro.infrastructure.dto.ReportMetaData;
import lombok.RequiredArgsConstructor;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class ReportApplicationService implements ReportService {

    private final ReportRepository reportRepository;
    private final ReportNotificationPort notificationPort;
    private final ExcelParserPort excelParserPort; // Inyectado
    private final PdfGeneratorPort pdfGeneratorPort; // Inyectado
    private final MasterInfoRepository masterInfoRepository;

    @Override
    public List<Report> createFromSac(InputStream inputStream, Stores store) {
        // 1. Obtener la data cruda del Excel (solo IDs y totales de cajas)
        List<Report> reports = excelParserPort.parseReport(inputStream, store);

        // 2. Obtener la Data Maestra de la tienda para los cálculos
        List<MasterProductInfo.MasterProductDetail> masterDetails =
                masterInfoRepository.getByStore(store)
                        .orElseThrow(() -> new RuntimeException("No existe data maestra para " + store))
                        .getMasterProductDetails();

        // 3. ENRIQUECER Y CALCULAR (Lógica de Negocio)
        List<Report> savedReports = new ArrayList<>();

        for (Report report : reports) {

            String codigo = report.getCodigoTransporte();
            boolean skipReport = false;

            if (codigo != null && !codigo.isEmpty()) {
                // Buscamos si ya existe
                Optional<Report> existingOpt = reportRepository.findByCodigoTransporte(codigo);

                if (existingOpt.isPresent()) {
                    Report existing = existingOpt.get();

                    // --- VALIDACIÓN DE SEGURIDAD ---
                    // Si ya fue despachado o ya tiene orden, NO lo tocamos
                    if (existing.getStatus() == ReportStatus.DISPATCHED || existing.getStatus() == ReportStatus.WITH_INTERN_ORDER ||
                            (existing.getOrderCode() != null && !existing.getOrderCode().isEmpty())) {

                        skipReport = true;
                    } else {
                        // Si está en PENDING o VALIDATED (sin orden), se puede sobrescribir
                        reportRepository.deleteReport(existing.getId());
                    }
                }
            }

            if (skipReport) continue;

            // Enriquecemos los items de este reporte específico
            report.getItems().forEach(item -> {
                masterDetails.stream()
                        .filter(m -> m.getIdProducto().equals(item.getId()))
                        .findFirst()
                        .ifPresent(m -> {
                            // Actualizamos nombre y datos desde el maestro
                            item.setNombre(m.getNombreProducto());

                            if (m.getFechaVencimiento() != null) {
                                item.setFechaVencimiento(LocalDate.now().plusDays(m.getFechaVencimiento()));
                            }

                            item.setGrupo(m.getGrupo());
                            item.setMeasurements(calculateLinearQuantity(item.getMeasurements().getBoxes(), m));
                        });
            });

            report.setCreatedAt(LocalDate.now());

            // 4. Guardar el reporte individual en la base de datos
            Report saved = reportRepository.saveReport(report);

            // 5. Notificar el guardado de este reporte
            notificationPort.notifyReport(new ReportConfirmedEvent(saved.getId(), saved.getStore()));

            savedReports.add(saved);
        }

        // Retornamos la lista de reportes procesados
        return savedReports;
    }

    private ProductQuantity calculateLinearQuantity(int totalCajas, MasterProductInfo.MasterProductDetail master) {
        // Si la data maestra está mal o no tiene factores de conversión, devolvemos el total tal cual
        if (master.getBoxesPerPallets() == null || master.getBoxesPerPallets() <= 1 || master.getBoxesPerCases() == null) {
            return ProductQuantity.builder()
                    .boxes(totalCajas) // Mantenemos el total aquí
                    .units(0)
                    .cases(0)
                    .pallets(0)
                    .build();
        }

        int pallets = totalCajas / master.getBoxesPerPallets();
        int restoPallet = totalCajas % master.getBoxesPerPallets();

        // Evitamos división por cero si boxesPerCases es 0 por error en DB
        int boxesPerCase = master.getBoxesPerCases() > 0 ? master.getBoxesPerCases() : 1;
        int cases = restoPallet / boxesPerCase;
        int boxesSueltas = restoPallet % boxesPerCase;

        return ProductQuantity.builder()
                .boxes(totalCajas)
                .pallets(pallets)
                .cases(cases)
                .units(boxesSueltas)
                .build();
    }

    @Override
    public Report confirmReport(String id, String signatureBase64) {

        // 1. Buscamos el reporte
        Report report = reportRepository.getReportById(id)
                .orElseThrow(() -> new RuntimeException("Reporte no encontrado"));

        // 2. Cambiamos estado y seteamos la firma en el objeto de Dominio
        // Esto es importante para que cuando se genere el PDF, la firma ya esté ahí
        report.dispatchReport(signatureBase64);

        // 3. Persistimos el cambio de estado y la firma
        Report savedReport = reportRepository.saveReport(report);

        // 4. Notificamos (WebSockets)
        notificationPort.notifyReport(new ReportConfirmedEvent(savedReport.getId(), savedReport.getStore()));

        return savedReport;
    }

    @Override
    public Report validateReport(String id, Map<String, Boolean> itemList) {
        // 1. Buscamos el reporte
        Report report = reportRepository.getReportById(id)
                .orElseThrow(() -> new RuntimeException("Reporte no encontrado"));

        // 2. Cambiamos estado y seteamos la firma en el objeto de Dominio
        // Esto es importante para que cuando se genere el PDF, la firma ya esté ahí
        report.validateReport(itemList);

        // 3. Persistimos el cambio de estado y la firma
        Report savedReport = reportRepository.saveReport(report);

        // 4. Notificamos (WebSockets)
        notificationPort.notifyReport(new ReportConfirmedEvent(savedReport.getId(), savedReport.getStore()));

        return savedReport;
    }

    @Override
    public Report generateInternOrder(String id, String order) {
        // 1. Buscamos el reporte
        Report report = reportRepository.getReportById(id)
                .orElseThrow(() -> new RuntimeException("Reporte no encontrado"));

        // 2. Cambiamos estado y seteamos la firma en el objeto de Dominio
        // Esto es importante para que cuando se genere el PDF, la firma ya esté ahí
        report.generateInternOrder(order);

        // 3. Persistimos el cambio de estado y la firma
        Report savedReport = reportRepository.saveReport(report);

        // 4. Notificamos (WebSockets)
        notificationPort.notifyReport(new ReportConfirmedEvent(savedReport.getId(), savedReport.getStore()));

        return savedReport;
    }

    @Override
    public Report getReportById(String id) {
        return reportRepository.getReportById(id).orElseThrow();
    }

    @Override
    public Report saveReport(Report report) {
        Report saved = reportRepository.saveReport(report);
        notificationPort.notifyReport(new ReportConfirmedEvent(saved.getId(), saved.getStore()));
        return saved;
    }

    @Override
    public Report startReviewReport(String id) {
        Report report = reportRepository.getReportById(id).orElseThrow();
        report.startReview();
        return reportRepository.saveReport(report);
    }

    @Override
    public byte[] generateReportPdf(String id, ReportMetaData data) {
        // --- DEBUG LOG: ENTRADA DE METADATA ---
        System.out.println("======= GENERANDO PDF - DATA RECIBIDA =======");
        System.out.println("Reporte ID: " + id);
        if (data != null) {
            System.out.println("Separador: " + data.separador());
            System.out.println("PH Mass: " + data.phMass());
            System.out.println("Bahia: " + data.bahia());
            System.out.println("Hora Inicio: " + data.horaInicio());
            System.out.println("Hora Final: " + data.horaFinal());
            // Agrega aquí los demás campos que necesites rastrear
        } else {
            System.out.println("⚠️ ALERTA: ReportMetaData llegó NULL al servicio");
        }
        System.out.println("=============================================");

        // 1. Obtenemos el reporte de la DB
        Report report = reportRepository.getReportById(id)
                .orElseThrow(() -> new RuntimeException("Reporte no encontrado para generar PDF"));

        // --- DEBUG LOG: FIRMA ---
        if (report.getSignatureBase64() != null && !report.getSignatureBase64().isEmpty()) {
            System.out.println("✅ Firma encontrada. Longitud: " + report.getSignatureBase64().length());
        } else {
            System.out.println("❌ ADVERTENCIA: El reporte no tiene firma guardada.");
        }

        try {
            byte[] pdfBytes = pdfGeneratorPort.generate(report, data);
            System.out.println("📄 PDF generado exitosamente. Tamaño: " + pdfBytes.length + " bytes");
            return pdfBytes;
        } catch (Exception e) {
            // Logueamos el error completo para no perder el rastro
            System.err.println("🔥 ERROR AL GENERAR PDF: " + e.getMessage());
            reportRepository.saveReport(report);
            throw new RuntimeException(e);
        }
    }

    @Override
    public DashboardSummary getDashboardSummary(LocalDate start, LocalDate end) {
        // Si no vienen fechas, por defecto los últimos 30 días
        LocalDate startDate = (start != null) ? start : LocalDate.now().minusDays(30);
        LocalDate endDate = (end != null) ? end : LocalDate.now();

        List<Report> allReports = reportRepository.findAllByDateRange(startDate, endDate);

        long pending = countByStatus(allReports, ReportStatus.PENDING);
        long validated = countByStatus(allReports, ReportStatus.VALIDATED);
        long dispatched = countByStatus(allReports, ReportStatus.DISPATCHED);
        long internOrder = countByStatus(allReports, ReportStatus.WITH_INTERN_ORDER);

        Map<String, Map<ReportStatus, Long>> statusByStore = allReports.stream()
                .collect(Collectors.groupingBy(
                        r -> r.getStore().name(),
                        Collectors.groupingBy(
                                Report::getStatus,
                                Collectors.counting()
                        )
                ));

        List<Report> recent = allReports.stream()
                .sorted(Comparator.comparing(Report::getCreatedAt).reversed())
                .limit(5)
                .toList();

        return new DashboardSummary(pending, validated, dispatched, internOrder, statusByStore, recent);
    }

    @Override
    public Iterable<Report> getReportsByStore(Stores store, LocalDate start, LocalDate end) {
        if (store == null) throw new IllegalArgumentException("La tienda es obligatoria");

        LocalDate startDate = (start != null) ? start : LocalDate.now().minusDays(30);
        LocalDate endDate = (end != null) ? end : LocalDate.now();

        return reportRepository.findByStoreAndDateRange(store, startDate, endDate);
    }

    @Override
    public Iterable<Report> getReports(LocalDate start, LocalDate end) {
        LocalDate startDate = (start != null) ? start : LocalDate.now().minusDays(30);
        LocalDate endDate = (end != null) ? end : LocalDate.now();

        return reportRepository.findAllByDateRange(startDate, endDate);
    }

    // Método auxiliar para limpiar el código
    private long countByStatus(List<Report> reports, ReportStatus status) {
        return reports.stream()
                .filter(r -> r.getStatus() == status)
                .count();
    }

    @Override
    public void deleteReport(String id) {
        reportRepository.deleteReport(id);
    }
}