# ADR-002 — Compose Multiplatform para UI compartilhada

- **Status:** Aceito
- **Data:** 2026-10-21
- **Relacionados:** ADR-001

## Contexto

O app é majoritariamente leitura de conteúdo, listas, uma paywall e configurações — UI sem necessidades nativas profundas. Compose Multiplatform permite escrever a UI uma vez e reutilizá-la no iOS.

## Decisão

1. Toda a UI em Compose Multiplatform em `shared/commonMain`.
2. Strings e recursos via Compose Multiplatform Resources (`composeResources`), pt-BR como idioma padrão.
3. Componentes nativos que não têm equivalente Compose (ex.: banner do AdMob) entram como view nativa embutida, isolada em `androidMain` atrás de um slot/composable de plataforma.
4. ViewModel e navegação com as bibliotecas multiplataforma do ecossistema AndroidX/JetBrains (versões confirmadas no bootstrap).

## Alternativas consideradas

| Alternativa | Por que não |
|---|---|
| Jetpack Compose só Android + SwiftUI no iOS | Duplicaria a UI inteira quando o iOS chegar |
| Lógica compartilhada + UI nativa por plataforma | Mais custo de equipe; sem necessidade visual que justifique |

## Consequências

- Positivas: UI única; previews e testes de UI em código comum.
- Negativas: aparência no iOS pode precisar de ajustes de convenção da plataforma; algumas APIs Compose chegam ao multiplataforma depois do Jetpack Compose Android.
- Mais difícil de mudar: trocar para UI nativa no iOS exigiria separar `sharedUI`/`sharedLogic` (caminho conhecido e documentado pela JetBrains).

## Gatilhos para revisitar

- Requisito de UX iOS que Compose Multiplatform não atenda de forma aceitável.
