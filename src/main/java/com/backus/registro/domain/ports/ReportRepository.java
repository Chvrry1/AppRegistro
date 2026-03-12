package com.backus.registro.domain.ports;

import com.backus.registro.domain.model.Report;
import com.backus.registro.domain.model.Stores;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ReportRepository {
    // Ahora filtrado por tienda Y rango de fechas
    List<Report> findByStoreAndDateRange(Stores store, LocalDate start, LocalDate end);

    // El findAll también debería estar restringido para el Dashboard
    List<Report> findAllByDateRange(LocalDate start, LocalDate end);

    Optional<Report> getReportById(String id);
    Report saveReport(Report report);
    void deleteReport(String id);

    Optional<Report> findByCodigoTransporte(String codigo);

}
