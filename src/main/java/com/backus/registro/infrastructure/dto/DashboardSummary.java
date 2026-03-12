package com.backus.registro.infrastructure.dto;

import com.backus.registro.domain.model.Report;
import com.backus.registro.domain.model.ReportStatus;

import java.util.List;
import java.util.Map;

public record DashboardSummary(
        long pending,
        long validated,
        long dispatched,
        long internOrder,
        Map<String, Map<ReportStatus, Long>> statusByStore,
        List<Report> recent
) {}