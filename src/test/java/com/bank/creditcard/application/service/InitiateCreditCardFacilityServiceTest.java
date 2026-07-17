package com.bank.creditcard.application.service;

import com.bank.creditcard.domain.model.CreditCardFacility;
import com.bank.creditcard.domain.model.CreditCardFacilityStatus;
import com.bank.creditcard.domain.port.in.InitiateCreditCardFacilityUseCase.InitiateCreditCardFacilityCommand;
import com.bank.creditcard.domain.port.out.CreditCardFacilityRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class InitiateCreditCardFacilityServiceTest {

    @Mock
    CreditCardFacilityRepositoryPort creditCardFacilityRepositoryPort;

    InitiateCreditCardFacilityService initiateCreditCardFacilityService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        initiateCreditCardFacilityService = new InitiateCreditCardFacilityService(creditCardFacilityRepositoryPort);
    }

    @Test
    void debeInicializarYPersistirElCreditCardFacility() {
        InitiateCreditCardFacilityCommand command = new InitiateCreditCardFacilityCommand(
                "CUST-0001",
                "PROD-CREDIT-CARD-GOLD",
                new BigDecimal("5000.00"),
                "PEN"
        );

        when(creditCardFacilityRepositoryPort.save(any(CreditCardFacility.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CreditCardFacility result = initiateCreditCardFacilityService.initiate(command);

        assertNotNull(result);
        assertNotNull(result.creditCardFacilityReferenceId());
        assertEquals("CUST-0001", result.customerReferenceId());
        assertEquals("PROD-CREDIT-CARD-GOLD", result.productReferenceId());
        assertEquals(new BigDecimal("5000.00"), result.requestedCreditLimit());
        assertEquals("PEN", result.currency());
        assertEquals(CreditCardFacilityStatus.INITIATED, result.status());
        assertNotNull(result.creationDateTime());
    }

    @Test
    void debeInvocarElPuertoDeSalidaConLosDatosCorrectos() {
        InitiateCreditCardFacilityCommand command = new InitiateCreditCardFacilityCommand(
                "CUST-0002",
                "PROD-CREDIT-CARD-PLATINUM",
                new BigDecimal("10000.00"),
                "USD"
        );

        when(creditCardFacilityRepositoryPort.save(any(CreditCardFacility.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        initiateCreditCardFacilityService.initiate(command);

        ArgumentCaptor<CreditCardFacility> captor = ArgumentCaptor.forClass(CreditCardFacility.class);
        verify(creditCardFacilityRepositoryPort).save(captor.capture());

        CreditCardFacility saved = captor.getValue();
        assertEquals("CUST-0002", saved.customerReferenceId());
        assertEquals("USD", saved.currency());
        assertEquals(CreditCardFacilityStatus.INITIATED, saved.status());
    }
}
