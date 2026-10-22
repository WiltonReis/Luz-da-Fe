# ADR-005 — PostgreSQL + Flyway

- **Status:** Aceito
- **Data:** 2026-10-21
- **Relacionados:** `docs/database.md`, D-008

## Contexto

Dados relacionais simples (usuários, conteúdo, favoritos, assinaturas), volume baixo no MVP, necessidade de integridade referencial e custo baixo. Requisito: PostgreSQL e migrations versionadas.

## Decisão

1. **PostgreSQL** como único banco (alvo: versão 18, condicionado ao provedor de D-008). Testes de integração usam a mesma versão major via Testcontainers.
2. **Flyway** com migrations SQL puras, nome por timestamp (`V{AAAAMMDDHHmm}__…`), executadas na inicialização da aplicação.
3. `ddl-auto=validate`; nenhuma alteração manual de schema em produção.
4. Spring Data JPA para escrita/entidades; projeções `record`/`JdbcClient` para leituras específicas.
5. Sem segundo banco (Redis, NoSQL, busca) no MVP. Necessidades futuras (cache, busca textual) começam com recursos do próprio PostgreSQL (índices, `tsvector`).

## Alternativas consideradas

| Alternativa | Por que não |
|---|---|
| Liquibase | Equivalente funcional; Flyway é mais simples com SQL puro e tem integração nativa no Spring Boot |
| Numeração sequencial `V1, V2` | Colisões entre branches/agentes paralelos |
| H2 em testes | Diferenças de dialeto escondem bugs; Testcontainers usa o banco real |

## Consequências

- Positivas: um banco para operar e fazer backup; integridade forte; migrations revisáveis.
- Negativas: migrations na inicialização não escalam bem para várias instâncias (revisitar então).

## Gatilhos para revisitar

- Mais de uma instância do backend → migrations como etapa separada do deploy.
- Carga de leitura que o PostgreSQL com índices não atenda.
