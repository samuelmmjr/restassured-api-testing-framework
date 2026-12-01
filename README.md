# RestAssured API Testing Framework

[![API Tests](https://github.com/samuelmmjr/restassured-api-testing-framework/actions/workflows/api-tests.yml/badge.svg)](https://github.com/samuelmmjr/restassured-api-testing-framework/actions/workflows/api-tests.yml)
![Java](https://img.shields.io/badge/Java-21-orange)
![RestAssured](https://img.shields.io/badge/RestAssured-5.5-green)
![JUnit](https://img.shields.io/badge/JUnit-5-blue)
![Cucumber](https://img.shields.io/badge/Cucumber-BDD-brightgreen)
![Allure](https://img.shields.io/badge/Allure-Report-yellow)

Framework de testes de API em **Java + RestAssured** contra a [ServeRest](https://github.com/ServeRest/ServeRest), uma API que simula uma loja virtual com login, usuários, produtos e carrinho.

O objetivo é mostrar como eu estruturo automação de API para ser **legível, estável no CI e fácil de manter**: camadas separadas, massa de dados própria, validação de contrato, cenários BDD e relatório Allure, rodando no GitHub Actions e no Azure DevOps.

![Relatório Allure](docs/allure-overview.png)

## O que é testado

| Área | Cenários |
|---|---|
| **Login** | sucesso com token Bearer, senha inválida (401), validação de campos obrigatórios (testes parametrizados) |
| **Usuários** | CRUD completo, e-mail duplicado (400), busca após exclusão |
| **Produtos** | cadastro por admin, sem token (401), usuário comum (403), nome duplicado |
| **Carrinho e estoque** | concluir compra baixa estoque, cancelar compra devolve estoque, limite de um carrinho por usuário |
| **Contrato** | JSON Schema para login, usuário e listagem de produtos |
| **BDD** | login e permissões de produto em Gherkin (português), com Esquema do Cenário |

São **23 testes** (18 JUnit + 5 cenários Cucumber), executados em cerca de 5 segundos.

## Stack

- **Java 21** e **Maven**
- **RestAssured** para as chamadas HTTP e asserções
- **JUnit 5** como runner, com tags (`smoke`, `contract`, `security`, `bdd`) e testes parametrizados
- **Cucumber 7** (Gherkin em português) rodando sobre o mesmo JUnit Platform
- **JSON Schema Validator** para testes de contrato
- **Jackson** com `record`s do Java para os modelos
- **Datafaker** para massa de dados em pt-BR
- **AssertJ** para comparar objetos inteiros
- **Allure** com request e response anexados em cada passo
- **GitHub Actions** e **Azure DevOps** (`azure-pipelines.yml`)

## Arquitetura

```
src/test/java/br/com/samuelmelo/api
├── config/      Config.java       -> URL e credenciais (env > -D > config.properties)
├── client/      BaseClient + um client por recurso (Login, Usuario, Produto, Carrinho)
├── model/       records que viram o JSON enviado/recebido
├── factory/     geração de massa de dados única por teste
├── support/     mensagens de negócio da API em um só lugar
├── tests/       testes JUnit 5
└── bdd/         runner do Cucumber + steps
src/test/resources
├── features/    cenários .feature em português
├── schemas/     contratos JSON Schema
└── config.properties
```

O fluxo de um teste é sempre o mesmo:

```
Teste (o quê validar)  ->  Factory (com quais dados)  ->  Client (como chamar)  ->  BaseClient (configuração comum)
```

## Decisões de projeto

**1. Client por recurso (Service Object).** O teste nunca monta requisição na mão. Ele chama `usuarioClient.criar(usuario)`. Se a rota mudar, muda em um lugar só. É o mesmo padrão de Service Layer que uso no meu framework de Playwright.

**2. Cada teste cria a própria massa.** Nenhum teste depende de dado pré-cadastrado (exceto o admin padrão da ServeRest). E-mails e nomes de produto levam um trecho de UUID, então os testes podem rodar em qualquer ordem, em paralelo e em qualquer ambiente sem colisão.

**3. A API sobe dentro do pipeline.** Em vez de apontar o CI para um servidor público (que pode cair ou ter dados alterados por outras pessoas), o pipeline sobe a ServeRest com `npx` no próprio runner. Resultado: falha no pipeline significa problema no teste ou na API, não na infraestrutura de terceiros.

**4. Três níveis de validação.** Status code, regra de negócio (mensagem, estoque, permissão) e contrato (JSON Schema com `additionalProperties: false` onde faz sentido, para detectar campo novo ou removido).

**5. Records do Java como modelo.** `record Usuario(String nome, String email, ...)` substitui uma classe com getters, setters, `equals` e `toString`. Isso permite comparar o objeto enviado com o recebido em uma linha: `assertThat(atual).isEqualTo(esperado)`.

**6. BDD reaproveita a mesma camada.** Os steps do Cucumber chamam os mesmos clients dos testes JUnit. O Gherkin descreve o comportamento para o negócio; a lógica de requisição não é duplicada.

**7. Configuração externa.** `BASE_URL` pode vir de variável de ambiente, de `-Dbase.url` ou do `config.properties`. O mesmo código roda local, em homologação ou na instância pública sem alteração.

**8. Logs só quando falha.** O console fica limpo; request e response completos aparecem no log quando uma asserção quebra, e sempre ficam anexados no Allure.

## Como rodar

Pré-requisitos: Java 21, Maven 3.9+ e Node 18+.

```bash
# 1. Subir a API local (deixe este terminal aberto)
npx serverest@latest --port 3000

# 2. Rodar todos os testes
mvn test

# Só os testes de smoke
mvn test -Dgroups=smoke

# Só os cenários BDD
mvn test -Dtest=RunCucumberTest

# Contra a instância pública
BASE_URL=https://serverest.dev mvn test

# 3. Abrir o relatório Allure
mvn allure:serve
```

## CI/CD

- **GitHub Actions** (`.github/workflows/api-tests.yml`): roda em push, pull request e manualmente (com filtro de tag), sobe a ServeRest, executa os testes, gera o Allure e publica como artefato. Opcionalmente publica o relatório no GitHub Pages.
- **Azure DevOps** (`azure-pipelines.yml`): mesmo fluxo, com cache do Maven, resultados na aba *Tests* do pipeline e o Allure como artefato.

![Detalhe de um teste no Allure](docs/allure-test-detail.png)

## Autor

**Samuel Melo**, QA Automation Engineer
[LinkedIn](https://www.linkedin.com/in/samuelmelojr/) · [PlayQALab](https://playqalab.com.br/) · [GitHub](https://github.com/samuelmmjr)
