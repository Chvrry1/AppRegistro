package com.backus.registro.application.service;

import com.backus.registro.domain.model.MasterProductInfo;
import com.backus.registro.domain.model.Stores;
import com.backus.registro.domain.ports.ExcelParserPort;
import com.backus.registro.domain.ports.MasterInfoRepository;
import lombok.RequiredArgsConstructor;

import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RequiredArgsConstructor
public class MasterInfoApplicationService implements MasterInfoService{

    private final MasterInfoRepository masterInfoRepository;
    private final ExcelParserPort excelParserPort;

    @Override
    public void deleteByStore(Stores store) {
        masterInfoRepository.deleteByStore(store);
    }

    @Override
    public MasterProductInfo save(MasterProductInfo masterProductInfo) {
        return masterInfoRepository.save(masterProductInfo);
    }

    @Override
    public MasterProductInfo getByStore(Stores store) {
        return masterInfoRepository.getByStore(store)
                .orElseThrow();
    }

    @Override
    public void importMasterFile(InputStream inputStream) {
        // El adaptador (infra) hace el trabajo sucio de leer el Excel
        List<MasterProductInfo> masters = excelParserPort.parseMaster(inputStream);

        if (masters == null || masters.isEmpty()) {
            throw new RuntimeException("Archivo maestro vacío o sin hojas válidas");
        }

        // 2. Procesamos cada MasterProductInfo (cada tienda)
        masters.forEach(master -> {
            // Obtenemos el Store del objeto (asumiendo que es un Enum o String compatible)
            Stores storeEnum = master.getStore();

            // Regla de negocio: Limpiar lo anterior de esa tienda antes de guardar
            masterInfoRepository.deleteByStore(storeEnum);

            // Guardar el nuevo maestro
            masterInfoRepository.save(master);
        });
    }
}
