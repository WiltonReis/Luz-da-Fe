# ADR-004 — Autenticação: Google ID token → sessão própria do backend

- **Status:** Aceito (2026-12-29)
- **Data:** 2026-10-21
- **Relacionados:** `docs/authentication.md`, D-003, D-004, D-019

## Contexto

Requisitos: login com Google, OAuth2/OIDC corretos, sem autenticação manual insegura, backend validando credenciais, iOS futuro. "OAuth2" sozinho não define autenticação: o que prova identidade é o **ID token OIDC**. No Android, o caminho atual recomendado pelo Google é **Credential Manager** com Sign in with Google (Smart Lock/One Tap legado estão depreciados — developer.android.com, verificado em 2026-10-21).

## Decisão

1. App obtém um **Google ID token** via Credential Manager, com `serverClientId` = Web client ID e `nonce` emitido pelo backend.
2. App envia o ID token **uma vez** para `POST /api/v1/auth/google`.
3. Backend valida assinatura (JWKS do Google), `iss`, `aud`, `exp`, `nonce` e `email_verified`, usando o decoder JWT do Spring Security (sem SDK adicional), atrás do port `ExternalIdentityVerifier`.
4. Usuário identificado por `(provider, sub)` — nunca por e-mail.
5. Backend emite **sessão própria**: access token JWT curto (~15 min, chave assimétrica, `kid`) + refresh token opaco (hash no banco, rotação, detecção de reuso, revogável).
6. API inteira valida apenas os JWTs do backend (Spring Security OAuth2 Resource Server).
7. MVP: **somente Google** (D-004, decidido em 2026-12-29). Sem senha local.

## Alternativas consideradas

| Alternativa | Por que não |
|---|---|
| Usar o Google ID token como bearer em toda chamada | Expira em ~1 h; acopla a API ao Google; inviabiliza revogação; complica Apple no iOS |
| Fluxo Authorization Code + PKCE com servidor de autorização próprio (Spring Authorization Server) | Mais componentes e telas; benefício só com múltiplos clientes/terceiros |
| IdP gerenciado (Firebase Auth, Auth0) ou Keycloak | Custo ou operação extra; mais um fornecedor com dados pessoais. Firebase Auth é a alternativa mais forte se a manutenção do fluxo próprio pesar |
| E-mail/senha no MVP | Exige hashing, verificação, recuperação, proteção contra brute force — custo e risco sem necessidade comprovada |

## Consequências

- Positivas: backend é a fonte da verdade de identidade; troca/adição de provedores (Apple) isolada num adapter; sessão revogável.
- Negativas: precisamos manter emissão/rotação de tokens e gestão de chaves (mitigado por usar Spring Security e testes exaustivos).
- iOS: App Store exige opção equivalente quando há login de terceiros → Sign in with Apple entrará com o iOS.

## Gatilhos para revisitar

- Necessidade de clientes de terceiros ou web com login → servidor de autorização completo.
- Custo de manutenção do fluxo próprio maior que o de um IdP gerenciado.
