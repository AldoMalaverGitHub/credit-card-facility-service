package com.bank.creditcard.infrastructure.adapter.in.web;

import com.bank.creditcard.domain.model.CreditCardFacility;
import com.bank.creditcard.domain.port.in.InitiateCreditCardFacilityUseCase;
import com.bank.creditcard.domain.port.in.InitiateCreditCardFacilityUseCase.InitiateCreditCardFacilityCommand;
import com.bank.creditcard.infrastructure.dto.InitiateCreditCardFacilityRequest;
import com.bank.creditcard.infrastructure.dto.InitiateCreditCardFacilityResponse;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * Adaptador de entrada (driving adapter) REST para el canal Experience API (web).
 * <p>
 * Endpoint BIAN:
 * POST /web/experience/v1.0/credit-card/credit-card-facility/initiate
 */
@Path("/web/experience/v1.0/credit-card/credit-card-facility")
public class ExperienceCreditCardFacilityResource {

    private final InitiateCreditCardFacilityUseCase initiateCreditCardFacilityUseCase;

    public ExperienceCreditCardFacilityResource(InitiateCreditCardFacilityUseCase initiateCreditCardFacilityUseCase) {
        this.initiateCreditCardFacilityUseCase = initiateCreditCardFacilityUseCase;
    }

    @POST
    @Path("/initiate")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response initiate(@Valid InitiateCreditCardFacilityRequest request) {
        InitiateCreditCardFacilityCommand command = new InitiateCreditCardFacilityCommand(
                request.customerReferenceId(),
                request.productReferenceId(),
                request.requestedCreditLimit(),
                request.currency()
        );

        CreditCardFacility creditCardFacility = initiateCreditCardFacilityUseCase.initiate(command);

        return Response.status(Response.Status.CREATED)
                .entity(InitiateCreditCardFacilityResponse.from(creditCardFacility))
                .build();
    }
}
