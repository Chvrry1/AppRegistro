package com.backus.registro.domain.ports;

import com.backus.registro.domain.model.Report;
import com.backus.registro.infrastructure.dto.ReportMetaData;

public interface PdfGeneratorPort {
    byte[] generate(Report report, ReportMetaData data);
}
