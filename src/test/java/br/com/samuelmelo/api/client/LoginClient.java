package br.com.samuelmelo.api.client;

import br.com.samuelmelo.api.model.Login;
import io.qameta.allure.Step;
import io.restassured.response.Response;

public class LoginClient extends BaseClient {

    @Step("POST /login com {login.email}")
    public Response login(Login login) {
        return request().body(login).post("/login");
    }

    /** Atalho para os testes que só precisam do token. */
    public String token(String email, String password) {
        return login(new Login(email, password))
                .then().statusCode(200)
                .extract().path("authorization");
    }
}
