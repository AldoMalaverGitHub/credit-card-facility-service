package com.bank.creditcard.domain.port.out;

import com.bank.creditcard.domain.model.CreditCardFacility;

/**
 * Puerto de salida (driven port) para la persistencia del Control Record credit-card-facility.
 * Implementado por el adaptador de infraestructura (Panache/Postgres).
 */
public interface CreditCardFacilityRepositoryPort {

    CreditCardFacility save(CreditCardFacility creditCardFacility);
}
