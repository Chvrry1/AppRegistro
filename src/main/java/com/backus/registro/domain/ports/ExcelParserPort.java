package com.backus.registro.domain.ports;

import com.backus.registro.domain.model.MasterProductInfo;
import com.backus.registro.domain.model.ProductInfo;
import com.backus.registro.domain.model.Report;
import com.backus.registro.domain.model.Stores;

import java.io.InputStream;
import java.util.List;

public interface ExcelParserPort {
    List<Report>  parseReport(InputStream inputStream, Stores store);

    List<MasterProductInfo> parseMaster(InputStream inputStream);
}
