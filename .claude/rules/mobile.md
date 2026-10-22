---
paths:
  - "mobile/**"
---

# Regras do mobile (Kotlin Multiplatform + Compose Multiplatform)

Referências: ADR-001, ADR-002, `docs/architecture.md` (seção Mobile), skill `kmp-platform-capability`.

## Onde o código mora

| Local | Pode conter | Não pode conter |
|---|---|---|
| `shared/src/commonMain` | UI Compose, ViewModels, estado, regras, repositórios, cliente HTTP, **interfaces** de plataforma | `android.*`, `androidx.*` Android-only, `java.*`, `javax.*`, SDKs Google/AdMob/Billing |
| `shared/src/androidMain` | Implementações Android das interfaces (Billing, Credential Manager, Share, AdMob, notificações, armazenamento seguro) | Regra de negócio |
| `shared/src/iosMain` | Implementações iOS — **vazio/mínimo** até iOS ser priorizado | Código especulativo |
| `androidApp/` | `MainActivity`, `Application`, Manifest, App Links, inicialização de SDKs, configuração de release | Telas, lógica, ViewModels |

- Os targets iOS existem no `shared` para que o compilador **rejeite** APIs Android/JVM em `commonMain`. Não remova esses targets. Rode `:shared:compileKotlinIosSimulatorArm64` antes de concluir mudanças em `commonMain`.
- Não crie `iosApp/`, código Swift ou configuração Xcode até existir tarefa de iOS.

## Abstração de plataforma

- **Serviço com comportamento** (billing, login, share, notificações, ads, storage seguro): `interface` em `commonMain` + implementação em `androidMain`, injetada por DI. Testes usam fakes.
- **Primitiva trivial** (nome da plataforma, abrir URL, view nativa embutida em Compose): `expect`/`actual` é aceitável.
- Não crie interface para algo que já é multiplataforma (Ktor, kotlinx.*, Compose).

## Arquitetura de UI

- Pacote por feature: `feature/<nome>/{data, domain, presentation}`. `domain` só se houver regra real.
- MVVM unidirecional: `ViewModel` expõe `StateFlow<XUiState>`; eventos da UI entram como chamadas de função; efeitos únicos (navegação, snackbar) por canal explícito.
- Composables de tela recebem estado + callbacks (stateless), facilitando preview e teste. O composable "rota" conecta ao ViewModel.
- Strings de UI em `composeResources` (pt-BR). Nenhum texto literal em composable.

## Dados

- Backend é a fonte da verdade para identidade, favoritos sincronizados e **entitlements**. O app nunca concede Premium com base apenas no Billing local — sempre valida no backend (ADR-006).
- DTOs de rede (`@Serializable`) ficam em `data/remote` e não chegam à UI; mapeie para modelos da feature.
- Datas: `kotlinx-datetime`/`kotlin.time`. A data da Palavra do Dia é a data **local do dispositivo** (ver D-007).
- Tokens: somente via `SecureTokenStorage` (Keystore no Android). Nunca em logs, DataStore simples ou `SharedPreferences` em claro.

## Monetização no app

- Preço exibido vem de `ProductDetails` da Play Store, formatado pela loja. **Nunca** hardcode "R$ 7,90".
- Anúncios: só carregar após consentimento resolvido e entitlement conhecido; usuário com `AD_FREE` não inicializa requisições de anúncio.
- Nada de lógica "if premium" espalhada: consulte `Entitlements.has(Feature.X)`.

## Build

- Versões no `gradle/libs.versions.toml`. Nada de versão inline em `build.gradle.kts`.
- Nenhum segredo no APK/AAB (tudo no app é público). Web Client ID do Google e AdMob App ID não são segredos, mas vêm de configuração por build type, não de literais espalhados.
