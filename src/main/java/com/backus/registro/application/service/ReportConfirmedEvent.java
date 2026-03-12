package com.backus.registro.application.service;

import com.backus.registro.domain.model.Stores;

public record ReportConfirmedEvent (String reportId, Stores store){
}
