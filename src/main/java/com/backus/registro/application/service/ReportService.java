package com.backus.registro.application.service;

import com.backus.registro.domain.model.ProductInfo;
import com.backus.registro.domain.model.Report;
import com.backus.registro.domain.model.Stores;
import com.backus.registro.infrastructure.dto.DashboardSummary;
import com.backus.registro.infrastructure.dto.ReportMetaData;

import java.io.InputStream;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface ReportService {

    List<Report> createFromSac(InputStream inputStream, Stores store);

    Report getReportById(String id);

    Report saveReport(Report report);

    Report confirmReport(String id, String signatureBase64m);

    Report validateReport(String id, Map<String, Boolean> itemList);

    Report generateInternOrder(String id, String order);

    Report startReviewReport(String id);

    byte[] generateReportPdf(String id, ReportMetaData data);

    void deleteReport(String id);

    DashboardSummary getDashboardSummary(LocalDate start, LocalDate end);

    // Lista de una tienda con rango de fechas
    Iterable<Report> getReportsByStore(Stores store, LocalDate start, LocalDate end);

    // Lista global con rango de fechas
    Iterable<Report> getReports(LocalDate start, LocalDate end);
}