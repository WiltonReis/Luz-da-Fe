# Autenticação e autorização

Decisão registrada no ADR-004. **Implementado em 2026-12-29** (`backend/…/identity`, `mobile/shared/…/core/session`), só com Google (D-004). Credenciais e configuração: [google-login-setup.md](google-login-setup.md).

## Conceitos (para não confundir)

| Termo | O que é aqui |
|---|---|
| OAuth 2.0 | Protocolo de **autorização** (delegar acesso a APIs). Sozinho não diz quem é o usuário |
| OpenID Connect (OIDC) | Camada de **identidade** sobre OAuth 2.0. Produz o **ID token** |
| Google ID token | JWT assinado pelo Google afirmando a identidade (`sub`, `email`, `email_verified`, `aud`, `iss`, `exp`, `nonce`). Usado **uma vez** para provar identidade ao backend |
| Google access token | Permite chamar APIs do Google em nome do usuário. **Não usamos** — não precisamos de dados do Google além da identidade |
| Access token do backend | JWT curto emitido **pelo nosso backend**; enviado em `Authorization: Bearer` nas chamadas à API |
| Refresh token do backend | Valor opaco, longo, aleatório, emitido pelo backend; troca por novo access token. Armazenado **com hash** no banco; rotacionado a cada uso |

## Fluxo escolhido

```
App (Android)                         Backend                                  Google
     │ 1. GET /api/v1/auth/nonce  ──────▶│ gera nonce aleatório (10 min, uso único) e grava só o hash
     │◀──────────────── nonce ───────────│
     │ 2. Credential Manager: GetGoogleIdOption(serverClientId = WEB client ID, nonce)
     │──────────────────────────────────────────────────────────────────────▶ │
     │◀─────────────────────────── Google ID token ──────────────────────────│
     │ 3. POST /api/v1/auth/google {idToken}
     │──────────────────────────────────▶│ 4. valida ID token:
     │                                   │    - assinatura via JWKS do Google (cache das chaves)
     │                                   │    - iss ∈ {accounts.google.com, https://accounts.google.com}
     │                                   │    - aud == WEB client ID (configuração)
     │                                   │    - exp/iat com tolerância de relógio pequena
     │                                   │    - nonce válido, não expirado, não reutilizado (por último: só token autêntico o consome)
     │                                   │    - email_verified == true
     │                                   │ 5. encontra/cria User por (provider=GOOGLE, sub)
     │                                   │    — NUNCA por e-mail (e-mail pode mudar)
     │                                   │ 6. emite access token (JWT, ~15 min) + refresh token (opaco)
     │◀──── {accessToken, refreshToken, expiresIn, user} ──│
     │ 7. guarda tokens em SecureTokenStorage (Keystore)
     │ 8. chamadas: Authorization: Bearer <accessToken>
     │ 9. 401 → POST /api/v1/auth/refresh {refreshToken} → novo par (rotação)
```

### Por que não usar o ID token do Google diretamente como bearer

- Expira em ~1 h e renová-lo exige nova interação com Credential Manager.
- Acoplaria toda a API ao Google; Sign in with Apple (iOS) exigiria aceitar dois emissores em todo endpoint.
- Não permite revogação nem sessão controlada pelo backend.

### Por que não um IdP externo (Keycloak, Auth0, Firebase Auth) no MVP

- Keycloak: mais um serviço para operar e pagar. Auth0: custo por usuário ativo.
- Firebase Auth é alternativa viável e barata; foi preterida para não acoplar identidade a mais um SDK/serviço e manter o backend como única fonte da verdade. Reavaliar se o custo de manter o fluxo próprio crescer.

## Detalhes do backend

- Spring Security, `oauth2-resource-server` para validar **nossos** JWTs.
- Validação do ID token do Google com o `NimbusJwtDecoder` do próprio Spring Security (JWKS `https://www.googleapis.com/oauth2/v3/certs`) + validadores de `iss`/`aud`/`exp`. Evita dependência extra do Google API Client. Implementado como adapter de `ExternalIdentityVerifier`.
- Assinatura dos nossos JWTs: RS256, chave privada RSA (≥ 2048 bits) vinda de secret do ambiente (`JWT_SIGNING_KEY`); `kid` = impressão digital da chave. Trocar a chave invalida os access tokens em circulação, e o app renova sozinho com o refresh token.
- Claims do access token: `iss`, `aud`, `sub` (UUID interno), `iat`, `exp`, `roles`. **Sem** e-mail, sem status Premium (entitlement é consultado, não embutido — muda a qualquer momento).
- Refresh token: 256 bits aleatórios, armazenado como SHA-256, validade de 60 dias, rotação a cada uso. **Detecção de reuso**: se um refresh token já rotacionado for apresentado, revogar toda a família (sessão) daquele login; outros aparelhos continuam. As operações de sessão de um usuário são serializadas por lock na linha de `users`, para um roubo detectado durante uma renovação também matar o token recém-criado.
- Logout: revoga a família do refresh token enviado no corpo; não exige access token válido. **O access token já emitido vale até expirar (≤ 15 min)**: é o custo de não consultar o banco em toda chamada. `GET /users/me` consulta e recusa conta excluída ou bloqueada na hora.
- Exclusão de conta: revoga tudo e apaga dados (`privacy.md`).
- Rate limiting específico em `/auth/**` (D-014): **ainda não existe; obrigatório antes de expor o backend na internet** (cada nonce grava uma linha; as vencidas são apagadas de hora em hora).
- Papéis: `USER` padrão; `ADMIN` conforme D-019.

## Detalhes do mobile

- `GoogleSignInClient` (interface em `commonMain`) → implementação Android com Credential Manager (`GetSignInWithGoogleOption`, o fluxo de botão).
- `serverClientId` = **Web client ID** (não o Android client ID). Ambos os client IDs são criados no Google Cloud Console; o Android client ID é vinculado ao SHA-1 do certificado de assinatura (debug, upload e **app signing da Play**).
- `SessionManager` faz o refresh quando o access token vence e serializa as mudanças de sessão com um mutex.
- `SecureTokenStorage`: `KeystoreTokenStorage`, arquivo AES-256-GCM em `noBackupFilesDir` com chave no Android Keystore (Jetpack Security Crypto está depreciado).
- Logout local limpa tokens (mesmo offline) e chama `/auth/logout`; também `CredentialManager.clearCredentialState`.

## Futuro iOS

- App Store Review Guidelines exigem oferecer opção de login equivalente (ex.: **Sign in with Apple**) quando há login de terceiros. Novo `ExternalIdentityVerifier` para Apple; `ExternalIdentity` já suporta vários providers por usuário.

## Em aberto

- TODO: tela de consentimento no primeiro login (`privacy.md`), quando houver política de privacidade.
- TODO: definir validade final de access/refresh token após medir uso.
- TODO: avaliar Play Integrity API contra abuso (pós-MVP).
