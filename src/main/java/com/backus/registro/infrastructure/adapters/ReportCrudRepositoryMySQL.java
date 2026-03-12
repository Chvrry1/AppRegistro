package com.backus.registro.infrastructure.adapters;

import com.backus.registro.domain.model.ReportStatus;
import com.backus.registro.domain.model.Stores;
import com.backus.registro.infrastructure.entity.ReportEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ReportCrudRepositoryMySQL extends JpaRepository<ReportEntity, String> {
    List<ReportEntity> findByCreateAtBetween(LocalDate start, LocalDate end);

    List<ReportEntity> findByStoreAndCreateAtBetween(Stores store, LocalDate start, LocalDate end);

    Optional<ReportEntity> findByCodigoTransporte(String codigo);
}