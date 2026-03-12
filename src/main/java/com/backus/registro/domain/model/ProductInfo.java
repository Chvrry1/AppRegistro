package com.backus.registro.domain.model;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@Builder
@AllArgsConstructor
@ToString
public class ProductInfo {
    private final String id;

    private String nombre;
    private final String via;
    private final String CA;
    private LocalDate fechaVencimiento;
    private ProductQuantity measurements;
    private String grupo;

    @Builder.Default
    private boolean reviewed = false;

    public void markAsReviewed() {
        this.reviewed = true;
    }

}