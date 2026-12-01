package br.com.samuelmelo.api.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Representa o usuário da ServeRest. O campo "administrador" é String ("true"/"false")
 * porque é assim que a API define o contrato, e o teste deve respeitar o contrato.
 * O _id que a API devolve é ignorado aqui: ele é gerado pelo servidor e não faz parte do que enviamos.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record Usuario(String nome, String email, String password, String administrador) {

    public Usuario comEmail(String novoEmail) {
        return new Usuario(nome, novoEmail, password, administrador);
    }

    public Usuario comNome(String novoNome) {
        return new Usuario(novoNome, email, password, administrador);
    }
}
