package com.backus.registro.infrastructure.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "master_info_detail")
@Getter
@Setter
@NoArgsConstructor
public class MasterInfoDetailEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id", nullable = false)
    private String idProducto;

    @Column(name = "product_name", nullable = false)
    private String nombreProducto;

    @Column(name = "boxes_per_cases")
    private String boxesPerCases;

    @Column(name = "boxes_per_pallets")
    private String boxesPerPallets;

    @Column(name = "fecha_vencimiento")
    private Integer fechaVencimiento;

    @Column(name = "grupo")
    private String grupo;

    @Setter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store")
    private MasterInfoEntity masterInfo;

}
