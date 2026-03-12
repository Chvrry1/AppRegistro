package com.backus.registro.domain.model;

import jakarta.persistence.criteria.CriteriaBuilder;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

import java.time.LocalDate;
import java.util.List;

@Getter
@RequiredArgsConstructor
@ToString
public class MasterProductInfo {

    public final List<MasterProductDetail> masterProductDetails;
    public final Stores store;

    @Getter
    @Builder
    @ToString
    public static class MasterProductDetail{
        public final String idProducto;
        public final String nombreProducto;
        public final Integer boxesPerCases;
        public final Integer boxesPerPallets;
        public final Integer fechaVencimiento;
        public final String grupo;
    }
}