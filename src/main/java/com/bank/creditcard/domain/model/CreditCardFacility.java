package com.bank.creditcard.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Objeto de dominio que representa el "Control Record" BIAN: credit-card-facility.
 * Es inmutable (record) y no tiene ninguna dependencia de infraestructura (JPA, JSON, HTTP).
 */
public record CreditCardFacility(
        UUID creditCardFacilityReferenceId,
        String customerReferenceId,
        String productReferenceId,
        BigDecimal requestedCreditLimit,
        String currency,
        CreditCardFacilityStatus status,
        Instant creationDateTime
) {

    /**
     * Factory method para el "initiate" del Control Record, siguiendo la semántica BIAN:
     * al iniciar una instancia de facility se genera su referencia única y queda en estado INITIATED.
     */
    public static CreditCardFacility initiate(
            String customerReferenceId,
            String productReferenceId,
            BigDecimal requestedCreditLimit,
            String currency
    ) {
        return new CreditCardFacility(
                UUID.randomUUID(),
                customerReferenceId,
                productReferenceId,
                requestedCreditLimit,
                currency,
                CreditCardFacilityStatus.INITIATED,
                Instant.now()
        );
    }
}
