package com.backus.registro.infrastructure.rest.controller;

import com.backus.registro.application.service.ReportService;
import com.backus.registro.domain.model.ProductInfo;
import com.backus.registro.domain.model.Report;
import com.backus.registro.domain.model.Stores;
import com.backus.registro.infrastructure.dto.ConfirmRequest;
import com.backus.registro.infrastructure.dto.DashboardSummary;
import com.backus.registro.infrastructure.dto.ReportMetaData;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/dashboard/summary")
    public ResponseEntity<DashboardSummary> getDashboardSummary(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return ResponseEntity.ok(reportService.getDashboardSummary(start, end));
    }

    @PostMapping("/import/{store}")
    public ResponseEntity<List<Report>> createFromSac(
            @RequestParam("file") MultipartFile file,
            @PathVariable Stores store) throws Exception {
        return ResponseEntity.ok(reportService.createFromSac(file.getInputStream(), store));
    }

    @GetMapping("/store/{store}")
    public ResponseEntity<Iterable<Report>> getByStore(
            @PathVariable Stores store,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end
    ) {
        return ResponseEntity.ok(reportService.getReportsByStore(store, start, end));
    }

    @GetMapping
    public ResponseEntity<Iterable<Report>> getReports(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end
    ) {
        return ResponseEntity.ok(reportService.getReports(start, end));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Report> getById(@PathVariable String id) {
        return ResponseEntity.ok(reportService.getReportById(id));
    }

    @PostMapping
    public ResponseEntity<Report> save(@RequestBody Report report) {
        return ResponseEntity.ok(reportService.saveReport(report));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        reportService.deleteReport(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/start-review")
    public ResponseEntity<Report> startReview(@PathVariable String id) {
        return ResponseEntity.ok(reportService.startReviewReport(id));
    }

    @PatchMapping("/{id}/validate")
    public ResponseEntity<Report> validateReport(
            @PathVariable String id,
            @RequestBody Map<String, Boolean> itemList
    ) {
        return ResponseEntity.ok(reportService.validateReport(id, itemList));
    }

    @PatchMapping("/{id}/intern-order")
    public ResponseEntity<Report> generateInternOrder(
            @PathVariable String id,
            @RequestBody String order // O un DTO si prefieres un JSON {"order": "..."}
    ) {
        return ResponseEntity.ok(reportService.generateInternOrder(id, order));
    }

    @PatchMapping("/{id}/confirm")
    public ResponseEntity<Report> confirm(
            @PathVariable String id,
            @RequestBody ConfirmRequest request
    ) {
        return ResponseEntity.ok(reportService.confirmReport(id, request.signature()));
    }

    @PostMapping("/{id}/pdf")
    public ResponseEntity<byte[]> getReportPdf(
            @PathVariable String id,
            @RequestBody ReportMetaData metaData) {

        byte[] pdf = reportService.generateReportPdf(id, metaData);

        return ResponseEntity.ok()
                .header("Content-Type", "application/pdf")
                .header("Content-Disposition", "inline; filename=\"reporte-" + id + ".pdf\"")
                .body(pdf);
    }
}