# ADR-008 — Estratégia de testes e TDD

- **Status:** Aceito
- **Data:** 2026-10-21
- **Relacionados:** `docs/testing.md`, `.claude/rules/testing.md`

## Contexto

Projeto desenvolvido em grande parte com agentes de IA. Sem testes como especificação executável, agentes "consertam" builds removendo verificações ou introduzem regressões silenciosas. Regras críticas (assinatura, autenticação, exclusão de dados) têm alto custo de erro.

## Decisão

1. **TDD (RED → GREEN → REFACTOR)** obrigatório para regras de negócio; o teste deve ser executado e visto falhando antes da implementação.
2. Pirâmide: muitos unitários, alguns de integração, poucos E2E.
3. Backend: JUnit Jupiter + AssertJ; integração com **PostgreSQL real via Testcontainers** em source set `integrationTest` separado; nada de H2.
4. Mobile: testes em `commonTest` (kotlin.test + coroutines-test), Ktor `MockEngine`, fakes das interfaces de plataforma; UI tests só onde há interação relevante.
5. **Fakes antes de mocks.** Mocks só em fronteiras externas sem fake viável.
6. Testar comportamento, não implementação interna.
7. Proibido apagar/desabilitar/afrouxar teste para passar build sem justificativa registrada.
8. Sem meta de cobertura percentual; lista explícita de casos críticos em `docs/testing.md`.

## Alternativas consideradas

| Alternativa | Por que não |
|---|---|
| Testes após implementação | Agentes tendem a escrever testes que confirmam o código existente, inclusive bugs |
| Meta de cobertura (ex.: 80%) como gate | Incentiva testes sem valor |
| Mocks por padrão (Mockito em tudo) | Testes acoplados à implementação; refatoração quebra testes corretos |

## Consequências

- Positivas: especificação executável; refatoração segura; agentes com critério objetivo de "pronto".
- Negativas: integração mais lenta (Docker); exige disciplina em features pequenas.

## Gatilhos para revisitar

- Suíte de integração passando de ~5 min no CI → paralelizar/otimizar.
