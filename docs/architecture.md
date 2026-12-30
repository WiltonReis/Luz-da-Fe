# Arquitetura

> Princípio: começar simples sem criar dívida arquitetural desnecessária. Cada abstração abaixo existe por um motivo citado; se o motivo não se aplica, a abstração não existe.

## Visão de sistema

```
┌──────────────────────────┐        HTTPS/JSON         ┌───────────────────────────┐
│  App Android (KMP)        │ ───────────────────────▶ │  Backend Spring Boot       │
│  shared (commonMain) +    │   /api/v1, Bearer JWT     │  monólito modular          │
│  androidMain + androidApp │ ◀─────────────────────── │                            │
└────┬───────────┬─────────┘                           └────┬──────────┬───────────┘
     │           │                                          │          │
     │ Credential│ Play Billing / AdMob                     │ JDBC     │ HTTPS
     ▼ Manager   ▼                                          ▼          ▼
  Google Identity, Google Play, AdMob              PostgreSQL     Google (JWKS de ID token,
                                                                  Play Developer API, Pub/Sub RTDN)
```

Sem fila, sem cache distribuído, sem serviços separados. Um processo de backend + um PostgreSQL.

## Repositório (monorepo)

`<basepackage>` = `br.com.fatcatstudio.luzdafe` (D-001), no backend e no mobile.

```
/
├── CLAUDE.md                     # instruções globais para agentes
├── README.md
├── .claude/
│   ├── settings.json             # permissões do projeto (bloqueia leitura de segredos)
│   ├── rules/                    # regras por contexto (paths frontmatter)
│   ├── agents/                   # subagentes do projeto
│   └── skills/                   # procedimentos reutilizáveis
├── docs/                         # esta documentação + adr/
├── backend/                      # build Gradle independente (criado no bootstrap)
│   ├── build.gradle.kts
│   ├── settings.gradle.kts
│   ├── compose.yaml              # PostgreSQL local
│   ├── .env.example
│   └── src/
│       ├── main/java/<basepackage>/
│       │   ├── Application.java
│       │   ├── shared/           # erros (ProblemDetail), segurança, Clock, paginação
│       │   ├── identity/         # usuários, login Google, refresh tokens, exclusão de conta
│       │   ├── bible/            # traduções, livros, versículos (leitura)
│       │   ├── dailyword/        # Palavra do Dia
│       │   ├── prayer/           # orações
│       │   ├── favorite/         # favoritos
│       │   └── subscription/     # assinaturas, entitlements, Google Play, RTDN
│       ├── main/resources/
│       │   ├── application.yaml
│       │   ├── application-local.yaml
│       │   ├── application-production.yaml
│       │   └── db/migration/     # Flyway
│       ├── test/java/            # unitários
│       └── integrationTest/java/ # Testcontainers (JVM Test Suite)
└── mobile/                       # build Gradle independente (criado no bootstrap)
    ├── settings.gradle.kts
    ├── gradle/libs.versions.toml
    ├── shared/                   # biblioteca KMP (com.android.kotlin.multiplatform.library)
    │   └── src/
    │       ├── commonMain/kotlin/<basepackage>/
    │       │   ├── app/          # App(), navegação, grafo de DI
    │       │   ├── core/
    │       │   │   ├── network/      # HttpClient Ktor, auth, mapeamento de erros
    │       │   │   ├── storage/      # banco local, preferências
    │       │   │   ├── platform/     # INTERFACES de plataforma (ver tabela abaixo)
    │       │   │   ├── entitlement/  # Entitlements em cache
    │       │   │   └── designsystem/ # tema, componentes
    │       │   └── feature/
    │       │       ├── home/ dailyword/ prayer/ favorites/
    │       │       ├── auth/ premium/ settings/
    │       │       └── <feature>/{data, domain?, presentation}
    │       ├── commonMain/composeResources/  # strings pt-BR, imagens
    │       ├── commonTest/
    │       ├── androidMain/      # implementações Android das interfaces
    │       └── iosMain/          # vazio até iOS ser priorizado
    ├── androidApp/               # com.android.application: MainActivity, Manifest, release
    └── (futuro) iosApp/
```

Por que dois builds Gradle separados (e não um build único): backend e mobile têm ciclos, toolchains (JDK 25 × toolchain Android) e CI diferentes; acoplá-los não traz benefício. O contrato entre eles é o OpenAPI (`api.md`).

## Backend

Estilo: **monólito modular com ports & adapters seletivo** (ADR-009).

```
<module>/
  domain/          regras e modelos — Java puro
  application/     serviços (casos de uso) + ports (interfaces)
  api/             controllers + DTOs (records)
  infrastructure/  JPA, clientes HTTP, Google — implementa ports
```

Onde há port (interface) e por quê:

| Port | Módulo | Motivo |
|---|---|---|
| `ExternalIdentityVerifier` | identity | Integração externa (Google); futura Apple |
| `UserRepository`, `RefreshTokenRepository`, `LoginNonceRepository` | identity | Domínio com invariantes; teste com fake |
| `StoreSubscriptionVerifier` | subscription | Google Play hoje, App Store no futuro (ADR-006) |
| `SubscriptionRepository` | subscription | Regras críticas testadas com fake em memória |
| `NarrationGenerator`, `AudioStorage` | (futuro) narration | ADR-010 — **não criar agora** |

Conteúdo de leitura (bible, dailyword, prayer, favorite) usa repositório Spring Data diretamente no `application` via projeções `record` quando não há regra de domínio — sem port, sem entidade de domínio duplicada. Se surgir regra, extrai-se o domínio.

Comunicação entre módulos: chamada direta a classe pública de `application` do outro módulo (ex.: `favorite` consulta `prayer` para validar existência). Sem eventos assíncronos no MVP. Se o acoplamento crescer, avaliar Spring Modulith (não adotado agora).

Transversais em `shared/`: `GlobalExceptionHandler` (RFC 9457), `SecurityConfig`, `Clock` como bean (testes usam relógio fixo), `PageResponse<T>`.

Jobs: `@Scheduled` no próprio processo (ex.: reconciliação diária de assinaturas). Se houver mais de uma instância no futuro, usar lock no banco (ShedLock ou `SELECT … FOR UPDATE SKIP LOCKED`) — decisão adiada.

## Mobile

- Um módulo `shared` com pacotes por feature. Separar em módulos Gradle só quando tempo de build ou fronteiras justificarem.
- MVVM: `ViewModel` (androidx lifecycle multiplatform) expõe `StateFlow<UiState>`; telas stateless + composable de rota.
- Navegação: Navigation Compose multiplatform (JetBrains). Confirmar versão no bootstrap.
- Rede: Ktor Client + kotlinx.serialization; engine OkHttp no Android, Darwin no iOS.
- Dados locais (D-013): **Room 3** (`androidx.room3`, KMP, só KSP) com SQLite empacotado — favoritos, playlists e preferências do aparelho (onboarding, lembrete). Banco em `core/database/AppDatabase.kt`; entidades e DAOs no pacote `data/local` de cada feature; schema exportado em `mobile/shared/schemas/` (versionado: mudou entidade → nova versão + migração). Repositórios expõem `StateFlow` vindo do banco e gravam em fila (`SerialWriter`), para a UI chamar métodos síncronos sem perder a ordem das escritas. Testes no host usam DAOs falsos (o SQLite empacotado só roda no aparelho).
- DI: manual (`AppContainer`), sem biblioteca, enquanto o grafo couber numa classe (D-013).
- Lembrete diário (D-009): `UserPreferencesStore` agenda/cancela conforme a preferência gravada e reagenda a cada abertura; Android usa WorkManager (trabalho periódico de 24 h com atraso inicial até o horário escolhido) e mostra uma notificação de texto genérico.

### Interfaces de plataforma (`core/platform`)

| Interface (commonMain) | Android (androidMain) | iOS futuro | Motivo |
|---|---|---|---|
| `GoogleSignInClient` | Credential Manager + Sign in with Google | Google Sign-In iOS / Sign in with Apple | SDK nativo |
| `BillingClientFacade` | Play Billing Library | StoreKit 2 | Loja nativa |
| `AdsController` + slot composable | Google Mobile Ads (AdMob) + UMP | Google Mobile Ads iOS | SDK nativo |
| `ShareLauncher` | `Intent.ACTION_SEND` (Sharesheet); imagem via `FileProvider` | `UIActivityViewController` | API nativa |
| `DailyReminderScheduler` | WorkManager + notificação | `UNUserNotificationCenter` | API nativa |
| `NotificationPermission` | `POST_NOTIFICATIONS` (Android 13+) | `UNUserNotificationCenter.requestAuthorization` | Permissão nativa (pedido precisa da Activity) |
| `SecureTokenStorage` | arquivo AES-GCM com chave no Android Keystore | Keychain | Segurança |

Não há interface para HTTP, serialização, datas ou o Room: já são multiplataforma. (Os repositórios locais implementam as interfaces de repositório que já existiam; a versão em memória fica para testes.)

### Proteção contra vazamento de API Android

O `shared` declara targets `androidLibrary` + `iosArm64` + `iosSimulatorArm64`. Sem app iOS, sem Xcode project, sem Swift. Com targets não-JVM presentes, o compilador rejeita `android.*`/`java.*` em `commonMain`, e só dependências multiplataforma podem entrar em `commonMain`. Custo: compilar o target iOS requer macOS (já disponível localmente); no CI roda em runner macOS sob demanda (`deployment.md`).

## Stack e versões

Versões exatas são fixadas no bootstrap (catálogo/BOM). Referências verificadas em 2026-10-21:

| Item | Referência | Fonte |
|---|---|---|
| Java | 25 (LTS) | — |
| Spring Boot | linha 4.1.x (4.1.0 GA em 2026-06; suporte oficial a Java 25) | spring.io/blog |
| Gradle | 9.x (exigido por AGP 9 e toolchain Java 25) | kotlinlang.org (migração AGP 9) |
| Android Gradle Plugin | 9.x — exige app Android em módulo separado do KMP | kotlinlang.org |
| Estrutura KMP | `shared` + `androidApp` (padrão JetBrains 2026) | blog.jetbrains.com/kotlin 2026-05 |
| Google Play Billing Library | 9.x (9.1.0 em 2026-06) | developer.android.com |
| Sign in with Google | Credential Manager (`androidx.credentials`) | developer.android.com |
| Room (mobile) | 3.0.x (`androidx.room3`, KMP, KSP; 3.0.3 em 2026-10) + `sqlite-bundled` 2.7.x | developer.android.com/kotlin/multiplatform/room |
| WorkManager (mobile) | 2.12.x | Google Maven |
| PostgreSQL | 18 (tem `uuidv7()` nativo) | — confirmar suporte do provedor (D-008) |

## Extensibilidade planejada (sem implementar)

| Futuro | Ponto de extensão já previsto |
|---|---|
| iOS | Targets iOS no `shared`; interfaces de plataforma; `Store.APP_STORE`; Sign in with Apple |
| Narração por IA | ADR-010: `Feature.AUDIO_NARRATION`, tabela `daily_word_audio`, ports `NarrationGenerator`/`AudioStorage` |
| Novos planos | Entitlements derivados de produto/plano (ADR-006), não de booleano `isPremium` |
| Referral | Parâmetros de referrer nos links (`sharing.md`) |
| Observabilidade | Actuator + Micrometer já expõem métricas; Prometheus/Grafana/Loki plugam depois (`deployment.md`) |
