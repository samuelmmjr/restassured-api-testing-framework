package br.com.samuelmelo.api.client;

import br.com.samuelmelo.api.model.Usuario;
import io.qameta.allure.Step;
import io.restassured.response.Response;

public class UsuarioClient extends BaseClient {

    private static final String PATH = "/usuarios";

    @Step("POST /usuarios")
    public Response criar(Usuario usuario) {
        return request().body(usuario).post(PATH);
    }

    @Step("GET /usuarios/{id}")
    public Response buscarPorId(String id) {
        return request().pathParam("id", id).get(PATH + "/{id}");
    }

    @Step("GET /usuarios?email={email}")
    public Response buscarPorEmail(String email) {
        return request().queryParam("email", email).get(PATH);
    }

    @Step("PUT /usuarios/{id}")
    public Response atualizar(String id, Usuario usuario) {
        return request().pathParam("id", id).body(usuario).put(PATH + "/{id}");
    }

    @Step("DELETE /usuarios/{id}")
    public Response excluir(String id) {
        return request().pathParam("id", id).delete(PATH + "/{id}");
    }

    /** Cria o usuário e devolve o _id, falhando cedo se o cadastro não funcionar. */
    public String criarERetornarId(Usuario usuario) {
        return criar(usuario).then().statusCode(201).extract().path("_id");
    }
}
