package br.com.samuelmelo.api.tests;

import br.com.samuelmelo.api.client.CarrinhoClient;
import br.com.samuelmelo.api.client.LoginClient;
import br.com.samuelmelo.api.client.ProdutoClient;
import br.com.samuelmelo.api.client.UsuarioClient;

/** Instancia os clients uma vez para que cada teste fique focado no cenário. */
public abstract class BaseTest {

    protected final LoginClient loginClient = new LoginClient();
    protected final UsuarioClient usuarioClient = new UsuarioClient();
    protected final ProdutoClient produtoClient = new ProdutoClient();
    protected final CarrinhoClient carrinhoClient = new CarrinhoClient();
}
