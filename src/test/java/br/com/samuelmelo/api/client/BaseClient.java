package br.com.samuelmelo.api.client;

import br.com.samuelmelo.api.config.Config;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

/**
 * Base de todos os clients. Centraliza o que toda requisição precisa:
 * URL base, content type, anexos no Allure e log só quando o teste falha.
 * Os testes nunca montam requisição na mão: eles chamam métodos dos clients.
 */
public abstract class BaseClient {

    static {
        // Console limpo: requisição e resposta só aparecem no log quando uma validação falha
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    private static final RequestSpecification SPEC = new RequestSpecBuilder()
            .setBaseUri(Config.baseUrl())
            .setContentType(ContentType.JSON)
            .setAccept(ContentType.JSON)
            .addFilter(new AllureRestAssured())
            .build();

    protected RequestSpecification request() {
        return given().spec(SPEC);
    }

    protected RequestSpecification authenticated(String token) {
        return request().header("Authorization", token);
    }
}
