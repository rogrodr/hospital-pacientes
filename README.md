# Acompanhamento de Pacientes Internados

Sistema simples para acompanhar pacientes internados em um hospital: cadastro com endereço preenchido pelo CEP, registro de sinais vitais com destaque para febre e alta do paciente.

> Todos os dados usados no projeto são fictícios.

## Stack

| Camada | Tecnologia |
|---|---|
| Back-end | Java 17, Spring Boot 3.5, Spring Data JPA, Bean Validation |
| Front-end | React 19, TypeScript, Vite, React Router |
| Banco de dados | MySQL 8 |
| Testes | JUnit 5, Mockito, MockMvc (banco H2 em memória nos testes) |

## Pré-requisitos

- Java 17 ou superior
- Maven 3.9 ou superior (ou uma IDE como o IntelliJ, que já traz o Maven)
- MySQL 8 rodando em `localhost:3306`
- Node.js 20.19 ou superior

## Como rodar

### 1. Banco de dados

Basta ter o MySQL ligado. O banco `hospital` e as tabelas são criados automaticamente na primeira execução.

A conexão está em `backend/src/main/resources/application.properties`, com usuário `root` e senha `root`. Se o seu MySQL usa outra senha, altere estas linhas:

```properties
spring.datasource.username=root
spring.datasource.password=root
```

### 2. Back-end

```bash
cd backend
mvn spring-boot:run
```

Também é possível executar a classe `BackendApplication` pela IDE. A API sobe em `http://localhost:8080`.

### 3. Front-end

Em outro terminal:

```bash
cd frontend
npm install
npm run dev
```

Acesse `http://localhost:5173`. O Vite encaminha as chamadas `/api` para a porta 8080, então não é preciso configurar CORS.

## Como rodar os testes

```bash
cd backend
mvn test
```

Os testes usam um banco H2 em memória e simulam a chamada ao ViaCEP, então **não precisam de MySQL nem de internet**. São 29 testes cobrindo as regras abaixo.

| Regra | Onde é testada |
|---|---|
| Não existem dois pacientes com o mesmo CPF | `PacienteServiceTest`, `FluxoInternacaoIntegracaoTest` |
| CEP inexistente retorna erro claro | `PacienteServiceTest`, `FluxoInternacaoIntegracaoTest` |
| Febre a partir de 37,8 °C (37,7 não é febre) | `SinalVitalTest`, `SinalVitalServiceTest`, `FluxoInternacaoIntegracaoTest` |
| Sem sinais vitais depois da alta | `SinalVitalServiceTest`, `FluxoInternacaoIntegracaoTest` |
| Alta do paciente | `PacienteTest`, `PacienteServiceTest`, `FluxoInternacaoIntegracaoTest` |
| Idade do paciente (extra) | `PacienteTest` |

## Funcionalidades

- **Lista de pacientes internados**, com destaque (linha vermelha e selo) para quem está com febre.
- **Cadastro de paciente** com nome, data de nascimento, CPF, CEP, leito e data de internação. Ao informar o CEP, o endereço é preenchido automaticamente pelo ViaCEP; se o CEP não existir, aparece uma mensagem de erro.
- **Página do paciente** com os dados, o histórico de sinais vitais, o formulário de novo registro e o botão de alta.
- **Idade** do paciente exibida nas telas (item opcional do desafio).

## API

| Método | Rota | Descrição |
|---|---|---|
| GET | `/api/cep/{cep}` | Consulta o endereço no ViaCEP |
| POST | `/api/pacientes` | Cadastra um paciente |
| GET | `/api/pacientes?internados=true` | Lista os pacientes (`false` inclui quem teve alta) |
| GET | `/api/pacientes/{id}` | Detalhe do paciente |
| POST | `/api/pacientes/{id}/alta` | Dá alta ao paciente |
| POST | `/api/pacientes/{id}/sinais-vitais` | Registra sinais vitais |
| GET | `/api/pacientes/{id}/sinais-vitais` | Histórico, do mais recente para o mais antigo |

Códigos de erro principais: `400` (dados inválidos, com o detalhe por campo), `404` (paciente ou CEP não encontrado), `409` (CPF duplicado ou paciente que já teve alta) e `503` (ViaCEP indisponível).

## Decisões e premissas

- **Febre:** temperatura maior ou igual a 37,8 °C. A comparação usa `BigDecimal`, para não haver erro de arredondamento com decimais.
- **Febre na lista:** o enunciado não define como destacar o paciente. Considerei que o paciente está com febre quando o **último** sinal vital registrado tem febre. No histórico, cada registro febril aparece marcado. Quem teve alta não é destacado.
- **CPF único:** verificado no serviço (para devolver uma mensagem clara) e também por uma restrição `UNIQUE` no banco, que protege contra requisições simultâneas. O CPF tem os dígitos verificadores validados e é salvo apenas com números.
- **ViaCEP no back-end:** a consulta é feita pelo servidor, com timeout de 3 segundos. Assim a regra fica em um só lugar, é fácil de testar com mock e não depende de CORS. O CEP é consultado de novo no cadastro, então o endereço salvo sempre vem do ViaCEP. CEPs gerais de cidade (como os de cidades pequenas) retornam logradouro e bairro vazios, e o sistema aceita esse caso.
- **Alta:** registra a data e a hora. Depois dela, tentar registrar sinais vitais ou dar alta de novo retorna erro `409`.
- **Validação dos sinais vitais:** faixas amplas apenas para barrar erros de digitação (temperatura de 30 a 45 °C, frequência cardíaca de 20 a 250 bpm, pressão sistólica de 40 a 300 e diastólica de 20 a 200). A temperatura aceita no máximo uma casa decimal. A data e a hora são opcionais e, se não vierem, o servidor usa o momento atual.
- **Banco de dados:** as tabelas são criadas pelo Hibernate (`ddl-auto=update`). Em um sistema em produção eu usaria migrations versionadas, mas para o escopo do desafio isso seria excesso.
- **Organização do código:** o back-end é dividido por funcionalidade (`paciente`, `sinalvital`, `cep`, `excecao`), cada uma com seu controller, serviço, repositório e DTOs. As entidades não são expostas diretamente pela API.
- **Limitação conhecida:** a listagem consulta o último sinal vital de cada paciente separadamente (problema N+1). É aceitável para o volume deste sistema; em escala, eu trocaria por uma consulta única.

## Estrutura do projeto

```
.
├── backend/
│   └── src/
│       ├── main/java/org/hospital/acompanhamento/
│       │   ├── cep/          # consulta ao ViaCEP
│       │   ├── excecao/      # exceções de negócio e tratamento de erros
│       │   ├── paciente/     # entidade, regras, controller e DTOs
│       │   └── sinalvital/   # entidade, regras, controller e DTOs
│       └── test/             # testes unitários e de integração
└── frontend/
    └── src/
        ├── pages/            # lista, cadastro e detalhe do paciente
        ├── api.ts            # chamadas à API
        ├── format.ts         # formatação de CPF, CEP, datas e temperatura
        └── types.ts          # tipos TypeScript
```
