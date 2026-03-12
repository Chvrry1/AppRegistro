package com.backus.registro.infrastructure.adapters;

import com.backus.registro.domain.model.Report;
import com.backus.registro.domain.model.ReportStatus;
import com.backus.registro.domain.model.Stores;
import com.backus.registro.domain.ports.ReportRepository;
import com.backus.registro.infrastructure.entity.ReportEntity;
import com.backus.registro.infrastructure.rest.mapper.ReportMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
@Repository
@RequiredArgsConstructor
public class ReportRepositoryMySQL implements ReportRepository {

    private final ReportCrudRepositoryMySQL repositoryMySQL;
    private final ReportMapper reportMapper;

    @Override
    public List<Report> findByStoreAndDateRange(Stores store, LocalDate start, LocalDate end) {
        // Buscamos en el rango usando el JpaRepository
        List<ReportEntity> entities = repositoryMySQL.findByStoreAndCreateAtBetween(store, start, end);
        return entities.stream()
                .map(reportMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Report> getReportById(String id) {
        // Cambiado para devolver el Optional correctamente sin lanzar excepción aquí
        return repositoryMySQL.findById(id)
                .map(reportMapper::toDomain);
    }

    @Override
    public Report saveReport(Report report) {
        ReportEntity reportEntity = reportMapper.toEntity(report);
        ReportEntity saved = repositoryMySQL.save(reportEntity);
        return reportMapper.toDomain(saved);
    }

    @Override
    public void deleteReport(String id) {
        // Verificamos existencia antes de borrar para evitar errores 500
        if (repositoryMySQL.existsById(id)) {
            repositoryMySQL.deleteById(id);
        }
    }

    @Override
    public Optional<Report> findByCodigoTransporte(String codigo) {
        return repositoryMySQL.findByCodigoTransporte(codigo)
                .map(reportMapper::toDomain);
    }

    @Override
    public List<Report> findAllByDateRange(LocalDate start, LocalDate end) {
        // Útil para el Dashboard: no traemos "todo", solo lo relevante al rango
        List<ReportEntity> entities = repositoryMySQL.findByCreateAtBetween(start, end);
        return entities.stream()
                .map(reportMapper::toDomain)
                .toList();
    }
}