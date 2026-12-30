# API

Contrato oficial: OpenAPI gerado pelo backend (springdoc-openapi — **confirmar compatibilidade com Spring Boot 4 no bootstrap**), exposto em `/v3/api-docs` apenas em `local`/`test`. Este documento registra convenções e o desenho planejado.

## Convenções

| Tema | Regra |
|---|---|
| Base | `/api/v1`. Recursos em inglês, kebab-case, plural |
| Formato | JSON, campos `camelCase`. Datas: `LocalDate` → `"2026-10-21"`; instantes → ISO 8601 UTC `"2026-10-21T13:00:00Z"` |
| IDs | UUID (string). Nunca IDs sequenciais expostos |
| Autenticação | `Authorization: Bearer <access token do backend>` |
| Erros | RFC 9457 `application/problem+json` (ver abaixo) |
| Paginação | `?page=0&size=20` (máx. 50). Resposta `{ "items": [], "page": 0, "size": 20, "totalItems": 123 }` |
| Filtros | Query params explícitos e documentados (`?category=...`). Sem linguagem de consulta genérica |
| Idempotência | `PUT`/`DELETE` idempotentes por natureza; `POST` de compra idempotente por `purchaseToken` |
| Versionamento | Apps antigos ficam instalados: em `/v1` só mudanças **aditivas** (campo novo opcional, endpoint novo). Quebra → `/v2` com período de convivência |
| Cabeçalho do cliente | `X-App-Version` enviado pelo app (permite futuramente exigir atualização mínima) |
| CORS | Desligado (cliente é app nativo). Liberar origem específica só se houver cliente web |

### Erros

```json
{
  "type": "https://<dominio>/problems/daily-word-not-found",
  "title": "Palavra do Dia não encontrada",
  "status": 404,
  "detail": "Não há Palavra do Dia publicada para 2026-10-21.",
  "instance": "/api/v1/daily-words/2026-10-21",
  "code": "DAILY_WORD_NOT_FOUND"
}
```

- `code`: estável, inglês, `UPPER_SNAKE_CASE`. O app mapeia `code` → mensagem pt-BR própria; `title`/`detail` em pt-BR servem de fallback.
- Erros de validação: `code = VALIDATION_FAILED` + `errors: [{ "field": "...", "code": "..." }]`.
- Nunca expor stack trace, SQL, nomes de classe ou mensagens de exceção de terceiros.

### Códigos de erro do login (implementados)

| Status | `code` | Quando |
|---|---|---|
| 400 | `VALIDATION_FAILED` / `REQUEST_REJECTED` | corpo ausente, inválido ou longo demais |
| 401 | `INVALID_GOOGLE_TOKEN` | ID token que não é autêntico ou não é para este app |
| 401 | `INVALID_NONCE` | nonce desconhecido, vencido ou já usado |
| 401 | `INVALID_REFRESH_TOKEN` | refresh token desconhecido, vencido, revogado ou reutilizado |
| 401 | `UNAUTHENTICATED` | access token ausente ou inválido, conta excluída ou bloqueada |
| 403 | `ACCOUNT_BLOCKED` / `ACCESS_DENIED` | conta bloqueada no login / papel insuficiente |
| 503 | `GOOGLE_UNAVAILABLE` | chaves públicas do Google fora do ar |

`type` só será preenchido quando houver domínio.

## Endpoints planejados (MVP)

**Implementados:** `/auth/*`, `GET` e `DELETE /users/me` e `/actuator/health`. Os demais são rascunho.

Rascunho para orientar o desenho; cada endpoint é especificado de fato ao ser implementado (TDD).

| Método e caminho | Auth | Descrição |
|---|---|---|
| `GET /api/v1/auth/nonce` | pública | Nonce para o login Google |
| `POST /api/v1/auth/google` | pública | Troca ID token Google por tokens do backend |
| `POST /api/v1/auth/refresh` | pública (refresh token no corpo) | Rotação de tokens |
| `POST /api/v1/auth/logout` | pública (refresh token no corpo) | Revoga sessão; sempre 204 |
| `GET /api/v1/users/me` | usuário | Perfil mínimo |
| `DELETE /api/v1/users/me` | usuário | Exclusão de conta (`privacy.md`) |
| `GET /api/v1/users/me/entitlements` | usuário | Plano, features, `validUntil` |
| `GET /api/v1/daily-words/{date}` | pública* | Palavra do Dia da data. Futuro → 404. Mais de 7 dias atrás sem `FULL_ARCHIVE` → 403 `DAILY_WORD_LOCKED`, exceto com liberação de uso único obtida por anúncio premiado (verificada via AdMob SSV) |
| `GET /api/v1/prayers` | pública* | Lista paginada, filtros `collection` (`everyday`/`traditional`) e `category` |
| `GET /api/v1/prayers/{id}` | pública* | Detalhe |
| `GET /api/v1/users/me/favorites` | usuário | Lista paginada |
| `PUT /api/v1/users/me/favorites/{contentType}/{contentId}` | usuário | Adiciona (idempotente) |
| `DELETE /api/v1/users/me/favorites/{contentType}/{contentId}` | usuário | Remove (idempotente) |
| `GET/POST /api/v1/users/me/playlists` | usuário | Listar / criar playlists |
| `PUT/DELETE /api/v1/users/me/playlists/{id}` | usuário | Renomear / excluir |
| `PUT/DELETE /api/v1/users/me/playlists/{id}/prayers/{prayerId}` | usuário | Adicionar / remover oração (idempotente) |
| `POST /api/v1/subscriptions/google-play/purchases` | usuário | Verifica e vincula compra (idempotente) |
| `POST /api/v1/webhooks/google-play/rtdn` | token OIDC do Pub/Sub | Notificações da Play |
| `GET /api/v1/webhooks/admob/rewarded` | assinatura do callback SSV do AdMob | Concede liberação de uso único de uma Palavra do Dia antiga (planejado) |
| `POST/PUT /api/v1/admin/daily-words`, `/admin/prayers`, `/admin/imports` | `ADMIN` | Publicação de conteúdo (D-006) |
| `GET /api/v1/app-config` | pública | Configuração remota do app (ex.: frequência de anúncios: `everyNthView`, `minIntervalSeconds`, `newUserGraceHours`) — planejado |
| `GET /actuator/health` | pública (sem detalhes) | Health check — fora de `/api` |

\* "pública" depende de D-003 (login opcional para conteúdo).

## Cliente mobile

DTOs `@Serializable` escritos à mão em `feature/*/data/remote`, espelhando o OpenAPI. Geração automática de cliente KMP a partir do OpenAPI: não adotada no MVP (pouca superfície; geradores KMP adicionam dependências). Reavaliar se a API crescer.

TODO: teste de contrato simples — backend publica o OpenAPI como artefato no CI; revisão manual de diffs de contrato no PR.
