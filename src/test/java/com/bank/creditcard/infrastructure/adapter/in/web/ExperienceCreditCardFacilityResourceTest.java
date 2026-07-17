package com.bank.creditcard.infrastructure.adapter.in.web;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@QuarkusTest
class ExperienceCreditCardFacilityResourceTest {

    private static final String BASE_PATH = "/web/experience/v1.0/credit-card/credit-card-facility";

    @Test
    void debeCrearElCreditCardFacilityViaExperienceApi() {
        String requestBody = """
                {
                  "customerReferenceId": "CUST-1001",
                  "productReferenceId": "PROD-CREDIT-CARD-GOLD",
                  "requestedCreditLimit": 3000.00,
                  "currency": "PEN"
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
                .body("customerReferenceId", equalTo("CUST-1001"))
                .body("productReferenceId", equalTo("PROD-CREDIT-CARD-GOLD"))
                .body("currency", equalTo("PEN"))
                .body("status", equalTo("INITIATED"));
    }

    @Test
    void debeRetornar400CuandoFaltanCamposObligatorios() {
        String requestBodyInvalido = """
                {
                  "customerReferenceId": "",
                  "productReferenceId": "PROD-CREDIT-CARD-GOLD",
                  "requestedCreditLimit": 3000.00,
                  "currency": "PEN"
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
