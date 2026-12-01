package br.com.samuelmelo.api.client;

import br.com.samuelmelo.api.model.Produto;
import io.qameta.allure.Step;
import io.restassured.response.Response;

public class ProdutoClient extends BaseClient {

    private static final String PATH = "/produtos";

    @Step("GET /produtos")
    public Response listar() {
        return request().get(PATH);
    }

    @Step("POST /produtos")
    public Response criar(String token, Produto produto) {
        return authenticated(token).body(produto).post(PATH);
    }

    /** Mesma rota, mas sem o header Authorization, para testar a segurança. */
    @Step("POST /produtos sem token")
    public Response criarSemToken(Produto produto) {
        return request().body(produto).post(PATH);
    }

    @Step("GET /produtos/{id}")
    public Response buscarPorId(String id) {
        return request().pathParam("id", id).get(PATH + "/{id}");
    }

    @Step("DELETE /produtos/{id}")
    public Response excluir(String token, String id) {
        return authenticated(token).pathParam("id", id).delete(PATH + "/{id}");
    }

    public String criarERetornarId(String token, Produto produto) {
        return criar(token, produto).then().statusCode(201).extract().path("_id");
    }
}
