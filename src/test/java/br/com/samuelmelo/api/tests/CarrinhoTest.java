package br.com.samuelmelo.api.tests;

import br.com.samuelmelo.api.config.Config;
import br.com.samuelmelo.api.factory.ProdutoFactory;
import br.com.samuelmelo.api.factory.UsuarioFactory;
import br.com.samuelmelo.api.model.Carrinho;
import br.com.samuelmelo.api.model.Usuario;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static br.com.samuelmelo.api.support.Mensagens.*;
import static org.hamcrest.Matchers.equalTo;

/**
 * Testes de regra de negócio que atravessam vários recursos:
 * usuário + login + produto + carrinho + estoque.
 */
@Epic("ServeRest")
@Feature("Carrinho e estoque")
class CarrinhoTest extends BaseTest {

    private static final int ESTOQUE_INICIAL = 10;

    private String tokenCliente;
    private String idProduto;

    @BeforeEach
    void prepararCenario() {
        String tokenAdmin = loginClient.token(Config.adminEmail(), Config.adminPassword());
        idProduto = produtoClient.criarERetornarId(tokenAdmin, ProdutoFactory.valido(ESTOQUE_INICIAL));

        Usuario cliente = UsuarioFactory.comum();
        usuarioClient.criarERetornarId(cliente);
        tokenCliente = loginClient.token(cliente.email(), cliente.password());
    }

    @Test
    @Tag("smoke")
    @Severity(SeverityLevel.BLOCKER)
    @DisplayName("Concluir compra baixa o estoque do produto")
    @Description("Cria carrinho com 3 unidades, conclui a compra e confere que o estoque caiu de 10 para 7.")
    void concluirCompraBaixaEstoque() {
        carrinhoClient.criar(tokenCliente, Carrinho.comItem(idProduto, 3))
                .then().statusCode(201);

        carrinhoClient.concluirCompra(tokenCliente)
                .then()
                .statusCode(200)
                .body("message", equalTo(COMPRA_CONCLUIDA));

        produtoClient.buscarPorId(idProduto)
                .then().body("quantidade", equalTo(ESTOQUE_INICIAL - 3));
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Cancelar compra devolve as unidades ao estoque")
    void cancelarCompraReabasteceEstoque() {
        carrinhoClient.criar(tokenCliente, Carrinho.comItem(idProduto, 4))
                .then().statusCode(201);

        // Ao criar o carrinho a ServeRest já reserva as unidades
        produtoClient.buscarPorId(idProduto)
                .then().body("quantidade", equalTo(ESTOQUE_INICIAL - 4));

        carrinhoClient.cancelarCompra(tokenCliente)
                .then()
                .statusCode(200)
                .body("message", equalTo(COMPRA_CANCELADA));

        produtoClient.buscarPorId(idProduto)
                .then().body("quantidade", equalTo(ESTOQUE_INICIAL));
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Usuário não pode ter mais de um carrinho")
    void naoPermiteDoisCarrinhos() {
        carrinhoClient.criar(tokenCliente, Carrinho.comItem(idProduto, 1))
                .then().statusCode(201);

        carrinhoClient.criar(tokenCliente, Carrinho.comItem(idProduto, 1))
                .then()
                .statusCode(400)
                .body("message", equalTo(MAIS_DE_UM_CARRINHO));

        carrinhoClient.cancelarCompra(tokenCliente);
    }
}
