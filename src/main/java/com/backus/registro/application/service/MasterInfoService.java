package com.backus.registro.application.service;

import com.backus.registro.domain.model.MasterProductInfo;
import com.backus.registro.domain.model.Stores;

import java.io.InputStream;

public interface MasterInfoService {
    void deleteByStore(Stores store);
    MasterProductInfo save(MasterProductInfo masterProductInfo);
    MasterProductInfo getByStore(Stores store);
    void importMasterFile(InputStream inputStream);
}
