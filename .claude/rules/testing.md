---
paths:
  - "backend/src/test/**"
  - "backend/src/integrationTest/**"
  - "mobile/**/src/*Test/**"
  - "mobile/**/src/androidHostTest/**"
  - "mobile/**/src/androidDeviceTest/**"
---

# Regras de testes

Estratégia completa: `docs/testing.md` e ADR-008.

## Quem escreve

Só o `qa-engineer` cria ou altera testes, fakes e fixtures. Alterar teste existente exige aprovação do humano.

## Ciclo obrigatório para regra de negócio

1. Escreva o teste que descreve o comportamento.
2. **Execute e confirme que falha pelo motivo certo** (RED). Não pule.
3. Implementação mínima (GREEN).
4. Refatore com os testes verdes. Execute de novo.

## O que testar

- Comportamento observável (entrada → saída/efeito), não detalhes internos. Não verifique ordem de chamadas privadas nem campos privados.
- Regras críticas exigem cobertura exaustiva de casos: derivação de entitlement a partir do estado da assinatura, validação de ID token, rotação de refresh token, exclusão de conta, cálculo da data da Palavra do Dia.

## Dublês

- Prefira **fakes** (implementação em memória do port) a mocks. Mock só em fronteira externa quando um fake for caro.
- Nunca mocke o que você não possui com comportamento inventado — use respostas reais documentadas (fixtures copiadas da doc oficial).
- Backend: banco real via **Testcontainers PostgreSQL** nos testes de integração. Nada de H2.
- Mobile: Ktor `MockEngine` para cliente HTTP; fakes das interfaces de plataforma.

## Proibido

- Apagar, `@Disabled`/`@Ignore`, ou afrouxar asserção para fazer build passar. Se um teste precisa ser desativado, registre o motivo no próprio código + issue/TODO com referência.
- `Thread.sleep`/`delay` real para sincronizar. Use `Clock` fixo, `runTest`, Awaitility (backend) quando inevitável.
- Testes dependentes de ordem ou de dados de outro teste.

## Convenções

- Nomes descrevem comportamento: `returnsPremiumWhileCanceledSubscriptionNotExpired()`; `@DisplayName` opcional.
- Estrutura Arrange / Act / Assert visível.
- Builders/fixtures de teste por módulo para evitar setup repetido.
