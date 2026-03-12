package com.backus.registro.infrastructure.rest.mapper;

import com.backus.registro.domain.model.MasterProductInfo;
import com.backus.registro.domain.model.Stores;
import com.backus.registro.infrastructure.entity.MasterInfoDetailEntity;
import com.backus.registro.infrastructure.entity.MasterInfoEntity;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class MasterInfoMapper {

    // 1. Domain -> Entity
    public MasterInfoEntity toEntity(MasterProductInfo domain) {
        if (domain == null) return null;

        List<MasterInfoDetailEntity> details = domain.getMasterProductDetails().stream()
                .map(this::mapDetailToEntity)
                .collect(Collectors.toList());

        // El constructor de MasterInfoEntity ya se encarga de setear el 'this' a cada detalle
        return new MasterInfoEntity(
                domain.getStore().name(),
                details
        );
    }

    // 2. Entity -> Domain
    public MasterProductInfo toDomain(MasterInfoEntity entity) {
        if (entity == null) return null;

        List<MasterProductInfo.MasterProductDetail> details = entity.getDetails().stream()
                .map(this::mapEntityToDetailDomain)
                .collect(Collectors.toList());

        return new MasterProductInfo(
                details,
                Stores.valueOf(entity.getStore())
        );
    }

    // --- MÉTODOS DE SOPORTE ---

    private MasterInfoDetailEntity mapDetailToEntity(MasterProductInfo.MasterProductDetail domainDetail) {
        MasterInfoDetailEntity entityDetail = new MasterInfoDetailEntity();
        entityDetail.setIdProducto(domainDetail.getIdProducto());
        entityDetail.setNombreProducto(domainDetail.getNombreProducto());

        entityDetail.setBoxesPerCases(domainDetail.getBoxesPerCases() != null ?
                domainDetail.getBoxesPerCases().toString() : null);
        entityDetail.setBoxesPerPallets(domainDetail.getBoxesPerPallets() != null ?
                domainDetail.getBoxesPerPallets().toString() : null);

        // ¡TE FALTABA ESTO!
        entityDetail.setFechaVencimiento(domainDetail.getFechaVencimiento()); // Asegúrate que la entidad reciba Integer
        entityDetail.setGrupo(domainDetail.getGrupo());

        return entityDetail;
    }

    private MasterProductInfo.MasterProductDetail mapEntityToDetailDomain(MasterInfoDetailEntity entityDetail) {
        return MasterProductInfo.MasterProductDetail.builder()
                .idProducto(entityDetail.getIdProducto())
                .nombreProducto(entityDetail.getNombreProducto())
                .boxesPerCases(Integer.valueOf(entityDetail.getBoxesPerCases()))
                .boxesPerPallets(Integer.valueOf(entityDetail.getBoxesPerPallets()))
                .fechaVencimiento(entityDetail.getFechaVencimiento())
                .grupo(entityDetail.getGrupo())
                .build();
    }

    private Integer parseSafeInt(String value) {
        if (value == null || value.isEmpty()) return null;
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}