package br.com.samuelmelo.api.model;

/** Corpo do POST /login. Record = classe imutável com construtor, getters, equals e toString prontos. */
public record Login(String email, String password) {
}
