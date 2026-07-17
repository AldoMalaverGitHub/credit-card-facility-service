package com.bank.creditcard.application.service;

import com.bank.creditcard.domain.model.CreditCardFacility;
import com.bank.creditcard.domain.port.in.InitiateCreditCardFacilityUseCase;
import com.bank.creditcard.domain.port.out.CreditCardFacilityRepositoryPort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

/**
 * Implementación del caso de uso "initiate" sobre el Control Record credit-card-facility.
 * Orquesta la creación del objeto de dominio y su persistencia a través del puerto de salida,
 * sin conocer detalles de HTTP ni de JPA.
 */
@ApplicationScoped
public class InitiateCreditCardFacilityService implements InitiateCreditCardFacilityUseCase {

    private final CreditCardFacilityRepositoryPort creditCardFacilityRepositoryPort;

    public InitiateCreditCardFacilityService(CreditCardFacilityRepositoryPort creditCardFacilityRepositoryPort) {
        this.creditCardFacilityRepositoryPort = creditCardFacilityRepositoryPort;
    }

    @Override
    @Transactional
    public CreditCardFacility initiate(InitiateCreditCardFacilityCommand command) {
        CreditCardFacility creditCardFacility = CreditCardFacility.initiate(
                command.customerReferenceId(),
                command.productReferenceId(),
                command.requestedCreditLimit(),
                command.currency()
        );

        return creditCardFacilityRepositoryPort.save(creditCardFacility);
    }
}
