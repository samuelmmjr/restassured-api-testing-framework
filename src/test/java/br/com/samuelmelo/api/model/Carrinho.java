package br.com.samuelmelo.api.model;

import java.util.List;

public record Carrinho(List<Item> produtos) {

    public record Item(String idProduto, Integer quantidade) {
    }

    public static Carrinho comItem(String idProduto, int quantidade) {
        return new Carrinho(List.of(new Item(idProduto, quantidade)));
    }
}
