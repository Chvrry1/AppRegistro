package com.backus.registro.infrastructure.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "report_detail")
@Getter
@Setter
@NoArgsConstructor
public class ReportDetailEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id", nullable = false)
    private String productId;

    @Column(name = "product_name")
    private String nombre;

    @Column(name = "via")
    private String via;

    @Column(name = "ca")
    private String ca;

    @Column(name = "reviewed", nullable = false)
    private boolean reviewed;

    // ---- ProductQuantity embebido ----

    @Column(name = "units")
    private Integer units;

    @Column(name = "boxes")
    private Integer boxes;

    @Column(name = "pallets")
    private Integer pallets;

    @Column(name = "cases")
    private Integer cases;

    @Column(name = "expiration_date")
    private java.time.LocalDate fechaVencimiento;

    @Column(name = "product_group")
    private String grupo;

    // ---- Relaciones ----

    @Setter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "report_id", nullable = false)
    private ReportEntity report;

}
