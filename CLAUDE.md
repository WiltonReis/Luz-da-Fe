# CLAUDE.md — Luz da Fé

**Luz da Fé**: app cristão (Palavra do Dia, trechos bíblicos, orações, favoritos, compartilhamento) com plano gratuito com anúncios e Premium por assinatura. **Android primeiro, iOS depois**, sobre Kotlin Multiplatform. Backend Java 25 + Spring Boot.

Princípio: **"Não construir hoje a complexidade de amanhã — nem tomar hoje decisões que dificultem amanhã."**

## Estado atual

Fase 0 (fundação) + **protótipo visual do app em `mobile/`** (dados de exemplo; assinatura e anúncios simulados no pacote `prototype` — ver `mobile/README.md`) + **login com Google real** (`backend/` módulo `identity` e app; credenciais em `docs/google-login-setup.md`). Antes de criar qualquer coisa, verifique decisões pendentes em `docs/decisions.md` — algumas bloqueiam features (ex.: D-002 tradução bíblica). Pacote base: `br.com.fatcatstudio.luzdafe` (D-001; `applicationId` igual — imutável após publicar).

## Onde está cada coisa

| Caminho | Conteúdo |
|---|---|
| `backend/` | Spring Boot (Java 25, Gradle Kotlin DSL), monólito modular |
| `mobile/` | Build KMP: `shared/` (código comum + UI Compose MP), `androidApp/` (entrada Android) |
| `docs/` | Documentação viva. Índice: `docs/README.md` |
| `docs/adr/` | Architecture Decision Records — leia antes de mudar arquitetura |
| `docs/decisions.md` | Decisões pendentes (DECISION NEEDED) |
| `.claude/rules/` | Regras por contexto (backend, mobile, testes, segurança, docs) |
| `.claude/agents/` | Subagentes: backend-engineer, mobile-engineer, qa-engineer, code-reviewer, user-tester |
| `.claude/skills/` | Procedimentos: new-adr, conventional-commit, backend-feature, kmp-platform-capability |

## Stack (detalhes e versões em `docs/architecture.md`)

- **Mobile:** Kotlin, KMP, Compose Multiplatform, Ktor Client, kotlinx.serialization, coroutines/Flow. Android Studio.
- **Backend:** Java 25 (sem preview features), Spring Boot 4.x, Gradle Kotlin DSL, PostgreSQL, Flyway, Spring Data JPA, Spring Security (OAuth2 Resource Server), Lombok (criterioso).
- **Integrações:** Sign in with Google (Credential Manager), Google Play Billing + Google Play Developer API, AdMob.

## Arquitetura em uma tela

- Backend: **monólito modular**, pacote por feature (`identity`, `dailyword`, `bible`, `prayer`, `favorite`, `subscription`), cada um com `domain` → `application` → `api` / `infrastructure`. Domínio sem Spring/JPA. Ver ADR-009.
- Mobile: um módulo `shared` com pacotes por feature (`data` / `domain` quando há regra / `presentation`), MVVM com `StateFlow<UiState>`. Recursos de plataforma atrás de interfaces em `commonMain`, implementadas em `androidMain`. Targets iOS declarados **apenas para compilar** e impedir vazamento de APIs Android/JVM no código comum. Ver ADR-001/002.
- Backend é a **fonte da verdade** de identidade e assinatura. O app nunca decide sozinho se o usuário é Premium. Ver ADR-004/006.

## Regras globais (as específicas estão em `.claude/rules/`)

1. **Código, identificadores, endpoints, tabelas, commits: inglês. Texto ao usuário: português do Brasil.** Docs do projeto: português.
2. **Não implemente o que não foi pedido.** Nada de refatoração grande dentro de feature pequena.
3. **Abstraia onde existe razão arquitetural** (port, gateway, integração externa, plataforma, isolamento de teste). Nunca `XService` + `XServiceImpl` sem segunda implementação real.
4. **TDD**: RED → GREEN → REFACTOR para toda regra de negócio. Nunca apague, desabilite ou enfraqueça teste para passar build.
5. **Nada hardcoded** de secrets, tokens, chaves, URLs sensíveis ou preço (o preço vem da Play Store).
6. **API externa:** consulte a documentação oficial atual antes de implementar. Não invente APIs, versões ou regras de negócio.
7. **Pergunte** quando uma ambiguidade mudar arquitetura, custo, privacidade ou modelo de negócio. Decisões pequenas: siga o padrão existente.
8. **Dependência nova** só após o checklist de `.claude/rules/general.md`.
9. Mudou arquitetura → ADR. Mudou dado pessoal armazenado → `docs/privacy.md`. Mudou contrato de API → `docs/api.md` + OpenAPI.
10. **A sessão principal delega; quem já é subagente executa o próprio papel.** Ordem para mudança de comportamento: `qa-engineer` (teste falhando) → `backend-engineer` ou `mobile-engineer` (implementação) → `code-reviewer` → `user-tester` (uso real; informe a ele os endpoints e telas que mudaram). Correção de código volta para `backend-engineer`/`mobile-engineer`; mudança de teste volta para o `qa-engineer`; bug achado pelo `user-tester` começa pelo `qa-engineer`, com um teste que o reproduz. Depois de qualquer correção, passe de novo por `code-reviewer` e `user-tester`: **a tarefa só termina com o `user-tester` aprovando**. Toda alteração em `backend/**` passa pelo `backend-engineer`.
11. **Só o `qa-engineer` cria ou altera testes, fakes e fixtures.** Se ele pedir permissão para alterar um teste existente, repasse o pedido completo ao humano, espere a resposta e chame-o de novo dizendo o que foi aprovado.

## Fluxo padrão de tarefa

1. Entender a tarefa → 2. ler docs/ADRs relevantes → 3. localizar código relacionado → 4. propor abordagem (features maiores: plano antes de codar) → 5. teste falhando (`qa-engineer`) → 6. implementação mínima → 7. testes verdes → 8. refatorar → 9. lint/format → 10. revisar segurança e arquitetura (subagente `code-reviewer`) → 11. atualizar docs → 12. preparar commit (skill `conventional-commit`, só quando o usuário pedir).

## Comandos

```bash
# Backend (em backend/) — confirmados em 2026-12-29. Mesmo JAVA_HOME do mobile
./gradlew test                 # unitários
./gradlew integrationTest      # Testcontainers (requer Docker rodando)
./gradlew check                # tudo + verificações
./gradlew bootRun --args='--spring.profiles.active=local'
docker compose up -d           # PostgreSQL local

# Mobile (em mobile/) — confirmados em 2026-10-21. Fora do Android Studio: JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
./gradlew :shared:testAndroidHostTest           # testes do código comum na JVM
./gradlew :shared:compileKotlinIosSimulatorArm64 # guarda de multiplataforma (macOS)
./gradlew :shared:connectedAndroidDeviceTest    # Android Keystore (requer emulador)
./gradlew :androidApp:assembleDebug
./gradlew :androidApp:lint
```

Se um comando aqui divergir do build real, **corrija este arquivo** no mesmo commit.

## Git

- Trunk-based: `main` sempre verde; branches curtas `feat/…`, `fix/…`, `docs/…`, `chore/…`.
- Conventional Commits com escopo: `feat(backend): …`, `fix(mobile): …`, `docs(adr): …`.
- Nunca commitar `.env`, keystores, `google-services.json` de produção, chaves de service account.
- Commit/push só quando o usuário pedir.

## Ambiente local conhecido (2026-10-21)

macOS 15 em **Mac Intel (x86_64)**, Android Studio 2026.2 (JBR = JDK 25), Android SDK 37, emulador `Medium_Phone_API_37.0`, Docker Desktop. Sem JDK no PATH e sem Xcode. O Kotlin/Native marcou o host macOS x64 como depreciado — ver `docs/development.md`.
