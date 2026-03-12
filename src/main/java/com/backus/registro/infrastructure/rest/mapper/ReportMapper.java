package com.backus.registro.infrastructure.rest.mapper;

import com.backus.registro.domain.model.*;
import com.backus.registro.infrastructure.entity.*;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Component
public class ReportMapper {

    // 1. Entity -> Domain
    public Report toDomain(ReportEntity entity) {
        if (entity == null) return null;

        List<ProductInfo> items = entity.getDetails().stream()
                .map(this::mapDetailToProductInfo)
                .collect(Collectors.toList());

        return new Report(
                entity.getId(),
                entity.getStore(),
                entity.getCodigoTransporte(),
                entity.getPlacaTransporte(),
                entity.getCreateAt(),
                entity.getStatus(),
                items,
                entity.getSignatureBase64(),
                entity.getOrderCode()
        );
    }

    // 2. List<Entity> -> List<Domain>
    public List<Report> toDomain(Iterable<ReportEntity> entities) {
        if (entities == null) return List.of();
        return StreamSupport.stream(entities.spliterator(), false)
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    // 3. Domain -> Entity
    public ReportEntity toEntity(Report domain) {
        if (domain == null) return null;

        List<ReportDetailEntity> details = domain.getItems().stream()
                .map(this::mapProductToDetailEntity)
                .collect(Collectors.toList());

        // 🚩 ASEGÚRATE DE ESTO: El primer parámetro DEBE ser domain.getId()
        ReportEntity entity = new ReportEntity(
                domain.getId(),
                domain.getCodigoTransporte(),
                domain.getPlacaTransporte(),
                domain.getStore(),
                domain.getSignatureBase64(),
                domain.getCreatedAt(),
                domain.getOrderCode(),
                domain.getStatus(),
                details
        );

        return entity;
    }

    // --- MÉTODOS PRIVADOS DE AYUDA (Para no ensuciar los principales) ---

    private ProductInfo mapDetailToProductInfo(ReportDetailEntity detail) {
        ProductQuantity qty = ProductQuantity.builder()
                .units(detail.getUnits())
                .boxes(detail.getBoxes())
                .pallets(detail.getPallets())
                .cases(detail.getCases())
                .build();

        return ProductInfo.builder()
                .id(detail.getProductId())
                .nombre(detail.getNombre())
                .fechaVencimiento(detail.getFechaVencimiento())
                .grupo(detail.getGrupo())
                .via(detail.getVia())
                .CA(detail.getCa())
                .measurements(qty)
                .reviewed(detail.isReviewed())
                .build();
    }

    private ReportDetailEntity mapProductToDetailEntity(ProductInfo info) {
        ReportDetailEntity detail = new ReportDetailEntity();
        detail.setProductId(info.getId());
        detail.setNombre(info.getNombre());
        detail.setFechaVencimiento(info.getFechaVencimiento());
        detail.setGrupo(info.getGrupo());
        detail.setVia(info.getVia());
        detail.setCa(info.getCA());
        detail.setReviewed(info.isReviewed());

        if (info.getMeasurements() != null) {
            detail.setUnits(info.getMeasurements().getUnits());
            detail.setBoxes(info.getMeasurements().getBoxes());
            detail.setPallets(info.getMeasurements().getPallets());
            detail.setCases(info.getMeasurements().getCases());
        }
        return detail;
    }
}