---
name: new-adr
description: Cria um novo Architecture Decision Record em docs/adr a partir do template e atualiza os índices. Use quando uma decisão arquitetural relevante (stack, padrão, integração, trade-off difícil de reverter) for tomada ou proposta, ou para substituir um ADR existente.
argument-hint: "[título da decisão]"
---

# Criar ADR

Título sugerido: $ARGUMENTS

1. Confirme que a decisão merece ADR: é difícil de reverter, tem trade-off real ou orienta muitas outras decisões? Se for trivial, **não crie** — registre em comentário/doc e explique ao usuário.
2. Descubra o próximo número: liste `docs/adr/ADR-*.md` e use o maior + 1, com 3 dígitos.
3. Crie `docs/adr/ADR-NNN-<slug-em-ingles-kebab-case>.md` copiando `docs/adr/0000-template.md`.
4. Preencha com fatos do projeto (sem texto genérico):
   - Contexto com restrições reais; fatos externos com fonte e data de verificação.
   - Decisão em frases verificáveis.
   - Alternativas com o motivo real da rejeição.
   - Consequências, incluindo custos aceitos.
   - Gatilhos objetivos para revisitar.
5. Status inicial: `Proposto`, a menos que o usuário tenha aprovado explicitamente (`Aceito`).
6. Se substitui outro ADR: no antigo, altere **apenas** o status para `Substituído por ADR-NNN`.
7. Atualize os índices: `docs/adr/README.md` e a tabela "ADRs" em `docs/decisions.md`. Se resolve uma pendência D-xxx, mova-a para "Resolvidas" com data e link.
8. Se a decisão muda regras operacionais, atualize `CLAUDE.md` ou o arquivo de `.claude/rules/` correspondente.
