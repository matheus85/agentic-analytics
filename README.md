# Agentic Analytics

![CI](https://github.com/matheus85/agentic-analytics/actions/workflows/ci.yml/badge.svg)

Sistema multi-agente em Java que responde perguntas sobre dados de suporte em **linguagem natural**. Você pergunta algo como *"qual o tempo médio de resolução por categoria?"* e a aplicação gera o SQL, consulta o banco e devolve uma análise com insights, sem você precisar escrever nenhuma query.

![Demonstração: pergunta em linguagem natural e a resposta dos dois agentes](docs/demo.png)

## Sobre o projeto

Construí este projeto pra estudar e demonstrar **IA aplicada (AI Engineering)** usando Java: agentes, function calling e integração de LLM com dados de negócio.

O domínio é um sistema de **chamados de suporte** (help desk). Em cima dele, dois agentes de IA trabalham juntos:

1. **Text-to-SQL Agent:** recebe a pergunta em português, gera uma consulta SQL e executa no banco através de uma *tool* (function calling).
2. **Narrative Analyst Agent:** pega os dados retornados e escreve uma resposta clara, com o número principal e um insight (comparação, tendência ou recomendação).

Um orquestrador encadeia os dois (a saída de um vira a entrada do outro), formando uma arquitetura **multi-agente**.

## Como funciona

```
Pergunta em linguagem natural (PT)
        ↓
AnalysisService  (orquestra os dois agentes)
        ↓
1. TextToSqlAgent  →  SqlQueryTool (executa, só SELECT)  →  PostgreSQL
        ↓  (dados)
2. NarrativeAnalystAgent  (transforma os dados em análise + insight)
        ↓
Resposta em português
```

O LLM (Claude, via AWS Bedrock) decide sozinho qual SQL gerar e quando chamar a ferramenta. O schema das tabelas vai no prompt do agente, funcionando como o "vocabulário" que ele usa pra montar as queries.

## Stack

* **Java 21** + **Spring Boot 3.5**
* **Spring AI** com **Amazon Bedrock** (modelo Claude Sonnet 4.6)
* **PostgreSQL 18** (via Docker) como banco da aplicação
* **H2** em memória para os testes
* Spring Web (MVC), Spring Data JPA, Lombok, Bean Validation
* **springdoc-openapi** (Swagger UI) para documentação interativa da API

## Funcionalidades

* **Perguntas em linguagem natural** sobre os chamados (`/api/ask`), respondidas pelos dois agentes.
* **API REST completa** (CRUD) para Categorias, Atendentes e Chamados, com arquitetura em camadas, DTOs, validação, status codes corretos e tratamento global de erros.

## Como rodar

A forma mais simples é via Docker, que sobe a aplicação e o banco juntos.

**Pré-requisitos:** Docker, e uma conta AWS com acesso ao Bedrock (Claude Sonnet 4.6 habilitado na sua região).

1. Crie o `.env` a partir do exemplo e preencha as três variáveis AWS:
   ```bash
   cp .env.example .env
   ```
   - `AWS_ACCESS_KEY_ID` e `AWS_SECRET_ACCESS_KEY`: suas credenciais AWS.
   - `AWS_REGION`: a região onde você tem acesso ao modelo no Bedrock (ex.: `us-east-1`, `sa-east-1`).
2. Suba tudo:
   ```bash
   docker compose up --build
   ```

A API fica em `http://localhost:8080` e o Swagger em `http://localhost:8080/swagger-ui.html`.

> As credenciais AWS ficam só no `.env` (que não vai pro git). Em produção, o ideal é uma IAM Role no lugar de chave estática.

### Rodar localmente (sem Docker)

Pra desenvolver fora do container: suba só o banco com `docker compose up -d postgres`, configure as credenciais com `aws configure` e rode `./mvnw spring-boot:run`.

## Endpoints

**Agentes (linguagem natural):**

| Método | Caminho | Descrição |
|--------|---------|-----------|
| POST | `/api/ask` | Pergunta em linguagem natural sobre os chamados (corpo JSON) |

Exemplo:
```
POST /api/ask
Content-Type: application/json

{ "question": "Qual o tempo médio de resolução por categoria?" }
```

**CRUD REST:**

| Recurso | Endpoints |
|---------|-----------|
| Categorias | `GET/POST /api/categorias`, `GET/PUT/DELETE /api/categorias/{id}` |
| Atendentes | `GET/POST /api/atendentes`, `GET/PUT/DELETE /api/atendentes/{id}` |
| Chamados | `GET/POST /api/chamados`, `GET/PUT/DELETE /api/chamados/{id}` |

## Documentação da API (Swagger)

Com a aplicação rodando, a documentação interativa fica disponível em:

* **Swagger UI:** `http://localhost:8080/swagger-ui.html`
* **OpenAPI (JSON):** `http://localhost:8080/v3/api-docs`

Todos os endpoints (agentes e CRUD) são documentados automaticamente, com os schemas de request e response e os campos obrigatórios (via Bean Validation). Dá pra testar as chamadas direto pela interface.

## Testes

Cobertura de **95%** (instruções) e **100%** (branches), com JUnit 5, Mockito e JaCoCo:

* **Services** e a **tool de SQL**: testes unitários com Mockito, cobrindo as regras de negócio, a validação de "não encontrado" (404) e o guard de segurança que só permite SELECT.
* **Controllers**: testes da camada web com `@WebMvcTest` e `MockMvc`, cobrindo os status codes (200, 201, 204, 400, 404) e o tratamento global de erros.

```bash
./mvnw test
# relatório de cobertura em target/site/jacoco/index.html
```

## Decisões de design

* **Segurança no Text-to-SQL:** a ferramenta que executa SQL aceita **somente SELECT**. INSERT, UPDATE, DELETE, DROP e afins são bloqueados antes de chegar no banco, então o agente nunca altera dados.
* **DTOs no lugar de entidades:** a API usa records próprios de request e response, sem expor as entidades JPA. No Chamado, o request recebe `categoriaId` e `atendenteId`, que o serviço resolve e valida (retorna 404 se não existirem).
* **Tratamento global de erros** com `@RestControllerAdvice`, devolvendo respostas padronizadas (404, 400 de validação, 409 de integridade, 500 genérico) sem vazar stack trace.
* **Transações por camada:** serviços com `@Transactional(readOnly = true)` por padrão e transação de escrita só nos métodos que alteram dados.

* **Por que AWS Bedrock (e não a API da Anthropic direto):** o Bedrock expõe vários modelos (Claude, Llama, Mistral, Titan, etc.) atrás de **uma única API**. Junto com o Spring AI, isso traz **portabilidade** (trocar de modelo ou de provider é mudar config, não código), **fallback e controle de custo** (se o modelo principal cair ou ficar caro, aponto pra outro sem reescrever a aplicação) e **integração AWS-nativa** (autenticação via IAM, billing unificado na conta e dados dentro do perímetro da AWS, o que importa pra governança e compliance de quem já roda na AWS).
* **Sem autenticação (decisão de escopo):** o foco deste projeto é a **arquitetura multi-agente, o function calling e o pipeline de dados**, então a API foi deixada aberta de propósito. Num cenário real entraria Spring Security (JWT/OAuth2), rate limiting e controle de acesso por perfil.

## Melhorias futuras

* Migrations com Flyway ou Liquibase no lugar do `ddl-auto`.
* Usuário de banco *read-only* para a ferramenta de SQL (defesa em profundidade).
* Observabilidade dos agentes (log dos prompts, do SQL gerado e do custo em tokens).

---

Projeto de estudo e portfólio, focado em AI Engineering com Java e Spring.
