package com.bank.creditcard.infrastructure.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Request BIAN para la acción "initiate" del Control Record credit-card-facility.
 * Utilizado tanto por el API Experience (web) como por el API Business.
 */
public record InitiateCreditCardFacilityRequest(

        @NotBlank(message = "customerReferenceId es obligatorio")
        String customerReferenceId,

        @NotBlank(message = "productReferenceId es obligatorio")
        String productReferenceId,

        @NotNull(message = "requestedCreditLimit es obligatorio")
        @DecimalMin(value = "0.0", inclusive = false, message = "requestedCreditLimit debe ser mayor a 0")
        BigDecimal requestedCreditLimit,

        @NotBlank(message = "currency es obligatorio")
        String currency
) {
}
