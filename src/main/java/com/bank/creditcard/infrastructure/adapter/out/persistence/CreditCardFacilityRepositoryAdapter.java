package com.bank.creditcard.infrastructure.adapter.out.persistence;

import com.bank.creditcard.domain.model.CreditCardFacility;
import com.bank.creditcard.domain.model.CreditCardFacilityStatus;
import com.bank.creditcard.domain.port.out.CreditCardFacilityRepositoryPort;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Adaptador de salida (driven adapter) que implementa {@link CreditCardFacilityRepositoryPort}
 * persistiendo el Control Record credit-card-facility en PostgreSQL mediante Panache.
 */
@ApplicationScoped
public class CreditCardFacilityRepositoryAdapter implements CreditCardFacilityRepositoryPort {

    @Override
    public CreditCardFacility save(CreditCardFacility creditCardFacility) {
        CreditCardFacilityEntity entity = toEntity(creditCardFacility);
        entity.persist();
        return creditCardFacility;
    }

    private CreditCardFacilityEntity toEntity(CreditCardFacility domain) {
        CreditCardFacilityEntity entity = new CreditCardFacilityEntity();
        entity.creditCardFacilityReferenceId = domain.creditCardFacilityReferenceId();
        entity.customerReferenceId = domain.customerReferenceId();
        entity.productReferenceId = domain.productReferenceId();
        entity.requestedCreditLimit = domain.requestedCreditLimit();
        entity.currency = domain.currency();
        entity.status = domain.status().name();
        entity.creationDateTime = domain.creationDateTime();
        return entity;
    }

    private CreditCardFacility toDomain(CreditCardFacilityEntity entity) {
        return new CreditCardFacility(
                entity.creditCardFacilityReferenceId,
                entity.customerReferenceId,
                entity.productReferenceId,
                entity.requestedCreditLimit,
                entity.currency,
                CreditCardFacilityStatus.valueOf(entity.status),
                entity.creationDateTime
        );
    }
}
