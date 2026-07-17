package com.bank.creditcard.infrastructure.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import io.quarkus.hibernate.orm.panache.PanacheEntityBase;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Entidad de persistencia (adaptador de salida) para el Control Record credit-card-facility.
 * Independiente del modelo de dominio: el mapeo domain <-> entity ocurre en el adaptador de repositorio.
 */
@Entity
@Table(name = "credit_card_facility")
public class CreditCardFacilityEntity extends PanacheEntityBase {

    @Id
    @Column(name = "credit_card_facility_reference_id", nullable = false, updatable = false)
    public UUID creditCardFacilityReferenceId;

    @Column(name = "customer_reference_id", nullable = false)
    public String customerReferenceId;

    @Column(name = "product_reference_id", nullable = false)
    public String productReferenceId;

    @Column(name = "requested_credit_limit", nullable = false)
    public BigDecimal requestedCreditLimit;

    @Column(name = "currency", nullable = false, length = 3)
    public String currency;

    @Column(name = "status", nullable = false, length = 20)
    public String status;

    @Column(name = "creation_date_time", nullable = false)
    public Instant creationDateTime;
}
