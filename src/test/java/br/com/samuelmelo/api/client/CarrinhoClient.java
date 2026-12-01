package br.com.samuelmelo.api.client;

import br.com.samuelmelo.api.model.Carrinho;
import io.qameta.allure.Step;
import io.restassured.response.Response;

public class CarrinhoClient extends BaseClient {

    private static final String PATH = "/carrinhos";

    @Step("POST /carrinhos")
    public Response criar(String token, Carrinho carrinho) {
        return authenticated(token).body(carrinho).post(PATH);
    }

    @Step("GET /carrinhos/{id}")
    public Response buscarPorId(String id) {
        return request().pathParam("id", id).get(PATH + "/{id}");
    }

    @Step("DELETE /carrinhos/concluir-compra")
    public Response concluirCompra(String token) {
        return authenticated(token).delete(PATH + "/concluir-compra");
    }

    @Step("DELETE /carrinhos/cancelar-compra")
    public Response cancelarCompra(String token) {
        return authenticated(token).delete(PATH + "/cancelar-compra");
    }
}
