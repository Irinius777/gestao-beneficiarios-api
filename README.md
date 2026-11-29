# Gestão de Beneficiários API

API REST para gerenciamento de beneficiários de um plano de saúde e seus documentos, desenvolvida como solução para o desafio técnico da Ekan.

## Tecnologias

- Java 17
- Spring Boot 4.1.1
- Spring Web MVC
- Spring Security (autenticação HTTP Basic)
- Spring Data JPA / Hibernate
- H2 Database (banco relacional embarcado)
- Bean Validation (incluindo `@CPF` do Hibernate Validator)
- Springdoc OpenAPI / Swagger UI
- Lombok
- JUnit 5, Mockito e AssertJ
- JaCoCo
- Maven Wrapper
- GitHub Actions

## Arquitetura

Arquitetura em camadas, com pacotes organizados por feature (`beneficiario`):

```text
src/main/java/br/com/ekan/beneficiarios
├── beneficiario
│   ├── application
│   │   ├── api          # BeneficiarioAPI (controller) + Requests e Responses
│   │   └── service      # BeneficiarioService e BeneficiarioApplicationService (casos de uso)
│   ├── domain           # Beneficiario e Documento (agregado), TipoDocumento, BeneficiarioRepository (porta) e exceções
│   └── infra            # BeneficiarioInfraRepository (adaptador) + BeneficiarioSpringDataJpaRepository
├── config               # ClockConfig, OpenApiConfig e SecurityConfig
├── handler              # GlobalExceptionHandler (ProblemDetail)
└── utils                # FormatacaoUtils e ValidacaoUtils
```

### Fluxo entre camadas

```text
BeneficiarioAPI -> BeneficiarioService (BeneficiarioApplicationService) -> BeneficiarioRepository (porta, em domain)
                                                                                   ^
                                                                                   |
                                                         BeneficiarioInfraRepository -> BeneficiarioSpringDataJpaRepository
```

- **API**: recebe e valida o Request (Bean Validation) e delega ao service. Responde com `@ResponseStatus`.
- **Service**: orquestra o caso de uso, controla a transação, monta o agregado a partir do Request e devolve o Response.
- **Domain**: `Beneficiario` (raiz do agregado) e `Documento` são entidades JPA com comportamento. Não dependem de outras camadas: o agregado recebe valores primitivos e expõe métodos de negócio (`adicionaDocumento`, `altera`), sem setters. A porta `BeneficiarioRepository` também fica aqui.
- **Infra**: implementa a porta com Spring Data, lança `BeneficiarioNaoEncontradoException` e traduz a violação de CPF único para `CpfJaCadastradoException`.

### Modelo de domínio

```text
Beneficiario 1 ───── * Documento
```

**Beneficiario**

- `idBeneficiario` (UUID gerado pelo JPA)
- `nome`
- `cpf` (validado no Request, guardado só com dígitos e único)
- `telefone` (validado no Request, guardado só com dígitos)
- `dataNascimento`
- `dataInclusao`
- `dataAtualizacao`
- `documentos`

**Documento**

- `idDocumento` (UUID gerado pelo JPA)
- `tipoDocumento` (`RG`, `CNH`, `CERTIDAO_NASCIMENTO`, `COMPROVANTE_RESIDENCIA`, `OUTRO`)
- `descricao`
- `dataInclusao`
- `dataAtualizacao`

`Beneficiario` é a raiz do agregado. `Documento` tem construtor package-private, então só o agregado cria documentos, e a lista exposta por `getDocumentos()` é somente leitura.

O CPF é a chave natural do beneficiário: validado no Request (incluindo os dígitos verificadores), guardado só com dígitos e protegido por uma constraint de unicidade no banco.

> **Desvio do diagrama original:** o diagrama do desafio não possui CPF. A regra de negócio de CPF único e obrigatório foi adicionada intencionalmente, por isso `cpf` é obrigatório no cadastro.

## Autenticação

Todos os endpoints de beneficiário exigem autenticação **HTTP Basic**. Somente a documentação (`/swagger-ui.html` e `/v3/api-docs`) é pública.

As credenciais são configuradas por variáveis de ambiente:

| Variável | Padrão | Descrição |
|---|---|---|
| `EKAN_API_USUARIO` | `admin` | Usuário da API |
| `EKAN_API_SENHA` | `admin` | Senha da API (armazenada com BCrypt em memória) |

Sem cabeçalho `Authorization` válido, a API responde `401 Unauthorized`.

Exemplo com `curl`:

```bash
curl -u admin:admin http://localhost:8080/ekan-beneficiarios/api/beneficiario
```

No Swagger UI, use o botão **Authorize** e informe o mesmo usuário e senha.

Antes de qualquer uso real, troque a senha padrão definindo `EKAN_API_SENHA`.

## Endpoints

Base URL: `http://localhost:8080/ekan-beneficiarios/api`

| Método | Endpoint | Status | Descrição |
|---|---|---|---|
| `POST` | `/beneficiario` | `201` | Cadastra um beneficiário com seus documentos e devolve o id |
| `GET` | `/beneficiario` | `200` | Lista os beneficiários em ordem alfabética, sem os documentos |
| `GET` | `/beneficiario/{idBeneficiario}` | `200` | Busca um beneficiário por id, com os documentos |
| `GET` | `/beneficiario/cpf/{cpf}` | `200` | Busca um beneficiário por CPF, com ou sem máscara |
| `GET` | `/beneficiario/{idBeneficiario}/documentos` | `200` | Lista os documentos de um beneficiário |
| `PUT` | `/beneficiario/{idBeneficiario}` | `200` | Atualiza os dados cadastrais do beneficiário |
| `DELETE` | `/beneficiario/{idBeneficiario}` | `204` | Remove o beneficiário e seus documentos |

### Exemplo de cadastro

```http
POST /ekan-beneficiarios/api/beneficiario
Authorization: Basic YWRtaW46YWRtaW4=
Content-Type: application/json
```

```json
{
  "nome": "Maria da Silva",
  "cpf": "529.982.247-25",
  "telefone": "(11) 99999-9999",
  "dataNascimento": "1990-05-20",
  "documentos": [
    {
      "tipoDocumento": "RG",
      "descricao": "12.345.678-9"
    },
    {
      "tipoDocumento": "CNH",
      "descricao": "12345678900"
    }
  ]
}
```

Resposta `201 Created`:

```json
{
  "idBeneficiario": "3c1f0e6a-6d7b-4f1e-9c2a-0b7d5e4f8a11"
}
```

### Exemplo de consulta por id

```http
GET /ekan-beneficiarios/api/beneficiario/3c1f0e6a-6d7b-4f1e-9c2a-0b7d5e4f8a11
```

Resposta `200 OK`:

```json
{
  "idBeneficiario": "3c1f0e6a-6d7b-4f1e-9c2a-0b7d5e4f8a11",
  "nome": "Maria da Silva",
  "cpf": "52998224725",
  "telefone": "11999999999",
  "dataNascimento": "1990-05-20",
  "dataInclusao": "2026-01-15T10:00:00",
  "dataAtualizacao": "2026-01-15T10:00:00",
  "documentos": [
    {
      "idDocumento": "a1b2c3d4-1111-2222-3333-444455556666",
      "tipoDocumento": "RG",
      "descricao": "12.345.678-9",
      "dataInclusao": "2026-01-15T10:00:00",
      "dataAtualizacao": "2026-01-15T10:00:00"
    }
  ]
}
```

### Exemplo de atualização

```http
PUT /ekan-beneficiarios/api/beneficiario/{idBeneficiario}
Content-Type: application/json
```

```json
{
  "nome": "Maria Souza",
  "telefone": "(11) 98888-8888",
  "dataNascimento": "1992-08-10"
}
```

A atualização altera apenas nome, telefone e data de nascimento. O CPF e os documentos são preservados.

### Exemplo de consulta por CPF

```http
GET /ekan-beneficiarios/api/beneficiario/cpf/529.982.247-25
```

A máscara é opcional. O endpoint aceita `529.982.247-25` e `52998224725`; um CPF inválido devolve `400`.

### Erros

Os erros seguem o formato `ProblemDetail` do Spring:

```json
{
  "type": "about:blank",
  "title": "Erro de validacao",
  "status": 400,
  "detail": "Um ou mais campos sao invalidos",
  "instance": "/ekan-beneficiarios/api/beneficiario",
  "errors": [
    "nome: nome e obrigatorio",
    "cpf: cpf invalido"
  ]
}
```

Status tratados:

- `400 Bad Request`: dados inválidos, JSON malformado, UUID inválido, CPF inválido ou regra de domínio violada.
- `401 Unauthorized`: credenciais ausentes ou inválidas.
- `404 Not Found`: beneficiário inexistente (por id ou por CPF).
- `409 Conflict`: CPF já cadastrado para outro beneficiário.
- `500 Internal Server Error`: erro inesperado.

## Validações

Validações de formato ficam nos Requests (Bean Validation); invariantes do negócio ficam no construtor e nos métodos do domínio.

- `nome`: obrigatório, no máximo 150 caracteres (espaços nas pontas são removidos).
- `cpf`: obrigatório e válido (`@CPF`, com ou sem máscara).
- `telefone`: obrigatório, DDD + 8 ou 9 dígitos, com ou sem máscara.
- `dataNascimento`: obrigatória e não pode ser futura.
- `documentos`: lista opcional; quando enviada, cada documento exige `tipoDocumento` e `descricao`.
- `descricao` do documento: obrigatória, no máximo 255 caracteres.
- O CPF é único no banco. A aplicação verifica antes de salvar e o banco garante a regra em caso de concorrência.

## Logs

Os logs seguem o formato `[marcador] mensagem` e registram só informação que agrega valor:

- `[request]`: uma linha por requisição no controller, apenas com dados não sensíveis (ids e tipos de documento; nunca nome, CPF, telefone ou data de nascimento).
- `[beneficiario-criado]`, `[beneficiario-atualizado]`, `[beneficiario-removido]`: resultado das operações de escrita no service.
- `[cpf-duplicado]`: tentativa de cadastro com CPF existente (sem logar o CPF).

## Como executar

### Pré-requisitos

- Java 17 ou superior
- Nenhuma instalação separada do Maven (o projeto usa Maven Wrapper)

### Rodar a aplicação

No Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

No Linux/macOS:

```bash
./mvnw spring-boot:run
```

A aplicação sobe em `http://localhost:8080/ekan-beneficiarios/api`.

### Swagger UI

```text
http://localhost:8080/ekan-beneficiarios/api/swagger-ui.html
```

Especificação OpenAPI:

```text
http://localhost:8080/ekan-beneficiarios/api/v3/api-docs
```

### Console do H2

```text
http://localhost:8080/ekan-beneficiarios/api/h2-console
```

Configuração:

```text
JDBC URL: jdbc:h2:file:./data/ekan
User Name: sa
Password: (vazio)
```

O console do H2 também exige autenticação Basic.

O banco fica no diretório `./data`, que não é versionado. Para zerar os dados, pare a aplicação e remova a pasta `data`.

### Profile de produção

O profile `prod` desabilita a documentação Swagger/OpenAPI:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=prod
```

## Testes

Para executar todos os testes:

```bash
./mvnw test
```

Para executar a verificação completa do build, com relatório de cobertura do JaCoCo em `target/site/jacoco/index.html`:

```bash
./mvnw verify
```

A suíte cobre:

- Regras de domínio de `Beneficiario` e `Documento`.
- Casos de uso do `BeneficiarioApplicationService` com Mockito e `Clock` fixo.
- Contrato HTTP com `@WebMvcTest`: Bean Validation (CPF, telefone, datas), serialização e tratamento de erros.
- Segurança HTTP: acesso sem credenciais, senha inválida e credenciais válidas (`SegurancaAPITest`).
- Integração real com Spring, JPA e H2: persistência, atualização, remoção em cascata, constraint única de CPF e ordenação.

Os dados de teste ficam centralizados em `BeneficiarioDataHelper`. Os testes de integração usam o profile `test` com H2 em memória.

## Decisões de projeto

- **Camadas por feature**: tudo o que é de beneficiário fica em `beneficiario/`, separado em `application/api`, `application/service`, `domain` e `infra`.
- **Domínio como entidade JPA**: evita duplicar o modelo (entidade de domínio + entidade de persistência + mappers). As regras continuam no domínio, por meio de construtor e métodos de negócio.
- **Domínio sem dependência da API**: o agregado recebe valores primitivos; a conversão do Request acontece no service.
- **Porta de repositório no domínio**: `BeneficiarioRepository` fica em `domain`; o Spring Data fica escondido em `infra`.
- **Request/Response sem mappers**: o Response é criado a partir do domínio, no próprio construtor.
- **`@Transactional` só onde precisa**: escritas no service e leituras que navegam o agregado (`readOnly = true`). A listagem é uma única consulta e o adapter não abre transações próprias.
- **CPF como chave natural**: validado com `@CPF`, coluna única no banco, consulta dedicada e imutável via `PUT`.
- **Clock injetado**: permite testar datas de inclusão e atualização de forma determinística.
- **H2 em arquivo**: atende ao requisito de banco relacional e mantém os dados entre reinícios. Em testes, o H2 é em memória.
- **ProblemDetail**: padroniza respostas de erro conforme a especificação HTTP.
- **Autenticação HTTP Basic**: item opcional do desafio, implementada de forma stateless, com credenciais configuráveis por variável de ambiente.

## Limitações e próximos passos

- Substituir H2 por PostgreSQL/MySQL e adicionar Flyway/Liquibase em um cenário de produção.
- Trocar as credenciais em memória por usuários persistidos, com JWT ou OAuth2, em um cenário real.
- Adicionar paginação e filtros na listagem de beneficiários.
- Criar endpoints para atualizar ou remover documentos individualmente.
- Criar um fluxo específico para correção de CPF, caso o negócio permita alterar a chave natural.

## CI

O workflow em `.github/workflows/ci.yml` executa `./mvnw -B verify` em cada push e pull request para as branches principais, usando Java 17.
