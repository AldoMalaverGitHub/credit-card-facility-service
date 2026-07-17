package com.bank.creditcard.infrastructure.adapter.in.web;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@QuarkusTest
class BusinessCreditCardFacilityResourceTest {

    private static final String BASE_PATH = "/business/v1.0/credit-card/credit-card-facility";

    @Test
    void debeCrearElCreditCardFacilityViaBusinessApi() {
        String requestBody = """
                {
                  "customerReferenceId": "CUST-2002",
                  "productReferenceId": "PROD-CREDIT-CARD-PLATINUM",
                  "requestedCreditLimit": 15000.00,
                  "currency": "USD"
                }
                """;

        given()
                .contentType("application/json")
                .body(requestBody)
                .when()
                .post(BASE_PATH + "/initiate")
                .then()
                .statusCode(201)
                .body("creditCardFacilityReferenceId", notNullValue())
                .body("customerReferenceId", equalTo("CUST-2002"))
                .body("productReferenceId", equalTo("PROD-CREDIT-CARD-PLATINUM"))
                .body("currency", equalTo("USD"))
                .body("status", equalTo("INITIATED"));
    }

    @Test
    void debeRetornar400CuandoElLimiteDeCreditoEsCero() {
        String requestBodyInvalido = """
                {
                  "customerReferenceId": "CUST-2003",
                  "productReferenceId": "PROD-CREDIT-CARD-PLATINUM",
                  "requestedCreditLimit": 0,
                  "currency": "USD"
                }
                """;

        given()
                .contentType("application/json")
                .body(requestBodyInvalido)
                .when()
                .post(BASE_PATH + "/initiate")
                .then()
                .statusCode(400);
    }
}
