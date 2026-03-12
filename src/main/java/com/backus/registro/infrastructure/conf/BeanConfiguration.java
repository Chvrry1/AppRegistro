package com.backus.registro.infrastructure.conf;

import com.backus.registro.application.service.*;
import com.backus.registro.domain.ports.ExcelParserPort;
import com.backus.registro.domain.ports.MasterInfoRepository;
import com.backus.registro.domain.ports.PdfGeneratorPort;
import com.backus.registro.domain.ports.ReportRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

    @Bean
    public MasterInfoService masterInfoService(
            MasterInfoRepository masterInfoRepository,
            ExcelParserPort excelParserPort
    ) {
        return new MasterInfoApplicationService(masterInfoRepository, excelParserPort);
    }

    @Bean
    public ReportService reportService(
            ReportRepository reportRepository,
            ReportNotificationPort notificationPort,
            ExcelParserPort excelParserPort,
            PdfGeneratorPort pdfGeneratorPort,
            MasterInfoRepository masterInfoRepository) {
        return new ReportApplicationService(
                reportRepository,
                notificationPort,
                excelParserPort,
                pdfGeneratorPort,
                masterInfoRepository
        );
    }
}

