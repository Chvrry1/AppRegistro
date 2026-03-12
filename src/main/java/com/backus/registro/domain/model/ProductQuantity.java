package com.backus.registro.domain.model;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ProductQuantity {
    private final Integer units;
    private final Integer boxes;
    private final Integer pallets;
    private final Integer cases;
}
