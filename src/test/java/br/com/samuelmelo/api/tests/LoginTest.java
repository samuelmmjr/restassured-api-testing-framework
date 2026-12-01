package br.com.samuelmelo.api.tests;

import br.com.samuelmelo.api.factory.UsuarioFactory;
import br.com.samuelmelo.api.model.Login;
import br.com.samuelmelo.api.model.Usuario;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static br.com.samuelmelo.api.support.Mensagens.LOGIN_INVALIDO;
import static br.com.samuelmelo.api.support.Mensagens.LOGIN_SUCESSO;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.startsWith;

@Epic("ServeRest")
@Feature("Login")
class LoginTest extends BaseTest {

    @Test
    @Tag("smoke")
    @Tag("contract")
    @Severity(SeverityLevel.BLOCKER)
    @DisplayName("Login com credenciais válidas retorna token Bearer no contrato esperado")
    void loginComSucesso() {
        Usuario usuario = UsuarioFactory.comum();
        usuarioClient.criarERetornarId(usuario);

        loginClient.login(new Login(usuario.email(), usuario.password()))
                .then()
                .statusCode(200)
                .body("message", equalTo(LOGIN_SUCESSO))
                .body("authorization", startsWith("Bearer "))
                .body(matchesJsonSchemaInClasspath("schemas/login-sucesso.json"));
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Login com senha errada retorna 401")
    void loginComSenhaErrada() {
        Usuario usuario = UsuarioFactory.comum();
        usuarioClient.criarERetornarId(usuario);

        loginClient.login(new Login(usuario.email(), "senha-errada"))
                .then()
                .statusCode(401)
                .body("message", equalTo(LOGIN_INVALIDO));
    }

    /**
     * Teste parametrizado: um método, vários cenários de validação de campo.
     * Cada linha do CSV vira um teste separado no relatório.
     */
    @ParameterizedTest(name = "email=''{0}'' password=''{1}'' -> {2}")
    @CsvSource(value = {
            "'',          teste,  email,    email não pode ficar em branco",
            "fulano@qa.com, '',   password, password não pode ficar em branco",
            "email-invalido, teste, email,  email deve ser um email válido"
    })
    @DisplayName("Validação de campos obrigatórios do login retorna 400")
    void validacaoDeCampos(String email, String password, String campo, String mensagem) {
        loginClient.login(new Login(email, password))
                .then()
                .statusCode(400)
                .body(campo, equalTo(mensagem));
    }
}
