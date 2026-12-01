package br.com.samuelmelo.api.factory;

import br.com.samuelmelo.api.model.Produto;
import net.datafaker.Faker;

import java.util.Locale;
import java.util.UUID;

public final class ProdutoFactory {

    private static final Faker FAKER = new Faker(new Locale("pt", "BR"));

    private ProdutoFactory() {
    }

    public static Produto valido() {
        return valido(FAKER.number().numberBetween(10, 100));
    }

    public static Produto valido(int quantidadeEmEstoque) {
        return new Produto(
                FAKER.commerce().productName() + " " + UUID.randomUUID().toString().substring(0, 6),
                FAKER.number().numberBetween(10, 5000),
                FAKER.commerce().material(),
                quantidadeEmEstoque);
    }
}
