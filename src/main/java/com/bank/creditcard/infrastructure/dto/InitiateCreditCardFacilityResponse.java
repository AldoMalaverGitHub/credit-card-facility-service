package com.bank.creditcard.infrastructure.dto;

import com.bank.creditcard.domain.model.CreditCardFacility;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Response BIAN para la acción "initiate" del Control Record credit-card-facility.
 * Utilizado tanto por el API Experience (web) como por el API Business.
 */
public record InitiateCreditCardFacilityResponse(
        UUID creditCardFacilityReferenceId,
        String customerReferenceId,
        String productReferenceId,
        BigDecimal requestedCreditLimit,
        String currency,
        String status,
        Instant creationDateTime
) {

    public static InitiateCreditCardFacilityResponse from(CreditCardFacility creditCardFacility) {
        return new InitiateCreditCardFacilityResponse(
                creditCardFacility.creditCardFacilityReferenceId(),
                creditCardFacility.customerReferenceId(),
                creditCardFacility.productReferenceId(),
                creditCardFacility.requestedCreditLimit(),
                creditCardFacility.currency(),
                creditCardFacility.status().name(),
                creditCardFacility.creationDateTime()
        );
    }
}
