package br.com.samuelmelo.api.support;

/** Mensagens de negócio da ServeRest em um só lugar: se a API mudar o texto, muda aqui. */
public final class Mensagens {

    public static final String LOGIN_SUCESSO = "Login realizado com sucesso";
    public static final String LOGIN_INVALIDO = "Email e/ou senha inválidos";
    public static final String CADASTRO_SUCESSO = "Cadastro realizado com sucesso";
    public static final String EMAIL_EM_USO = "Este email já está sendo usado";
    public static final String USUARIO_NAO_ENCONTRADO = "Usuário não encontrado";
    public static final String REGISTRO_ALTERADO = "Registro alterado com sucesso";
    public static final String REGISTRO_EXCLUIDO = "Registro excluído com sucesso";
    public static final String TOKEN_AUSENTE = "Token de acesso ausente, inválido, expirado ou usuário do token não existe mais";
    public static final String ROTA_ADMIN = "Rota exclusiva para administradores";
    public static final String PRODUTO_DUPLICADO = "Já existe produto com esse nome";
    public static final String COMPRA_CONCLUIDA = "Registro excluído com sucesso";
    public static final String COMPRA_CANCELADA = "Registro excluído com sucesso. Estoque dos produtos reabastecido";
    public static final String MAIS_DE_UM_CARRINHO = "Não é permitido ter mais de 1 carrinho";

    private Mensagens() {
    }
}
