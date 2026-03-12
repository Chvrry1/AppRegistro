package com.backus.registro.infrastructure.entity;

import com.backus.registro.domain.model.ReportStatus;
import com.backus.registro.domain.model.Stores;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "report")
@Getter
@Setter
@NoArgsConstructor
public class ReportEntity {

    @Id
    private String id;

    @Enumerated(EnumType.STRING)
    @Column(name = "store", nullable = false)
    private Stores store;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ReportStatus status;

    @Column(name = "transport_code")
    private String codigoTransporte;

    @Column(name = "transport_plate")
    private String placaTransporte;

    @Column(name = "report_date")
    private LocalDate createAt;

    @Column(name = "order_code")
    private String orderCode;

    @Lob
    @Column(name = "signature_base64", columnDefinition = "LONGTEXT")
    private String signatureBase64;

    @OneToMany(
            mappedBy = "report",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    private List<ReportDetailEntity> details;

    public ReportEntity(String id, String codigoTransporte, String placaTransporte, Stores store, String signatureBase64, LocalDate createAt, String orderCode, ReportStatus status, List<ReportDetailEntity> details) {
        this.id = id;
        this.store = store;
        this.codigoTransporte = codigoTransporte;
        this.placaTransporte = placaTransporte;
        this.createAt = createAt;
        this.orderCode = orderCode;
        this.signatureBase64 = signatureBase64;
        this.status = status;
        this.details = details;
        details.forEach(d -> d.setReport(this));
    }
}
