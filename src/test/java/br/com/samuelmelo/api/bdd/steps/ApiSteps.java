package br.com.samuelmelo.api.bdd.steps;

import br.com.samuelmelo.api.client.LoginClient;
import br.com.samuelmelo.api.client.ProdutoClient;
import br.com.samuelmelo.api.client.UsuarioClient;
import br.com.samuelmelo.api.config.Config;
import br.com.samuelmelo.api.factory.ProdutoFactory;
import br.com.samuelmelo.api.factory.UsuarioFactory;
import br.com.samuelmelo.api.model.Login;
import br.com.samuelmelo.api.model.Usuario;
import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.E;
import io.cucumber.java.pt.Então;
import io.cucumber.java.pt.Quando;
import io.restassured.response.Response;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.startsWith;

/**
 * Os steps só traduzem Gherkin em chamadas aos mesmos clients usados nos testes JUnit.
 * Nenhuma regra de requisição fica duplicada: BDD e JUnit compartilham a mesma camada.
 * O Cucumber cria uma instância nova desta classe por cenário, então os campos
 * abaixo funcionam como o "contexto" do cenário sem vazar estado entre eles.
 */
public class ApiSteps {

    private final LoginClient loginClient = new LoginClient();
    private final UsuarioClient usuarioClient = new UsuarioClient();
    private final ProdutoClient produtoClient = new ProdutoClient();

    private Usuario usuario;
    private String token;
    private Response response;

    @Dado("que existe um usuário comum cadastrado")
    public void queExisteUmUsuarioComumCadastrado() {
        usuario = UsuarioFactory.comum();
        usuarioClient.criarERetornarId(usuario);
    }

    @Dado("que estou autenticado como {string}")
    public void queEstouAutenticadoComo(String perfil) {
        token = switch (perfil) {
            case "administrador" -> loginClient.token(Config.adminEmail(), Config.adminPassword());
            case "comum" -> {
                Usuario comum = UsuarioFactory.comum();
                usuarioClient.criarERetornarId(comum);
                yield loginClient.token(comum.email(), comum.password());
            }
            case "sem token" -> null;
            default -> throw new IllegalArgumentException("Perfil desconhecido: " + perfil);
        };
    }

    @Quando("ele faz login com a senha correta")
    public void eleFazLoginComASenhaCorreta() {
        response = loginClient.login(new Login(usuario.email(), usuario.password()));
    }

    @Quando("ele faz login com a senha {string}")
    public void eleFazLoginComASenha(String senha) {
        response = loginClient.login(new Login(usuario.email(), senha));
    }

    @Quando("cadastro um produto novo")
    public void cadastroUmProdutoNovo() {
        response = token == null
                ? produtoClient.criarSemToken(ProdutoFactory.valido())
                : produtoClient.criar(token, ProdutoFactory.valido());
    }

    @Então("o status da resposta deve ser {int}")
    public void oStatusDaRespostaDeveSer(int status) {
        response.then().statusCode(status);
    }

    @E("a mensagem deve ser {string}")
    public void aMensagemDeveSer(String mensagem) {
        response.then().body("message", equalTo(mensagem));
    }

    @E("a resposta deve conter um token Bearer")
    public void aRespostaDeveConterUmTokenBearer() {
        response.then().body("authorization", startsWith("Bearer "));
    }
}
