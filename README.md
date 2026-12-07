# Acompanhamento de Pacientes Internados

Sistema web para acompanhamento de pacientes internados em um hospital, com cadastro, consulta automática de endereço pelo CEP, registro de sinais vitais, identificação de febre e controle de alta hospitalar.

O projeto utiliza uma arquitetura separada entre back-end e front-end, com banco de dados MySQL, ambiente conteinerizado com Docker e gerenciamento de estrutura do banco utilizando Flyway.

> **Observação:** Todos os dados utilizados no projeto são fictícios. Este projeto possui finalidade educacional.

## Tecnologias utilizadas

| Camada | Tecnologias |
|---|---|
| Back-end | Java 17, Spring Boot 3.5, Spring Data JPA, Bean Validation |
| Front-end | React 19, TypeScript, Vite, React Router |
| Banco de dados | MySQL 8.4 |
| Migrations | Flyway |
| Infraestrutura | Docker, Docker Compose |
| Testes | JUnit 5, Mockito, MockMvc, H2 |
| Integração externa | ViaCEP |

## Funcionalidades

- **Listagem de pacientes internados:** visualização dos pacientes, leitos, idades e datas de internação.
- **Identificação de febre:** pacientes com febre recebem destaque visual na listagem, com linha vermelha e selo de identificação.
- **Cadastro de pacientes:** registro de nome, data de nascimento, CPF, CEP, leito e data de internação.
- **Consulta automática de CEP:** preenchimento do endereço utilizando a API ViaCEP.
- **Validação de CPF:** validação dos dígitos verificadores e impedimento de cadastros duplicados.
- **Detalhes do paciente:** visualização dos dados cadastrais e histórico de sinais vitais.
- **Registro de sinais vitais:** temperatura, frequência cardíaca e pressão arterial.
- **Histórico de sinais vitais:** registros apresentados do mais recente para o mais antigo.
- **Controle de alta:** registro da data e hora da alta, impedindo novos registros de sinais vitais após a saída do paciente.
- **Cálculo de idade:** idade calculada automaticamente a partir da data de nascimento.

## Executando com Docker

A aplicação utiliza Docker Compose para subir automaticamente os três serviços:

- MySQL: banco de dados.
- Back-end: API Spring Boot.
- Front-end: aplicação React.

### Pré-requisitos

- Docker instalado.
- Docker Compose disponível (Docker Compose V2).

Não é necessário instalar Java, Maven, Node.js ou MySQL localmente para executar a aplicação pelo Docker.

### 1. Clonar o repositório

```bash
git clone URL_DO_REPOSITORIO
```

Entre na pasta do projeto:

```bash
cd nome-do-projeto
```

### 2. Subir a aplicação

Execute na raiz do projeto:

```bash
docker compose up --build -d
```

O Docker irá construir as imagens e iniciar os containers, respeitando a dependência entre os serviços.

O back-end aguarda o MySQL ficar saudável por meio do healthcheck antes de iniciar.

### 3. Acessar a aplicação

Após a inicialização, acesse:

| Serviço | Endereço |
|---|---|
| Front-end | http://localhost:3000 |
| Back-end (API) | http://localhost:8080 |
| MySQL | localhost:3307 |

### 4. Visualizar os logs

Para acompanhar os logs de todos os serviços:

```bash
docker compose logs -f
```

Somente do back-end:

```bash
docker compose logs -f backend
```

### 5. Parar a aplicação

```bash
docker compose down
```

Os dados do banco são armazenados em um volume persistente chamado `mysql-data`, portanto, parar os containers não apaga os dados.

Para remover também o volume e apagar os dados persistidos:

```bash
docker compose down -v
```

> **Atenção:** o último comando remove os dados armazenados no banco de dados.

## Banco de dados e Flyway

O gerenciamento da estrutura do banco de dados é realizado pelo **Flyway**, substituindo a criação automática de tabelas pelo Hibernate.

As migrations ficam armazenadas em:

```text
backend/
└── src/
    └── main/
        └── resources/
            └── db/
                └── migration/
                    └── V1__criar_tabelas.sql
```

A primeira migration é responsável pela criação das tabelas:

- `pacientes`
- `sinais_vitais`

Também são definidas as restrições de integridade, incluindo CPF único e relacionamento entre pacientes e sinais vitais.

### Estratégia de versionamento

As migrations seguem o padrão de nomenclatura do Flyway:

```text
V1__criar_tabelas.sql
V2__descricao_da_alteracao.sql
V3__outra_alteracao.sql
```

Quando o back-end inicia, o Flyway verifica as migrations pendentes e executa aquelas que ainda não foram aplicadas.

O histórico de execução fica armazenado na tabela `flyway_schema_history`.

O Hibernate está configurado com:

```properties
spring.jpa.hibernate.ddl-auto=validate
```

Dessa forma, o Hibernate apenas valida se a estrutura do banco corresponde às entidades da aplicação, enquanto o Flyway fica responsável pelas alterações estruturais.

##  Testes

Os testes automatizados utilizam:

- JUnit 5
- Mockito
- MockMvc
- H2 (banco de dados em memória)

Para executar os testes localmente, é necessário Java 17 e Maven.

Na pasta do back-end, execute:

```bash
cd backend
mvn test
```

Os testes utilizam o banco H2 em memória e simulam as chamadas ao ViaCEP, não dependendo de uma instância do MySQL nem de acesso à internet.

No ambiente de testes, o Flyway fica desabilitado e o Hibernate utiliza `create-drop` para preparar a estrutura temporária do banco.

### Regras de negócio testadas

| Regra | Cobertura |
|---|---|
| Impedir dois pacientes com o mesmo CPF | Testes unitários e de integração |
| Validar CPF | Testes de integração |
| Tratar CEP inexistente | Testes unitários e de integração |
| Classificar febre a partir de 37,8 °C | Teste parametrizado e testes de serviço |
| Não permitir sinais vitais após a alta | Testes unitários e de integração |
| Registrar alta do paciente | Testes unitários e de integração |
| Calcular idade corretamente | Testes unitários |
| Registrar sinais vitais e histórico | Testes unitários e de integração |

São **29 cenários de teste**, incluindo os casos parametrizados de temperatura.

## API REST

A API disponibiliza os seguintes endpoints:

| Método | Rota | Descrição |
|---|---|---|
| GET | `/api/cep/{cep}` | Consulta endereço pelo CEP |
| POST | `/api/pacientes` | Cadastra um paciente |
| GET | `/api/pacientes?internados=true` | Lista pacientes internados |
| GET | `/api/pacientes?internados=false` | Lista todos os pacientes, incluindo os que tiveram alta |
| GET | `/api/pacientes/{id}` | Consulta os detalhes de um paciente |
| POST | `/api/pacientes/{id}/alta` | Registra a alta do paciente |
| POST | `/api/pacientes/{id}/sinais-vitais` | Registra sinais vitais |
| GET | `/api/pacientes/{id}/sinais-vitais` | Consulta o histórico de sinais vitais |

### Principais códigos de resposta

| Código | Descrição |
|---|---|
| 200 | Requisição realizada com sucesso |
| 201 | Recurso criado com sucesso |
| 400 | Dados inválidos ou erro de validação |
| 404 | Paciente ou CEP não encontrado |
| 409 | CPF duplicado ou operação não permitida após a alta |
| 503 | Serviço ViaCEP indisponível |

As respostas de validação apresentam mensagens específicas para os campos inválidos.

## 📋 Regras de negócio e decisões técnicas

**Identificação de febre**

A temperatura é considerada febre quando maior ou igual a 37,8 °C. A comparação utiliza `BigDecimal`, evitando problemas de precisão com números decimais.

Na listagem, o paciente é destacado quando seu último sinal vital registrado indica febre. Pacientes que receberam alta não recebem esse destaque.

**CPF único**

O CPF passa pela validação dos dígitos verificadores, é armazenado somente com números e possui restrição `UNIQUE` no banco de dados, garantindo a integridade mesmo em requisições simultâneas.

**Consulta de CEP**

A consulta ao ViaCEP é realizada pelo back-end, com timeout de 3 segundos para conexão e leitura.

O endereço é consultado novamente durante o cadastro, garantindo que os dados persistidos sejam provenientes do serviço de consulta.

**Alta hospitalar**

A alta registra data e hora. Depois desse procedimento, não é permitido registrar novos sinais vitais ou realizar uma segunda alta para o mesmo paciente.

**Validação dos sinais vitais**

São utilizadas faixas de validação para evitar erros de digitação:

| Sinal vital | Intervalo permitido |
|---|---|
| Temperatura | 30,0 a 45,0 °C |
| Frequência cardíaca | 20 a 250 bpm |
| Pressão sistólica | 40 a 300 |
| Pressão diastólica | 20 a 200 |

A temperatura aceita no máximo uma casa decimal.

**Persistência e migrations**

O Flyway gerencia a evolução do esquema do banco por migrations versionadas, enquanto o Hibernate utiliza `validate` para conferir a compatibilidade entre as entidades e as tabelas.

## Estrutura do projeto

```text
.
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/org/hospital/acompanhamento/
│   │   │   │   ├── cep/
│   │   │   │   ├── excecao/
│   │   │   │   ├── paciente/
│   │   │   │   └── sinalvital/
│   │   │   └── resources/
│   │   │       ├── db/migration/
│   │   │       └── application.properties
│   │   └── test/
│   └── Dockerfile
│
├── frontend/
│   ├── src/
│   │   ├── pages/
│   │   ├── api.ts
│   │   ├── format.ts
│   │   ├── types.ts
│   │   └── App.tsx
│   └── Dockerfile
│
└── docker-compose.yml
```

## Aprendizados

Este projeto permitiu trabalhar com conceitos importantes do desenvolvimento de aplicações web:

- Desenvolvimento de APIs REST com Spring Boot.
- Organização em camadas e separação de responsabilidades.
- Persistência de dados utilizando Spring Data JPA.
- Validação de dados com Bean Validation.
- Versionamento de banco de dados com Flyway.
- Conteinerização e orquestração de serviços com Docker Compose.
- Integração com serviços externos.
- Testes unitários e de integração.
- Desenvolvimento de interfaces com React e TypeScript.

---

**Projeto desenvolvido para fins de estudo e prática de desenvolvimento full stack.**
