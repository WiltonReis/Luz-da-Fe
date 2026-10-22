# Segurança e configuração

Regras para agentes: `.claude/rules/security.md`.

## Ambientes e perfis

| Ambiente | Perfil Spring | Banco | Segredos |
|---|---|---|---|
| local | `local` | PostgreSQL via `backend/compose.yaml` | `backend/.env` (não versionado), copiado de `.env.example` |
| test | `test` | Testcontainers | gerados no teste (chaves efêmeras) |
| production | `production` | provedor de D-008 | secrets do provedor/host, nunca arquivo no repositório |

Mobile: build types `debug` (aponta para backend local/staging) e `release` (produção). URLs base por build type, não literais no código.

## Variáveis de ambiente previstas (backend)

Lista inicial — a fonte da verdade será `backend/.env.example`, criado no bootstrap.

| Variável | Uso | Sensível |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | perfil | não |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | PostgreSQL | **sim** (senha) |
| `GOOGLE_WEB_CLIENT_ID` | `aud` esperado no ID token | não (mas por ambiente) |
| `JWT_SIGNING_KEY` (PEM) / `JWT_KEY_ID` | assinatura dos access tokens | **sim** |
| `NONCE_HMAC_SECRET` | nonce de login | **sim** |
| `GOOGLE_PLAY_PACKAGE_NAME` | verificação de compra | não |
| `GOOGLE_PLAY_SERVICE_ACCOUNT_JSON` (ou caminho de arquivo montado) | Play Developer API | **sim** |
| `PUBSUB_PUSH_AUDIENCE`, `PUBSUB_PUSH_SERVICE_ACCOUNT` | autenticação do webhook RTDN | não |
| `ADMIN_EMAILS` | D-019 | dado pessoal |

## Proteção da API

- Spring Security: **negar por padrão**; liberar explicitamente apenas endpoints públicos listados em `api.md`.
- Stateless (sem sessão HTTP, sem cookies) → CSRF desabilitado conscientemente apenas para a API com bearer token.
- CORS desligado (sem cliente web).
- Validação: Bean Validation em todo DTO de entrada; tamanho máximo de corpo de requisição.
- Rate limiting (D-014): proxy reverso por IP + limite mais estrito em `/api/v1/auth/**`.
- Admin: `/api/v1/admin/**` exige `ADMIN`; ações administrativas logadas com o UUID do admin.
- Webhook RTDN: validar token OIDC do Pub/Sub; rejeitar sem token.
- Actuator: expor só `health` (sem detalhes) publicamente; métricas em porta/rota protegida.
- Cabeçalhos de segurança padrão do Spring Security mantidos; TLS terminado no proxy.

## Logs

- Formato estruturado (JSON) com `requestId` (MDC) e `userId` (UUID) quando autenticado.
- Proibido logar: tokens (ID, access, refresh, purchase), cabeçalho `Authorization`, e-mail completo, corpos de `/auth/**`.
- Retenção de logs: proposta 30 dias (`privacy.md`).

## Mobile

- Nada secreto no APK. Web client ID, AdMob App ID e URL da API são públicos por natureza.
- `usesCleartextTraffic=false` em release; R8 habilitado.
- Tokens via `SecureTokenStorage` (Keystore). Sem tokens em logs (`Logcat`) — logging do Ktor desligado em release.
- Certificate pinning: **não** no MVP (risco de quebrar o app em rotação de certificado); reavaliar.
- Pós-MVP: Play Integrity API para endpoints sensíveis a abuso.

## Dependências e vulnerabilidades

- Dependabot (ou Renovate) no GitHub para backend e mobile (D-016).
- Vulnerabilidade conhecida não é ignorada para concluir tarefa; exceções documentadas com justificativa e prazo.

## Chaves de assinatura do app

- Play App Signing (Google guarda a chave de assinatura); nós guardamos só a **upload key**, fora do repositório, com backup seguro. Perder a upload key é recuperável via suporte da Play; vazá-la não.
