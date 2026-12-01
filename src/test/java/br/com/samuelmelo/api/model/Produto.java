package br.com.samuelmelo.api.model;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record Produto(String nome, Integer preco, String descricao, Integer quantidade) {
}
