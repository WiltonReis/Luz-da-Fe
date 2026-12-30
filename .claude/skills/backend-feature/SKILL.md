---
name: backend-feature
description: Roteiro TDD para implementar uma fatia de feature no backend Spring Boot (migration, domínio, aplicação, API, segurança) respeitando o monólito modular do ADR-009. Use ao criar ou alterar endpoint, regra de negócio ou tabela no backend.
paths:
  - "backend/**"
---

# Fatia de feature no backend

**Quem faz o quê:** os testes, fakes e fixtures descritos abaixo são escritos pelo `qa-engineer`, antes da implementação. O `backend-engineer` executa, vê falhar e implementa; não cria nem altera teste.

## 0. Enquadrar
- Qual módulo (`identity`, `bible`, `dailyword`, `prayer`, `favorite`, `subscription`)? Se nenhum serve, pergunte antes de criar módulo novo.
- O comportamento está definido? Liste critérios de aceite. Regra de negócio ausente/ambígua → pergunte; não invente.
- Há dado pessoal novo? Planeje atualizar `docs/privacy.md` e o fluxo de exclusão de conta.
- Integração externa? Leia a doc oficial atual primeiro.

## 1. Domínio (se houver regra)
1. Teste unitário em `src/test` descrevendo a regra (sem Spring). **Execute e veja falhar.**
2. Implemente em `<module>/domain` com Java puro: `record` para valores, `sealed` para estados fechados, invariantes no construtor.
3. Verde → refatore.

## 2. Aplicação
1. Teste do serviço com **fakes** dos ports (crie fake em memória em `src/test` se não existir).
2. Serviço concreto em `<module>/application`. Crie port (interface) **só** se for fronteira externa ou regra crítica que precisa de fake (ver tabela em `docs/architecture.md`).
3. `Clock` injetado para qualquer noção de tempo.

## 3. Persistência
1. Migration `src/main/resources/db/migration/V{AAAAMMDDHHmm}__{descricao}.sql` seguindo `docs/database.md` (FK indexada, `timestamptz`, `CHECK` para enums).
2. Teste de integração em `src/integrationTest` com Testcontainers cobrindo a consulta/gravação real. **Veja falhar**, depois implemente entity/repositório em `<module>/infrastructure`.
3. Entity JPA não sai de `infrastructure`.

## 4. API
1. Teste de integração do endpoint: status, corpo, `ProblemDetail` com `code` em erros, validação, **401/403** (sem token, token de outro usuário, papel errado).
2. Controller + DTOs `record` em `<module>/api`. Identidade via `@AuthenticationPrincipal`, nunca do corpo/path.
3. Liberar o endpoint explicitamente na configuração de segurança só se for público.
4. Paginação com `PageResponse<T>` quando listar.

## 5. Fechamento
- `./gradlew check` verde.
- Atualizar `docs/api.md` (contrato), `docs/database.md` (modelo), `.env.example` (variáveis), `docs/privacy.md` (dados pessoais).
- Pedir revisão ao subagente `code-reviewer`.
