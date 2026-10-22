---
paths:
  - "backend/**"
---

# Regras do backend (Java 25 + Spring Boot)

Referências: `docs/architecture.md` (seção Backend), ADR-003, ADR-005, ADR-009, `docs/api.md`, `docs/database.md`.

## Estrutura e dependências entre camadas

```
<basepackage>.<module>/
  domain/          Java puro: entidades de domínio, value objects, regras. SEM Spring, JPA, Jackson.
  application/     Serviços de aplicação (casos de uso) + ports (interfaces para infraestrutura).
  api/             Controllers REST, DTOs de request/response (records), mapeamento DTO <-> aplicação.
  infrastructure/  Adapters: JPA entities/repositories, clientes HTTP, Google APIs.
```

- Direção permitida: `api → application → domain`; `infrastructure → application, domain`. **Nunca** `domain → *` nem `application → infrastructure`.
- Entre módulos: use apenas classes públicas do `application` do outro módulo (ex.: `subscription` expõe consulta de entitlements). Nunca acesse `infrastructure` ou repositórios de outro módulo.
- `shared/` contém só o transversal: tratamento de erros, configuração de segurança, relógio, paginação. Não vire depósito de utilitários.
- Serviços de aplicação são **classes concretas** (sem interface). Divida em classes por caso de uso quando o serviço crescer ou tiver dependências muito distintas.
- Ports (interfaces) ficam em `application` e são implementados em `infrastructure`.

## Java 25

- Use: `record` (DTOs, value objects, eventos, projeções), `sealed` + `switch` com pattern matching (estados fechados, ex.: resultado de verificação de compra), text blocks (SQL/JSON em testes), `var` quando o tipo é óbvio, `Stream.toList()`, Sequenced Collections, `_` para variáveis não usadas.
- Virtual threads: habilitar via `spring.threads.virtual.enabled=true` (decisão no bootstrap; não criar threads manualmente).
- **Proibido:** `--enable-preview` e qualquer recurso em preview/incubator (ex.: structured concurrency em preview). Module import declarations: não usar.
- Simplicidade vence modernidade. Não use pattern matching onde um `if` simples é mais claro.

## Lombok (criterioso)

- Permitido: `@Getter`, `@RequiredArgsConstructor` (injeção por construtor), `@Slf4j`, `@Builder` em objetos com muitos campos opcionais, `@Setter` só em JPA entities quando necessário.
- **Prefira `record`** a Lombok para DTOs, value objects e qualquer estrutura imutável.
- Proibido em JPA entities: `@Data`, `@EqualsAndHashCode`, `@ToString` sem exclusões (lazy loading, ciclos, vazamento de dados em log).
- Proibido: `@SneakyThrows`, `@Value` (confunde com Spring e records cobrem o caso), `val`/`var` do Lombok.
- No `domain`: Lombok só `@Getter` / `@RequiredArgsConstructor` quando reduzir ruído real; invariantes sempre explícitas no construtor/factory.

## Persistência

- JPA entities vivem em `infrastructure` e **não** saem dela: nunca retorne entity em controller nem a use como DTO.
- Para módulos com regra de negócio (identity, subscription): domínio separado da entity + mapeamento explícito.
- Para conteúdo de leitura (bible, dailyword, prayer): pode consultar via projeção `record` direto do repositório, sem objeto de domínio intermediário, se não houver regra.
- Queries ficam nos repositórios/adapters, nunca espalhadas em serviços ou controllers.
- `spring.jpa.hibernate.ddl-auto=validate`. Schema só muda via Flyway (`docs/database.md`). Nunca edite migration já aplicada.
- `spring.jpa.open-in-view=false`.

## API

- Prefixo `/api/v1`, recursos em inglês kebab-case plural (`/daily-words`, `/prayers`, `/users/me`).
- Erros em **RFC 9457 Problem Details** (`ProblemDetail`) com campo `code` estável; tratamento centralizado em `@RestControllerAdvice`.
- Validação com Bean Validation nos DTOs de entrada + `@Valid`. Regras de negócio no domínio, não em anotações.
- Paginação com `PageResponse<T>` próprio (nunca serializar `Page`/`PageImpl` do Spring). `size` máximo 50.
- Autorização: identidade sempre do token (`@AuthenticationPrincipal`), nunca de `userId` enviado pelo cliente.
- Toda mudança de contrato: atualizar `docs/api.md` e garantir que o OpenAPI gerado reflita. Mudanças só aditivas em `/v1` (apps antigos continuam instalados).

## Configuração

- `application.yaml` + `application-{local,test,production}.yaml`. Valores sensíveis via variáveis de ambiente (`${GOOGLE_WEB_CLIENT_ID}`), sem default em produção.
- Use `@ConfigurationProperties` com `record` validado, não `@Value` espalhado.
- Mantenha `backend/.env.example` atualizado ao criar variável nova.
