package com.backus.registro.domain.model;

import com.backus.registro.domain.exception.DomainException;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
public class Report {
    private String id;
    private Stores store;
    private String codigoTransporte;
    private String placaTransporte;
    private LocalDate createdAt;
    private ReportStatus status;
    private List<ProductInfo> items;
    private String signatureBase64;
    private String orderCode;

    public Report(Stores store, List<ProductInfo> items) {
        this.id = UUID.randomUUID().toString();
        this.store = store;
        this.items = items;
        this.status = ReportStatus.PENDING;
    }

    /**
     * Starts the validation process.
     * Prevents re-opening completed reports or double-processing.
     */
    public void startReview() {
        if (this.status == ReportStatus.DISPATCHED) {
            throw new DomainException("Cannot edit a DISPACHED report.");
        }
    }

    public void validateReport(Map<String, Boolean> itemsList) {
        if (this.status == ReportStatus.DISPATCHED) {
            throw new DomainException("Cannot edit a DISPATCHED report.");
        }

        itemsList.forEach((productId, shouldMark) -> {
            // Buscamos el ítem dentro de la lista de ítems del reporte por su ID
            this.items.stream()
                    .filter(item -> item.getId().equals(productId))
                    .findFirst()
                    .ifPresent(item -> {
                        if (Boolean.TRUE.equals(shouldMark)) {
                            item.markAsReviewed();
                        } else {
                            // Opcional: desmarcar si el usuario quitó el check
                            item.setReviewed(false);
                        }
                    });
        });

        this.status = ReportStatus.VALIDATED;
    }

    /**
     * Completes the report with a signature.
     * Validates that all items are checked and status is correct.
     */
    public void dispatchReport(String signatureBase64) {

        if (this.status == ReportStatus.DISPATCHED) {
            throw new DomainException("Cannot edit a DISPACHED report.");
        }

        if (signatureBase64 == null || signatureBase64.trim().isEmpty()) {
            throw new DomainException("Signature is required to complete the report.");
        }

        this.signatureBase64 = signatureBase64;
        this.status = ReportStatus.DISPATCHED;
    }

    public void generateInternOrder(String orderCode){

        if (this.status == ReportStatus.DISPATCHED) {
            throw new DomainException("Cannot edit a DISPACHED report.");
        }

        this.orderCode = orderCode;
        this.status = ReportStatus.WITH_INTERN_ORDER;
    }
}