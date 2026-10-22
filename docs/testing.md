# Testes

Decisão no ADR-008. Regras operacionais em `.claude/rules/testing.md`.

## Pirâmide

| Nível | Quantidade | Backend | Mobile |
|---|---|---|---|
| Unitário | muitos | domínio, serviços de aplicação com fakes, mapeadores com lógica | ViewModels (estado), regras, repositórios com Ktor `MockEngine`, montagem do texto de compartilhamento |
| Integração | alguns | Spring + PostgreSQL real (Testcontainers): repositórios, migrations, controllers (MockMvc/RestTestClient), segurança | implementações Android de interfaces de plataforma quando viável; banco local |
| E2E | poucos | — | fluxos críticos no app real (login → Palavra do Dia; compra em ambiente de teste da Play) — ferramenta a definir pós-MVP |

## TDD

RED → GREEN → REFACTOR, com o teste executado e **visto falhando** antes da implementação. Para features maiores: PLAN → TDD → IMPLEMENT → TEST → REVIEW → REFACTOR → DOCUMENT → COMMIT.

TDD é obrigatório para regra de negócio. Para código de cola sem lógica (config Spring, wiring de DI, layout puro) o teste pode vir depois ou ser coberto por teste de integração.

## Backend

- JUnit Jupiter + AssertJ (versões gerenciadas pelo BOM do Spring Boot).
- Dois source sets: `src/test` (unitários, rápidos, sem Spring) e `src/integrationTest` (JVM Test Suite do Gradle; sobe contexto Spring + Testcontainers). `./gradlew check` roda ambos.
- Testcontainers PostgreSQL com `@ServiceConnection`, **mesma versão major** do PostgreSQL de produção. Container compartilhado entre classes para velocidade. Requer Docker rodando.
- Migrations Flyway rodam em todo teste de integração — o próprio teste valida que o schema sobe do zero.
- `Clock` fixo injetado; nunca `Instant.now()` direto em código de domínio/aplicação.
- Fakes em memória para ports (`InMemorySubscriptionRepository`), reutilizados entre testes.
- Mockito: só para fronteiras externas sem fake viável.
- Integrações Google (JWKS, Play Developer API): servidor HTTP stub em teste de integração com payloads copiados da doc oficial. Ferramenta (WireMock ou MockWebServer) decidida quando o primeiro adapter for escrito — dependência só de teste.
- Testes de arquitetura (opcional, proposto): ArchUnit para garantir `domain` sem Spring/JPA e direção das camadas (ADR-009). Dependência só de teste.

### Casos que precisam de testes exaustivos

- Derivação de `Entitlements` para cada estado de assinatura (tabela em `monetization.md`) incluindo bordas de `expiryTime`.
- Validação de ID token: assinatura inválida, `aud` errado, `iss` errado, expirado, nonce reutilizado, `email_verified=false`.
- Rotação/reuso de refresh token.
- Idempotência da verificação de compra e do processamento de RTDN.
- Exclusão de conta remove todos os dados do usuário.
- Janela de datas da Palavra do Dia.

## Mobile

- `kotlin.test` + `kotlinx-coroutines-test` em `commonTest` (rodam na JVM via target Android host test; nome exato da task confirmado no bootstrap).
- ViewModel: dado um fake de repositório, ação X → sequência de `UiState` esperada. Turbine é opcional (dependência só de teste) se a coleta de Flow ficar verbosa.
- Rede: Ktor `MockEngine` testando serialização e mapeamento de erros (`code` → mensagem).
- UI: testes de Compose (`runComposeUiTest`) apenas para telas com lógica de interação relevante (ex.: tela de Planos, fluxo de exclusão de conta). Não testar layout estático.
- Billing: testar a lógica em volta do Billing com fake de `BillingClientFacade`. Validação real com testadores de licença e trilha de teste interno da Play.

## CI (proposto, D-016)

- Backend: `./gradlew check` em todo PR (runner Linux com Docker).
- Mobile: testes do `shared` + `:androidApp:lint` + `assembleDebug` em todo PR; `:shared:compileKotlinIosSimulatorArm64` em runner macOS manual/semanal (custo maior de minutos).
- Build quebrado ou teste falhando bloqueia merge.

## Cobertura

Sem meta percentual global (incentiva teste inútil). Exigência qualitativa: os casos críticos acima cobertos. Kover/JaCoCo podem ser adicionados para visibilidade, não como gate.
