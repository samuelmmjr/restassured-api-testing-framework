# language: pt
@bdd
Funcionalidade: Permissões no cadastro de produtos
  Apenas administradores podem cadastrar produtos na loja

  Esquema do Cenário: Cadastro de produto por perfil de acesso
    Dado que estou autenticado como "<perfil>"
    Quando cadastro um produto novo
    Então o status da resposta deve ser <status>
    E a mensagem deve ser "<mensagem>"

    Exemplos:
      | perfil        | status | mensagem                                                                          |
      | administrador | 201    | Cadastro realizado com sucesso                                                    |
      | comum         | 403    | Rota exclusiva para administradores                                               |
      | sem token     | 401    | Token de acesso ausente, inválido, expirado ou usuário do token não existe mais |
