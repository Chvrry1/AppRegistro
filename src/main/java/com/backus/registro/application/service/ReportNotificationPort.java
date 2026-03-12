package com.backus.registro.application.service;

public interface ReportNotificationPort {
    void notifyReport(ReportConfirmedEvent event);
}

