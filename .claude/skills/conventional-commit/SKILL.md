---
name: conventional-commit
description: Checklist pré-commit e criação de commit no padrão Conventional Commits do projeto.
disable-model-invocation: true
allowed-tools: Bash(git status*) Bash(git diff*) Bash(git log*) Bash(git add *) Bash(git commit *)
---

# Commit

## 1. Verificar antes de commitar

- `git status` e `git diff --staged` (ou `git diff`): o conjunto de mudanças é **uma** mudança coerente? Se não, proponha dividir.
- Procure segredos no diff: chaves privadas, tokens, `password=`, JSON de service account, `.env`, keystores. Se encontrar, **pare** e avise.
- Testes da área afetada foram executados nesta sessão e passaram? Se não, rode-os ou informe o usuário.
- Docs atualizados conforme a tabela de `.claude/rules/documentation.md` (API, schema, privacidade, env vars, ADR)?
- Nenhum teste removido/desabilitado sem justificativa.

## 2. Mensagem

```
<tipo>(<escopo>): <resumo imperativo em inglês, ≤ 72 caracteres>

<corpo opcional: o porquê, não o como>

<rodapé opcional: BREAKING CHANGE: ..., Refs: D-xxx / ADR-xxx>
```

- Tipos: `feat`, `fix`, `docs`, `test`, `refactor`, `chore`, `build`, `ci`, `perf`
- Escopos: `backend`, `mobile`, `shared`, `android`, `docs`, `adr`, `infra`, `ci`
- Mudança não aditiva na API `/v1` → explique no corpo; provavelmente não deveria existir (ver `docs/api.md`).

## 3. Commitar

- `git add` apenas os arquivos da mudança (evite `git add -A` às cegas).
- Inclua as linhas de atribuição exigidas pelo ambiente, se houver.
- Não faça push sem pedido explícito.
