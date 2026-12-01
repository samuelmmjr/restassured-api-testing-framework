package br.com.samuelmelo.api.tests;

import br.com.samuelmelo.api.config.Config;
import br.com.samuelmelo.api.factory.ProdutoFactory;
import br.com.samuelmelo.api.factory.UsuarioFactory;
import br.com.samuelmelo.api.model.Produto;
import br.com.samuelmelo.api.model.Usuario;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static br.com.samuelmelo.api.support.Mensagens.*;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@Epic("ServeRest")
@Feature("Produtos")
class ProdutoTest extends BaseTest {

    private String tokenAdmin;

    @BeforeEach
    void autenticarAdmin() {
        tokenAdmin = loginClient.token(Config.adminEmail(), Config.adminPassword());
    }

    @Test
    @Tag("contract")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Listagem de produtos respeita o contrato")
    void listarProdutos() {
        produtoClient.listar()
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/produtos-lista.json"));
    }

    @Test
    @Tag("smoke")
    @Severity(SeverityLevel.BLOCKER)
    @DisplayName("Administrador cadastra produto")
    void adminCadastraProduto() {
        Produto produto = ProdutoFactory.valido();

        String id = produtoClient.criar(tokenAdmin, produto)
                .then()
                .statusCode(201)
                .body("message", equalTo(CADASTRO_SUCESSO))
                .body("_id", notNullValue())
                .extract().path("_id");

        produtoClient.buscarPorId(id)
                .then()
                .statusCode(200)
                .body("nome", equalTo(produto.nome()))
                .body("preco", equalTo(produto.preco()));

        produtoClient.excluir(tokenAdmin, id);
    }

    @Test
    @Tag("security")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Cadastro de produto sem token retorna 401")
    void cadastroSemToken() {
        produtoClient.criarSemToken(ProdutoFactory.valido())
                .then()
                .statusCode(401)
                .body("message", equalTo(TOKEN_AUSENTE));
    }

    @Test
    @Tag("security")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Usuário comum não pode cadastrar produto (403)")
    void usuarioComumNaoCadastraProduto() {
        Usuario comum = UsuarioFactory.comum();
        usuarioClient.criarERetornarId(comum);
        String tokenComum = loginClient.token(comum.email(), comum.password());

        produtoClient.criar(tokenComum, ProdutoFactory.valido())
                .then()
                .statusCode(403)
                .body("message", equalTo(ROTA_ADMIN));
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Não permite dois produtos com o mesmo nome")
    void naoPermiteNomeDuplicado() {
        Produto produto = ProdutoFactory.valido();
        String id = produtoClient.criarERetornarId(tokenAdmin, produto);

        produtoClient.criar(tokenAdmin, produto)
                .then()
                .statusCode(400)
                .body("message", equalTo(PRODUTO_DUPLICADO));

        produtoClient.excluir(tokenAdmin, id);
    }
}
