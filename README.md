# RestAssured API Testing Framework

[![API Tests](https://github.com/samuelmmjr/restassured-api-testing-framework/actions/workflows/api-tests.yml/badge.svg)](https://github.com/samuelmmjr/restassured-api-testing-framework/actions/workflows/api-tests.yml)
[![Performance](https://github.com/samuelmmjr/restassured-api-testing-framework/actions/workflows/performance.yml/badge.svg)](https://github.com/samuelmmjr/restassured-api-testing-framework/actions/workflows/performance.yml)
![Java](https://img.shields.io/badge/Java-21-orange)
![RestAssured](https://img.shields.io/badge/RestAssured-5.5-green)
![JUnit](https://img.shields.io/badge/JUnit-5-blue)
![Cucumber](https://img.shields.io/badge/Cucumber-BDD-brightgreen)
![Allure](https://img.shields.io/badge/Allure-Report-yellow)
![k6](https://img.shields.io/badge/k6-Performance-7D64FF)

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
- **k6** para os testes de performance, com limites que reprovam o pipeline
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
performance
├── carga.js       volume esperado, constante
├── pico.js        salto de 4x e volta ao normal
├── capacidade.js  taxa em degraus, para descobrir onde a API satura
└── lib/           limites, massa de dados e chamadas à API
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

## Performance com k6

Os testes medem as duas operações por onde quase todo uso da loja passa: o login e a listagem de produtos.

| Teste | Pergunta que responde | Carga em cada operação |
|---|---|---|
| `carga.js` | A API continua rápida no volume esperado? | 100 req/s por 30 s |
| `pico.js` | Ela aguenta um salto repentino e se recupera depois? | 100 req/s por 10 s, 400 req/s por 15 s, 100 req/s por 10 s |

A taxa é fixa (modelo aberto): se a API fica lenta, o k6 continua enviando no mesmo ritmo, como usuários reais fariam. Com um número fixo de usuários virtuais, a lentidão diminuiria a própria carga e esconderia o problema.

### Limites

O job falha se qualquer um estourar. Cada operação, e cada fase do pico, é cobrada em separado.

| Métrica | Limite |
|---|---|
| p95 na carga, antes do pico e depois do pico | menor que 10 ms |
| p95 durante o pico | menor que 20 ms |
| Requisições com erro | menos de 1% |
| Respostas com status e corpo corretos | mais de 99% |
| Requisições que o k6 não conseguiu enviar no ritmo | menos de 1% |

### Como os limites foram definidos

A ServeRest não tem meta de tempo de resposta publicada, então os limites partem do que foi medido. Eles servem para **detectar regressão**, não para dizer o que um usuário acharia rápido.

**1. Medição no lugar onde o teste roda.** Em 29/12/2026, `carga.js` e `pico.js` rodaram em [10 máquinas do GitHub Actions](https://github.com/samuelmmjr/restassured-api-testing-framework/actions/runs/52559166961), com ServeRest 3.8.0, k6 2.4.0 e 100 produtos criados pelo teste. O pior p95 entre as 10:

| Situação | Login | Listagem |
|---|---|---|
| Carga (100 req/s) | 2,71 ms | 2,99 ms |
| Pico (400 req/s) | 1,74 ms | 2,17 ms |

**2. Busca do ponto de saturação.** Na mesma execução, `capacidade.js` subiu a taxa em degraus em 3 máquinas. O p95 da listagem, da melhor à pior:

| Taxa em cada operação | p95 da listagem |
|---|---|
| 400 req/s | 1,42 a 1,79 ms |
| 600 req/s | 2,08 a 3,58 ms |
| 800 req/s | 3,47 a 15,02 ms |
| 1000 req/s | 5,29 a 179,06 ms, com requisições não enviadas em 2 das 3 máquinas |

**3. Escolha.**

- **Taxa do pico, 400 req/s:** metade da maior taxa que as 3 máquinas sustentaram (800 req/s). Mais perto da saturação, o teste mediria a sorte de cair numa máquina mais rápida.
- **p95 da carga, 10 ms:** cerca de 3 vezes o pior valor medido. A folga absorve a variação entre as máquinas do GitHub.
- **p95 do pico, 20 ms:** acima do pior p95 visto antes da saturação (15,02 ms) e bem abaixo do que aparece depois dela nas máquinas que saturaram (mais de 100 ms).
- **Erros, 1%:** nenhuma das 10 execuções teve erro; a tolerância cobre uma falha isolada de rede.

**O que estes testes não dizem.** O k6 e a API dividem a mesma máquina e não há rede entre eles, então os números não valem para produção. E, com 3 vezes de folga, uma piora pequena passa sem ser notada.

### O limite reprova mesmo?

Sim. Com 20 ms de atraso artificial na rede do runner, o p95 foi para cerca de 42 ms e [os dois jobs falharam](https://github.com/samuelmmjr/restassured-api-testing-framework/actions/runs/52559703045), sem nenhum erro de requisição: só o tempo de resposta reprovou. Para repetir, execute o workflow *Performance* manualmente com `atraso_ms` igual a 20.

### Como rodar os testes de performance

Pré-requisito: [k6 instalado](https://grafana.com/docs/k6/latest/set-up/install-k6/). Os scripts só aceitam `localhost`, para ninguém gerar carga na instância pública por engano.

```bash
# 1. Subir a API local na versão em que os limites foram medidos
npx serverest@3.8.0 --port 3000 --nodoc

# 2. Rodar (em outro terminal)
k6 run performance/carga.js
k6 run performance/pico.js

# Carga por mais tempo
k6 run -e SEGUNDOS=300 performance/carga.js

# Com relatório HTML
K6_WEB_DASHBOARD=true K6_WEB_DASHBOARD_EXPORT=relatorio.html k6 run performance/pico.js
```

Numa máquina mais lenta que as do GitHub, o p95 pode passar do limite sem haver regressão. Para medir de novo, por exemplo ao atualizar a ServeRest, rode `capacidade.js` e ajuste `performance/lib/cenarios.js`.

## CI/CD

- **Performance** (`.github/workflows/performance.yml`): roda carga e pico em jobs separados a cada push na main e pull request, mostra os limites no resumo do job e publica o relatório HTML como artefato.

- **GitHub Actions** (`.github/workflows/api-tests.yml`): roda em push, pull request e manualmente (com filtro de tag), sobe a ServeRest, executa os testes, gera o Allure e publica como artefato. Opcionalmente publica o relatório no GitHub Pages.
- **Azure DevOps** (`azure-pipelines.yml`): mesmo fluxo, com cache do Maven, resultados na aba *Tests* do pipeline e o Allure como artefato.

![Detalhe de um teste no Allure](docs/allure-test-detail.png)

## Autor

**Samuel Melo**, QA Automation Engineer
[LinkedIn](https://www.linkedin.com/in/samuelmelojr/) · [PlayQALab](https://playqalab.com.br/) · [GitHub](https://github.com/samuelmmjr)
