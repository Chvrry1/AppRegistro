package com.backus.registro.domain.ports;

import com.backus.registro.domain.model.MasterProductInfo;
import com.backus.registro.domain.model.Stores;

import java.util.Optional;

public interface MasterInfoRepository {
    void deleteByStore(Stores store);
    MasterProductInfo save(MasterProductInfo masterProductInfo);
    Optional<MasterProductInfo> getByStore(Stores store);
}
