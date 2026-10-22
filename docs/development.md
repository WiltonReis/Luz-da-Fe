# Desenvolvimento

## Pré-requisitos

| Ferramenta | Situação na máquina (2026-10-21) | Ação |
|---|---|---|
| JDK 25 | sem JDK no PATH; o **JBR do Android Studio 2026.2 é JDK 25** e basta para o mobile | Para o backend, instalar OpenJDK 25 (ex.: `brew install --cask temurin@25`) ou apontar `JAVA_HOME` para o JBR |
| Android Studio | instalado | Atualizar para versão com suporte a AGP 9 |
| Docker Desktop | instalado | Necessário para PostgreSQL local e Testcontainers |
| IntelliJ IDEA | instalado | Opcional para o backend |
| Xcode | não instalado (só Command Line Tools) | Não é necessário para `compileKotlinIos*` (funcionou sem ele); só para o futuro app iOS |
| Gradle | não precisa instalar | Usar sempre o wrapper `./gradlew` |

## Atenção: Mac Intel e Kotlin/Native

A máquina atual é x86_64. O Kotlin 2.4 avisa que o host `macos_x64` está **depreciado** e deixará de receber o compilador Kotlin/Native em versão futura. Hoje `:shared:compileKotlinIosSimulatorArm64` funciona (verificado em 2026-10-21); testes no simulador iOS não rodam neste host (arquitetura). Quando o suporte acabar, a guarda multiplataforma deve rodar em um runner macOS ARM no CI (`docs/testing.md`) ou num Mac Apple Silicon.

## Comandos

Ver `CLAUDE.md` (fonte única dos comandos). Serão confirmados no bootstrap.

## Fluxo de trabalho

Padrão (tarefa pequena): entender → ler docs/ADRs → localizar código → propor → teste (RED) → implementar (GREEN) → refatorar → testes → lint/format → revisão de segurança e arquitetura → docs → commit.

Feature maior: **PLAN → TDD → IMPLEMENT → TEST → REVIEW → REFACTOR → DOCUMENT → COMMIT**. O plano é apresentado ao dono antes de codar quando altera arquitetura, contrato de API, schema ou dados pessoais.

## Git

- Trunk-based: `main` protegida e sempre verde; branches curtas.
- Nomes de branch: `feat/<escopo>-<resumo>`, `fix/...`, `docs/...`, `chore/...`, `refactor/...`, `test/...`.
- **Conventional Commits** (skill `conventional-commit`):
  - tipos: `feat`, `fix`, `docs`, `test`, `refactor`, `chore`, `build`, `ci`, `perf`
  - escopos: `backend`, `mobile`, `shared`, `android`, `docs`, `adr`, `infra`, `ci`
  - ex.: `feat(backend): verify Google ID token on sign-in`
  - Mensagem em inglês, imperativo, ≤ 72 caracteres no título.
- Um commit = uma mudança coerente, com testes passando.
- Pull request (mesmo trabalhando sozinho): permite CI e revisão pelo subagente `code-reviewer`.

## Formatação e lint

- Kotlin: ktlint ou Spotless+ktfmt — **decidir no bootstrap** (uma ferramenta só) + Android Lint.
- Java: Spotless com google-java-format ou palantir-java-format — decidir no bootstrap.
- `.editorconfig` na raiz já define indentação e fim de linha.

## Convenções de idioma

| Item | Idioma |
|---|---|
| Código, identificadores, endpoints, tabelas, logs, commits | inglês |
| Textos de UI, mensagens de erro ao usuário, notificações | pt-BR |
| Documentação do projeto (`docs/`, `CLAUDE.md`) | pt-BR |

## Bootstrap (próxima fase)

Pré-condição: D-001, D-013, D-016 decididos (ver `roadmap.md`).

1. `git init`, repositório remoto, proteção de `main`.
2. Backend: gerar com Spring Initializr (Java 25, Gradle Kotlin DSL, Spring Boot 4.1.x) com apenas: Web, Security, OAuth2 Resource Server, Validation, Data JPA, Flyway, PostgreSQL driver, Actuator, Lombok, Testcontainers, Docker Compose support. Criar `integrationTest` suite, `compose.yaml`, `.env.example`, health check e um teste de integração que sobe o contexto com Flyway.
3. Mobile: gerar com o KMP wizard (estrutura `shared` + `androidApp`), remover targets/código que não serão usados (web/desktop), manter iOS só como target de compilação.
4. CI mínimo (testes + lint).
5. Atualizar `CLAUDE.md` com comandos reais.
