package com.bank.creditcard.domain.port.in;

import com.bank.creditcard.domain.model.CreditCardFacility;

import java.math.BigDecimal;

/**
 * Puerto de entrada (driving port) que representa la acción BIAN "initiate"
 * sobre el Control Record "credit-card-facility".
 * <p>
 * Este puerto es implementado por la capa de aplicación y consumido por los
 * adaptadores de entrada (REST experience y business).
 */
public interface InitiateCreditCardFacilityUseCase {

    CreditCardFacility initiate(InitiateCreditCardFacilityCommand command);

    /**
     * Comando de entrada al caso de uso, desacoplado del DTO HTTP.
     */
    record InitiateCreditCardFacilityCommand(
            String customerReferenceId,
            String productReferenceId,
            BigDecimal requestedCreditLimit,
            String currency
    ) {
    }
}
