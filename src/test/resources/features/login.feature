# language: pt
@bdd
Funcionalidade: Login na ServeRest
  Como cliente da loja
  Quero me autenticar na API
  Para acessar as rotas que exigem token

  Contexto:
    Dado que existe um usuário comum cadastrado

  @smoke
  Cenário: Login com credenciais válidas
    Quando ele faz login com a senha correta
    Então o status da resposta deve ser 200
    E a mensagem deve ser "Login realizado com sucesso"
    E a resposta deve conter um token Bearer

  Cenário: Login com senha incorreta
    Quando ele faz login com a senha "senha-errada"
    Então o status da resposta deve ser 401
    E a mensagem deve ser "Email e/ou senha inválidos"
