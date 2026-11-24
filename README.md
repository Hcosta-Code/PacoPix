# Projeto PIX

Sistema desenvolvido para a disciplina de **Gerência de Configuração**, com o objetivo de simular o desenvolvimento de um sistema de pagamentos baseado em funcionalidades do **PIX**, utilizando práticas de desenvolvimento colaborativo, controle de versão, revisão de código e organização de ambientes.

O projeto será desenvolvido utilizando **Java e conceitos de Programação Orientada a Objetos (POO)**, seguindo uma arquitetura organizada para facilitar a manutenção, evolução e colaboração entre os integrantes da equipe.

O sistema contemplará funcionalidades relacionadas a usuários, contas bancárias, chaves PIX e transações, seguindo as etapas definidas no projeto da disciplina.

## Equipe

* **Henrique Costa Cavalcante**
* **Ariel Andrade Lima**
* **Carlos Rodrigues Nobre**
* **Pedro Henrique Pinto Vidal**
* **Suéli Raquel Tavares Silva**

## Objetivo

O projeto tem como objetivo simular um ambiente real de desenvolvimento de software, permitindo que a equipe pratique:

* Desenvolvimento colaborativo;
* Programação Orientada a Objetos;
* Controle de versões com Git;
* Gerenciamento de código utilizando GitHub;
* Desenvolvimento utilizando branches;
* Pull Requests;
* Revisão de código;
* Testes automatizados;
* Integração e entrega contínua;
* Organização dos ambientes de desenvolvimento, homologação e produção.

O projeto também busca implementar funcionalidades relacionadas ao PIX, como cadastro de usuários, gerenciamento de contas bancárias, criação e validação de chaves PIX e realização de transações.

## Funcionalidades

Entre as funcionalidades previstas para o sistema estão:

### Usuários e contas

* Cadastrar usuário;
* Atualizar dados do usuário;
* Remover usuário;
* Criar conta bancária;
* Atualizar dados da conta;
* Remover conta bancária.

### PIX

* Receber valor em conta utilizando PIX;
* Transferir valores entre contas utilizando PIX;
* Gerar chave PIX aleatória;
* Validar chaves PIX;
* Associar chave PIX a uma conta.

### Transações

* Executar transações PIX;
* Cancelar transações pendentes;
* Adicionar transações ao histórico;
* Listar transações;
* Filtrar transações por data;
* Consultar saldo da conta.

Outras funcionalidades serão desenvolvidas de acordo com as etapas e entregas definidas para o projeto.

## Observabilidade

A aplicação publica métricas do Micrometer/Prometheus em `http://localhost:8080/actuator/prometheus` e a saúde em `http://localhost:8080/actuator/health`. As requisições HTTP registram histogramas de latência. Logs são emitidos em JSON no console, incluem o campo `correlationId` e mascaram campos sensíveis conhecidos.

Suba a stack completa com `docker compose up --build`. O Prometheus fica disponível em `http://localhost:9090` e coleta métricas a cada 5 segundos; o Grafana fica em `http://localhost:3000` com a fonte de dados Prometheus provisionada. Configure `GRAFANA_ADMIN_USER` e `GRAFANA_ADMIN_PASSWORD` no ambiente para substituir as credenciais locais padrão (`admin`/`admin`).

## Tecnologias utilizadas

### Java

A linguagem principal utilizada no desenvolvimento do sistema será o **Java**.

Java será utilizado para implementar as regras de negócio e os conceitos de **Programação Orientada a Objetos**, permitindo a criação de classes responsáveis por representar entidades como usuários, contas, chaves PIX e transações.

### Spring Boot

O **Spring Boot** será utilizado como base para o desenvolvimento da aplicação.

Ele facilita a configuração e organização de uma aplicação Java e permite a criação da API responsável por disponibilizar as funcionalidades do sistema.

### Spring Web MVC

O **Spring Web MVC** será utilizado para criar os endpoints da aplicação e permitir a comunicação através do protocolo HTTP.

Por meio dele, funcionalidades como cadastro de usuários e criação de contas poderão ser disponibilizadas através de uma API REST.

### Spring Data JPA

O **Spring Data JPA** será utilizado para facilitar o acesso e a persistência dos dados no banco de dados.

Ele permitirá trabalhar com os dados da aplicação utilizando objetos Java, reduzindo a necessidade de escrever consultas SQL manualmente para operações comuns.

### PostgreSQL

O **PostgreSQL** será utilizado como sistema gerenciador de banco de dados.

Ele será responsável por armazenar de forma persistente as informações utilizadas pelo sistema, como usuários, contas, chaves PIX e transações.

### PostgreSQL Driver

O **PostgreSQL Driver** será utilizado para permitir a comunicação entre a aplicação Java e o banco de dados PostgreSQL.

Ele funciona como uma ponte entre a aplicação e o banco de dados, permitindo que o sistema estabeleça uma conexão com o PostgreSQL e execute operações de persistência.

### Spring Security

O **Spring Security** será utilizado para implementar mecanismos relacionados à segurança da aplicação, como autenticação e autorização.

Ele permitirá que o sistema controle o acesso aos recursos e funcionalidades da API.

### Validation

A dependência de **Validation** será utilizada para validar os dados recebidos pela aplicação.

Ela permitirá definir regras para os dados de entrada, evitando que informações inválidas sejam processadas pelo sistema.

### JUnit

O **JUnit** será utilizado para a criação dos testes automatizados da aplicação.

Os testes terão como objetivo verificar o comportamento das funcionalidades implementadas e ajudar a identificar problemas durante o desenvolvimento.

### Maven

O **Maven** será utilizado para gerenciamento do projeto Java.

Ele será responsável pelo gerenciamento das dependências, configuração do projeto e processo de compilação.

### Lombok

O **Lombok** será utilizado para reduzir código repetitivo nas classes Java.

Por meio de anotações, ele pode gerar automaticamente métodos como getters, setters, construtores e outros elementos comuns das classes.

### Git

O **Git** será utilizado para o controle de versão do código-fonte.

Cada funcionalidade será desenvolvida em uma branch própria, permitindo que os integrantes trabalhem de forma independente e organizada.

### GitHub

O **GitHub** será utilizado para hospedar o repositório do projeto e realizar o gerenciamento do desenvolvimento colaborativo.

O projeto utilizará **branches, commits e Pull Requests**, permitindo que as alterações sejam revisadas antes de serem integradas à branch principal.

## Organização do desenvolvimento

As funcionalidades serão desenvolvidas separadamente em branches específicas.

Exemplo:

```text
main
│
├── feature/cadastro-usuario
├── feature/atualizacao-usuario
├── feature/remocao-usuario
├── feature/criacao-conta
└── feature/chave-pix
```

Após a implementação de uma funcionalidade, será criado um **Pull Request** para que o código possa ser revisado e posteriormente integrado à `main`.

Essa organização permite acompanhar a participação de cada integrante através do histórico de commits e Pull Requests.

## Padrão de Commits

Para manter o histórico do projeto organizado, os commits devem ser **coesos** e estar relacionados a uma única alteração ou responsabilidade.

### Regras gerais

Um commit deve tratar de um **único tema**.

Deve-se evitar misturar mudanças diferentes no mesmo commit.

Exemplo de commit inadequado:

```text
corrigindo bug X e adicionando campo Y
```

O uso de "e" normalmente indica que existem duas responsabilidades diferentes. Nesse caso, as alterações devem ser separadas em dois commits.

### Benefícios de commits coesos

* Melhor controle do histórico de alterações;
* Melhor visualização durante o code review;
* Maior facilidade para reverter mudanças;
* Melhor compreensão das alterações realizadas por cada integrante.

## Tipos de Commit

### `feat/` — Nova funcionalidade

Utilizado quando uma nova funcionalidade é adicionada ao sistema.

Exemplo:

```text
feat/ criando UserService
```

### `fix/` — Correção de bug ou falha

Utilizado para corrigir problemas existentes no sistema.

Exemplo:

```text
fix/ correção de erro ao criar um usuário sem foto de perfil
```

### `style/` — Ajustes visuais ou de formatação

Utilizado para alterações visuais ou de formatação que não modificam as regras de negócio.

Exemplo:

```text
style/ alterando a cor de fundo do menu do painel de usuário
```

### `refactor/` — Refatoração

Utilizado para melhorias internas no código sem alterar seu comportamento.

Exemplo:

```text
refactor/ refatorando o UserService, melhor separação de responsabilidades entre métodos
```

### `chore/` — Tarefas gerais

Utilizado para tarefas gerais de configuração, manutenção e organização do projeto.

Exemplo:

```text
chore/ configurando regras do prettier e eslint
```

### `build/` — Build e Deploy

Utilizado para alterações relacionadas ao processo de build ou deploy.

#### Nova funcionalidade no build

```text
build(feat)/ criando arquivo com as configurações de deploy
```

#### Correção no build

```text
build(fix)/ corrigindo configuração do build
```

#### Refatoração do build

```text
build(refactor)/ melhorando configuração do processo de build
```

### `docs/` — Documentação

Utilizado para alterações na documentação do projeto.

#### Nova documentação

```text
docs(feat)/ adicionando documentação da API
```

#### Correção da documentação

```text
docs(fix)/ corrigindo informações da documentação
```

#### Refatoração da documentação

```text
docs(refactor)/ reorganizando estrutura da documentação
```

Exemplo:

```text
docs(refactor)/ mudando a forma de nomenclatura dos commits
```

### `test/` — Testes automatizados

Utilizado para alterações relacionadas aos testes automatizados.

#### Novos testes

```text
test(feat)/ criando teste para o UserService
```

#### Correção de testes

```text
test(fix)/ corrigindo teste de cadastro de usuário
```

#### Refatoração de testes

```text
test(refactor)/ melhorando estrutura dos testes do UserService
```

### `release/` — Preparação de versão

Utilizado para preparar uma nova versão do projeto para lançamento.

Exemplo:

```text
release/ preparando versão 1.4.0
```

## Exemplos de commits no projeto

Alguns exemplos aplicados diretamente ao projeto PIX:

```text
feat/ criando entidade Usuario
```

```text
feat/ implementando cadastro de usuario
```

```text
feat/ criando UsuarioRepository
```

```text
test(feat)/ criando testes para cadastro de usuario
```

```text
fix/ corrigindo validação do email do usuario
```

```text
refactor/ separando responsabilidades do UsuarioService
```

```text
docs(feat)/ documentando endpoints de usuario
```

```text
chore/ configurando conexao com PostgreSQL
```

```text
build(feat)/ configurando imagem Docker da aplicação
```

## Gerência de Configuração

A gerência do código será realizada utilizando Git e GitHub.

Cada integrante deverá realizar commits regulares durante o desenvolvimento. As funcionalidades serão separadas em branches e posteriormente integradas à `main` através de Pull Requests.

Os Pull Requests serão revisados pelo coordenador da equipe antes do merge, seguindo a proposta da disciplina de realizar revisão de código e acompanhar a participação dos integrantes através do histórico do projeto.

## Ambientes

O projeto também considera a utilização de diferentes ambientes durante o processo de desenvolvimento:

* **DEV (Development):** ambiente utilizado pelos desenvolvedores para implementação e testes iniciais;
* **HOM (Homologação):** ambiente destinado à validação das funcionalidades antes da disponibilização em produção;
* **PRD (Produção):** ambiente final destinado à utilização do sistema.

A organização dos ambientes faz parte dos objetivos da disciplina de Gerência de Configuração.

## Estrutura do projeto

A aplicação seguirá uma organização baseada na separação das responsabilidades:

```text
src/
├── main/
│   ├── java/
│   │   └── com/pacopix/
│   │       ├── controller/
│   │       ├── service/
│   │       ├── repository/
│   │       ├── model/
│   │       ├── dto/
│   │       └── exception/
│   │
│   └── resources/
│       └── application.properties
│
└── test/
    └── java/
```

Essa estrutura busca manter o código organizado e facilitar a evolução do sistema durante as diferentes etapas do projeto.

## Disciplina

**Universidade Federal do Ceará — Campus Quixadá**

**Disciplina:** Gerência de Configuração

**Projeto:** PIX
