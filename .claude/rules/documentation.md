---
paths:
  - "docs/**"
  - "CLAUDE.md"
  - ".claude/**"
---

# Regras de documentação

- Docs em português do Brasil; nomes técnicos (classes, endpoints, tabelas) em inglês como no código.
- Registre **decisões reais e fatos do projeto**. Não escreva texto genérico de livro ("SOLID é importante…").
- Algo não decidido: marque `**DECISION NEEDED (D-xxx)**` e registre/atualize a linha correspondente em `docs/decisions.md`. Algo a fazer: `TODO:` com contexto.
- Afirmações sobre tecnologia externa (versões, limites, políticas da Play Store, licenças) devem ter fonte oficial e data de verificação (`verificado em AAAA-MM-DD`).

## Quando atualizar o quê

| Mudança | Atualizar |
|---|---|
| Decisão arquitetural relevante (stack, padrão, integração, trade-off difícil de reverter) | Novo ADR via skill `new-adr` + índice `docs/adr/README.md` |
| Contrato de API | `docs/api.md` |
| Tabela/coluna/migration | `docs/database.md` (modelo) |
| Dado pessoal novo ou serviço terceiro que recebe dados | `docs/privacy.md` (inventário) |
| Variável de ambiente nova | `.env.example` + `docs/deployment.md` |
| Comando de build/teste mudou | `CLAUDE.md` + `docs/development.md` |
| Decisão pendente resolvida | `docs/decisions.md` (mover para "Resolvidas" com link) |

## ADRs

- Não crie ADR para decisão trivial ou facilmente reversível (nome de variável, lib de teste auxiliar).
- ADR aceito é imutável: para mudar, crie um novo que o substitua (`Substituído por ADR-0xx`).

## CLAUDE.md e rules

- `CLAUDE.md` < 200 linhas: contexto global e ponteiros. Regras específicas ficam em `.claude/rules/`. Não duplique conteúdo entre eles.
