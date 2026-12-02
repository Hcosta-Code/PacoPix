# PacoPix

Aplicação web para simulação de operações Pix. Permite cadastrar usuários e contas, gerenciar chaves Pix, realizar e agendar transferências e consultar o histórico de movimentações. O projeto é desenvolvido para a disciplina de Gerência de Configuração da Universidade Federal do Ceará, Campus Quixadá.

## Equipe

- Henrique Costa Cavalcante
- Ariel Andrade Lima
- Carlos Rodrigues Nobre
- Pedro Henrique Pinto Vidal
- Suéli Raquel Tavares Silva

## Objetivo

O PacoPix é um projeto acadêmico para praticar desenvolvimento colaborativo e gerenciamento de configuração. A aplicação reúne operações de usuários, contas e transferências Pix em uma aplicação Java com persistência em PostgreSQL.

## Funcionalidades

### Usuários e contas

- Cadastro, edição de perfil e encerramento de usuário.
- Criação, edição e encerramento de contas.
- Definição do limite diário de transferência Pix.
- Autenticação de usuários e validação por PIN nas operações financeiras.

### PIX

- Criação e gerenciamento de chaves Pix, incluindo geração de chave aleatória.
- Transferência entre contas por chave Pix.
- Aprovação e cancelamento de transações pendentes, além de estorno quando permitido.
- Bloqueio e desbloqueio de conta associado à análise de transações.
- Agendamento e cancelamento de transferências.
- Cadastro de contatos, consulta e filtragem do histórico de transações.

### Notificações e histórico

- Registro de notificações dentro da aplicação.
- Envio opcional de notificações por e-mail quando o SMTP estiver configurado.
- Registro de atividades do usuário.

## Configuração do ambiente local

### Pré-requisitos

- Git.
- Docker Engine e Docker Compose v2, para executar a stack em contêineres ou somente o banco de dados.
- Java 21 e Maven, para executar a aplicação diretamente na máquina. O repositório também inclui o Maven Wrapper (`mvnw`).

### Configuração com Docker Compose

1. Clone o repositório e acesse a pasta do projeto:

   ```bash
   git clone <URL_DO_REPOSITORIO>
   cd PacoPix
   ```

2. Crie o arquivo local de variáveis de ambiente:

   ```bash
   cp .env.example .env
   ```

3. Revise o `.env`. Defina valores locais para `POSTGRES_DB`, `POSTGRES_USER` e `POSTGRES_PASSWORD`. Para notificações por e-mail, configure `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD` e `MAIL_FROM`. Sem essas configurações, as notificações continuam disponíveis dentro da aplicação, mas o envio de e-mail fica desativado.

4. Suba a aplicação, o banco de dados e os serviços de observabilidade:

   ```bash
   docker compose up --build
   ```

   Para executar em segundo plano, use `docker compose up --build -d`.

5. Acesse os serviços:

   - Aplicação: <http://localhost:8080>
   - Prometheus: <http://localhost:9090>
   - Grafana: <http://localhost:3000>

   O Grafana usa `admin`/`admin` como credenciais locais padrão. Para alterá-las, defina `GRAFANA_ADMIN_USER` e `GRAFANA_ADMIN_PASSWORD` no `.env` antes de iniciar os contêineres.

As migrações do Flyway são aplicadas automaticamente quando a aplicação inicia. O PostgreSQL fica disponível na máquina na porta `5433`; dentro da rede Docker, a aplicação conecta-se ao serviço `postgres` na porta `5432`.

Para acompanhar os logs, execute `docker compose logs -f app`. Para parar os serviços sem remover os dados persistidos, execute `docker compose down`. Os dados do PostgreSQL ficam no volume `postgres_data`.

### Execução da aplicação fora do Docker

O banco de dados pode continuar no Docker enquanto a aplicação roda localmente:

1. Crie e configure o `.env` conforme descrito acima.
2. Inicie somente o PostgreSQL:

   ```bash
   docker compose up -d postgres
   ```

3. Carregue as variáveis e configure a conexão local com a porta publicada pelo Compose:

   ```bash
   set -a
   source .env
   set +a
   export SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5433/${POSTGRES_DB}"
   export SPRING_DATASOURCE_USERNAME="$POSTGRES_USER"
   export SPRING_DATASOURCE_PASSWORD="$POSTGRES_PASSWORD"
   ```

4. Inicie a aplicação com Java 21:

   ```bash
   bash mvnw spring-boot:run
   ```

   Caso o Maven esteja instalado, também é possível usar `mvn spring-boot:run`.

O arquivo `.env` é local e não deve ser versionado. O repositório o exclui pelo `.gitignore`; mantenha credenciais reais fora dos commits.

## Observabilidade

A aplicação disponibiliza os endpoints de saúde e métricas:

- Saúde: <http://localhost:8080/actuator/health>
- Métricas Prometheus: <http://localhost:8080/actuator/prometheus>

O Prometheus coleta as métricas da aplicação a cada cinco segundos. O Grafana é provisionado com uma fonte de dados Prometheus. Os logs da aplicação são emitidos em JSON no console e configurados para mascarar campos sensíveis conhecidos.

## Tecnologias utilizadas

### Java

Java 21 é a linguagem usada para implementar as regras de negócio e a aplicação.

### Spring Boot

Spring Boot configura e integra os componentes da aplicação.

### Spring Web MVC e Thymeleaf

Spring Web MVC trata as requisições HTTP e os controladores. Thymeleaf renderiza as páginas HTML da aplicação.

### Spring Data JPA e Hibernate

Spring Data JPA e Hibernate fazem o mapeamento entre as entidades Java e as tabelas do banco de dados.

### PostgreSQL

PostgreSQL armazena usuários, contas, chaves, transações, notificações e demais dados da aplicação.

### Flyway

Flyway controla a evolução do esquema do banco por meio de migrações versionadas executadas na inicialização.

### Spring Security

Spring Security gerencia a autenticação e as regras de acesso da aplicação.

### Spring Validation

Spring Validation valida dados recebidos pela aplicação.

### Spring Actuator, Micrometer e Prometheus

Spring Actuator publica endpoints operacionais. Micrometer registra métricas, que são coletadas pelo Prometheus e podem ser consultadas no Grafana.

### JUnit

JUnit e as dependências de teste do Spring Boot são usados nos testes automatizados do projeto.

Para executar os testes:

```bash
bash mvnw test
```

### Maven

Maven gerencia dependências e tarefas de compilação. O projeto inclui o Maven Wrapper para execução sem uma instalação global do Maven.

### Docker

Docker Compose executa a aplicação, o PostgreSQL, o Prometheus e o Grafana em contêineres.

### Lombok

Lombok reduz código repetitivo nas classes Java por meio de anotações.

### Git e GitHub

Git controla as versões do código. GitHub hospeda o repositório e permite colaboração por branches e Pull Requests.

## Organização do desenvolvimento

As alterações devem ser desenvolvidas em branches específicas e integradas após revisão por Pull Request. A branch base definida pelo fluxo do repositório deve ser usada como origem das novas branches.

Exemplo de organização:

```text
develop
├── feature/cadastro-usuario
├── feature/gerenciamento-conta
├── feature/chaves-pix
└── feature/transferencias
```

Cada Pull Request deve descrever a alteração e permitir a revisão antes do merge.

## Padrão de Commits

Cada commit deve tratar de uma alteração coesa. Mudanças com objetivos diferentes devem ser separadas para facilitar a revisão e a manutenção do histórico.

## Tipos de Commit

Os exemplos abaixo seguem as categorias adotadas pelo projeto:

### `feat/` — Nova funcionalidade

```text
feat/ adiciona agendamento de transferência
```

### `fix/` — Correção de defeito

```text
fix/ corrige validação de chave Pix
```

### `style/` — Formatação ou apresentação

```text
style/ ajusta espaçamento do formulário de cadastro
```

### `refactor/` — Alteração interna sem mudança de comportamento

```text
refactor/ separa validações do serviço de usuários
```

### `chore/` — Manutenção e configuração

```text
chore/ atualiza configuração local do projeto
```

### `build/` — Build e empacotamento

```text
build/ atualiza configuração da imagem Docker
```

### `docs/` — Documentação

```text
docs/ atualiza instruções de execução local
```

### `test/` — Testes automatizados

```text
test/ adiciona testes para o serviço de contas
```

### `release/` — Preparação de versão

```text
release/ prepara versão 1.4.0
```

## Exemplos de commits no projeto

```text
feat/ implementa cadastro de usuário
feat/ adiciona gerenciamento de chaves Pix
fix/ corrige cálculo do limite diário
refactor/ separa regras de transferência do controlador
test/ adiciona testes para cadastro de conta
docs/ documenta configuração do ambiente Docker
build/ configura serviço Prometheus no Compose
```

## Gerência de Configuração

O código-fonte é versionado com Git e hospedado no GitHub. O desenvolvimento é organizado em branches, commits coesos e Pull Requests. As alterações devem passar por revisão antes de serem integradas à branch base do projeto.

## Ambientes

- **DEV (desenvolvimento):** execução local ou por Docker Compose para implementar e validar alterações.
- **HOM (homologação):** ambiente de validação antes da publicação.
- **PRD (produção):** ambiente destinado à execução da versão publicada.

As configurações específicas de cada ambiente devem ser fornecidas por variáveis de ambiente. Credenciais não devem ser incluídas no código ou nos arquivos versionados.

## Estrutura do projeto

```text
src/
├── main/
│   ├── java/com/pacopix/pacopix_app/
│   │   ├── config/       configuração da aplicação e segurança
│   │   ├── controller/   controladores e rotas HTTP
│   │   ├── dto/          objetos de entrada e resposta
│   │   ├── entity/       entidades persistidas
│   │   ├── enums/        estados e tipos do domínio
│   │   ├── repository/   acesso a dados
│   │   ├── scheduler/    tarefas agendadas
│   │   └── service/      regras de negócio
│   └── resources/
│       ├── db/migration/ migrações Flyway
│       ├── templates/    páginas Thymeleaf
│       └── application.properties
└── test/java/            testes automatizados
```

Arquivos de execução e observabilidade ficam na raiz do repositório, incluindo `Dockerfile`, `docker-compose.yml`, `prometheus.yml` e a pasta `grafana/`.

## Disciplina

**Universidade:** Universidade Federal do Ceará — Campus Quixadá

**Disciplina:** Gerência de Configuração

**Projeto:** PacoPix
