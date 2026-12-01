package br.com.samuelmelo.api.factory;

import br.com.samuelmelo.api.model.Usuario;
import net.datafaker.Faker;

import java.util.Locale;
import java.util.UUID;

/**
 * Gera massa de dados nova a cada execução. Cada teste cria o que precisa
 * e não depende de dado pré-cadastrado, o que permite rodar em paralelo e em qualquer ambiente.
 */
public final class UsuarioFactory {

    private static final Faker FAKER = new Faker(new Locale("pt", "BR"));

    private UsuarioFactory() {
    }

    public static Usuario administrador() {
        return novo("true");
    }

    public static Usuario comum() {
        return novo("false");
    }

    /** E-mail com UUID para nunca colidir com outro teste (a ServeRest exige e-mail único). */
    public static String emailUnico() {
        return "qa." + UUID.randomUUID().toString().substring(0, 8) + "@teste.com.br";
    }

    private static Usuario novo(String administrador) {
        return new Usuario(
                FAKER.name().fullName(),
                emailUnico(),
                FAKER.internet().password(8, 16),
                administrador);
    }
}
