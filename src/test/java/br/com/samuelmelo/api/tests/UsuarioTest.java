package br.com.samuelmelo.api.tests;

import br.com.samuelmelo.api.factory.UsuarioFactory;
import br.com.samuelmelo.api.model.Usuario;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static br.com.samuelmelo.api.support.Mensagens.*;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@Epic("ServeRest")
@Feature("Usuários")
class UsuarioTest extends BaseTest {

    @Test
    @Tag("smoke")
    @Severity(SeverityLevel.BLOCKER)
    @DisplayName("Cadastrar usuário retorna 201 e o _id gerado")
    void cadastrarUsuario() {
        usuarioClient.criar(UsuarioFactory.comum())
                .then()
                .statusCode(201)
                .body("message", equalTo(CADASTRO_SUCESSO))
                .body("_id", notNullValue());
    }

    @Test
    @Tag("contract")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Buscar usuário por id devolve os dados cadastrados no contrato esperado")
    void buscarUsuarioPorId() {
        Usuario esperado = UsuarioFactory.administrador();
        String id = usuarioClient.criarERetornarId(esperado);

        Response response = usuarioClient.buscarPorId(id);

        response.then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/usuario.json"));

        // Desserializa o JSON no record e compara o objeto inteiro de uma vez
        Usuario atual = response.as(Usuario.class);
        assertThat(atual).isEqualTo(esperado);
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Não permite cadastrar dois usuários com o mesmo e-mail")
    void naoPermiteEmailDuplicado() {
        Usuario usuario = UsuarioFactory.comum();
        usuarioClient.criarERetornarId(usuario);

        usuarioClient.criar(usuario.comNome("Outro Nome"))
                .then()
                .statusCode(400)
                .body("message", equalTo(EMAIL_EM_USO));
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Atualizar usuário altera o registro")
    void atualizarUsuario() {
        Usuario usuario = UsuarioFactory.comum();
        String id = usuarioClient.criarERetornarId(usuario);
        Usuario alterado = usuario.comNome("Nome Atualizado QA");

        usuarioClient.atualizar(id, alterado)
                .then()
                .statusCode(200)
                .body("message", equalTo(REGISTRO_ALTERADO));

        usuarioClient.buscarPorId(id)
                .then()
                .body("nome", equalTo("Nome Atualizado QA"));
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Excluir usuário remove o registro e a busca passa a retornar 400")
    void excluirUsuario() {
        String id = usuarioClient.criarERetornarId(UsuarioFactory.comum());

        usuarioClient.excluir(id)
                .then()
                .statusCode(200)
                .body("message", equalTo(REGISTRO_EXCLUIDO));

        usuarioClient.buscarPorId(id)
                .then()
                .statusCode(400)
                .body("message", equalTo(USUARIO_NAO_ENCONTRADO));
    }
}
