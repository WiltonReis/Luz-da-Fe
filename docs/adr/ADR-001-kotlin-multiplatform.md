# ADR-001 — Kotlin Multiplatform, Android primeiro

- **Status:** Aceito
- **Data:** 2026-10-21
- **Decisores:** dono do produto
- **Relacionados:** ADR-002, D-013

## Contexto

O app será lançado em Android e futuramente em iOS, sem reescrever. A equipe é pequena e o MVP precisa ser barato. Desde o AGP 9, o ponto de entrada Android não pode ficar no mesmo módulo da biblioteca KMP; o padrão da JetBrains (2026) é um módulo `shared` + módulos de app por plataforma (kotlinlang.org, guia de migração AGP 9; blog JetBrains, maio/2026).

Risco central: com apenas o target Android, o código "comum" compila contra a JVM/Android e APIs Android-only vazam silenciosamente, criando a dívida que o KMP deveria evitar.

## Decisão

1. Build `mobile/` com módulo `shared` (plugin `com.android.kotlin.multiplatform.library`) e `androidApp` (`com.android.application`, apenas entrada e configuração).
2. O máximo de código (UI, estado, regras, rede, persistência) em `commonMain`.
3. `shared` declara **targets iOS (`iosArm64`, `iosSimulatorArm64`) apenas para compilação**: sem `iosApp`, sem Swift, sem Xcode project. Isso faz o compilador rejeitar APIs Android/JVM e dependências não multiplataforma em `commonMain`.
4. Recursos de plataforma via interfaces em `commonMain` + implementação em `androidMain` (lista em `architecture.md`). `expect/actual` só para primitivas triviais.
5. Um módulo `shared` com pacotes por feature; modularização Gradle adicional só quando justificada.
6. DI multiplataforma (Koin proposto, D-013). Hilt descartado por ser Android-only.

## Alternativas consideradas

| Alternativa | Por que não |
|---|---|
| Android nativo agora, KMP depois | Migração posterior custaria mais que o overhead atual do KMP |
| Flutter / React Native | Fora da stack desejada; menor acesso direto às APIs Android (Billing, Credential Manager) |
| KMP só com target Android | Sem garantia do compilador contra vazamento de APIs Android |
| Módulos `sharedLogic` + `sharedUI` | Útil só se alguma plataforma usar UI nativa; não é o plano (ADR-002) |

## Consequências

- Positivas: iOS futuro reaproveita quase tudo; fronteiras de plataforma explícitas e testáveis com fakes.
- Negativas: toda dependência de `commonMain` precisa suportar iOS; compilar o target iOS exige macOS (local ok; CI em runner macOS sob demanda).
- Mais difícil de mudar: escolha de bibliotecas multiplataforma (Ktor, Room KMP, Koin).

## Gatilhos para revisitar

- Biblioteca essencial sem suporte KMP e sem alternativa.
- Custo de build/CI do target iOS tornar-se proibitivo antes do iOS ser priorizado.
