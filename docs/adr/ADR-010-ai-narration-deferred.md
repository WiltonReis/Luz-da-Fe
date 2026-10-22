# ADR-010 — Narração por IA adiada, com pontos de extensão

- **Status:** Aceito
- **Data:** 2026-10-21
- **Relacionados:** ADR-006, ADR-009, `docs/roadmap.md`

## Contexto

Feature futura: "Palavra do Dia narrada por IA" para assinantes — geração de texto/áudio, armazenamento, processamento assíncrono, publicação, CDN, histórico, disponibilidade. Construí-la agora contraria o princípio "não construir hoje a complexidade de amanhã"; ignorá-la totalmente pode levar a decisões que a dificultem.

## Decisão

**Não implementar nada agora.** Garantir apenas que o MVP não feche portas:

| Ponto de extensão | Já garantido pelo MVP |
|---|---|
| Associação áudio ↔ Palavra do Dia | `daily_words.id` estável (UUID), publicação por data |
| Controle de acesso | `Feature.AUDIO_NARRATION` cabe no modelo de entitlements (ADR-006) |
| Licença do texto narrado | Tradução com licença que permite derivados (ADR-007) |
| Processamento assíncrono | Jobs `@Scheduled` já previstos; nenhuma infra de fila necessária |

Desenho previsto para quando a feature for priorizada (registrado, não implementado):

1. Novo módulo `narration` no monólito.
2. Tabela `daily_word_audio` (status `PENDING → GENERATING → READY → PUBLISHED | FAILED`, `storage_key`, voz, duração, tentativas, timestamps).
3. Ports `NarrationGenerator` (TTS/IA) e `AudioStorage` (object storage S3-compatível), com adapters substituíveis por fornecedor.
4. Processamento: job agendado gera áudio com antecedência (ex.: D-2), usando a tabela como fila (`SELECT … FOR UPDATE SKIP LOCKED`). Sem broker.
5. Entrega: URL assinada de curta duração via CDN, emitida só para quem tem `AUDIO_NARRATION`.
6. Revisão humana antes de publicar texto gerado por IA (precisão teológica).

## Alternativas consideradas

| Alternativa | Por que não |
|---|---|
| Criar tabelas/ports agora | Código morto e especulativo; fornecedor de TTS ainda indefinido |
| Fila distribuída/microserviço de mídia | Desproporcional ao volume (1 áudio/dia) |

## Consequências

- Positivas: zero custo agora; caminho claro depois.
- Negativas: escolha de fornecedor de TTS, custos e licenças de voz ficam para a fase 4.

## Gatilhos para revisitar

- Feature priorizada no roadmap.
