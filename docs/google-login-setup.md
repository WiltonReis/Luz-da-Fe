# Configurar o login com Google

Passo a passo para o login funcionar no seu computador. O desenho do fluxo está em [authentication.md](authentication.md).
Regras do Google verificadas em 2026-12-29 (developer.android.com/identity/sign-in/credential-manager-siwg, support.google.com/cloud/answer/15549945).

## O que você precisa obter

| Item | Onde consegue | Onde coloca | Secreto? |
|---|---|---|---|
| Client ID **Web** | Google Cloud Console | `backend/.env` **e** `mobile/local.properties` | não |
| Client ID **Android** | Google Cloud Console | em lugar nenhum: basta existir no mesmo projeto | não |
| SHA-1 do certificado | comando abaixo | no client ID Android | não |
| Chave que assina os tokens | comando abaixo | `backend/secrets/` | **sim** |
| Senha do banco local | você inventa | `backend/.env` | **sim** |

O **client secret** que o Google mostra ao criar o client ID Web **não é usado**. Não copie para o projeto.

## 1. Google Cloud Console

1. Em <https://console.cloud.google.com>, crie um projeto (ex.: `luz-da-fe`).
2. Abra **Google Auth Platform** e configure:
   - **Branding:** nome `Luz da Fé` e e-mail de suporte.
   - **Audience:** `External`. Para só nome e e-mail não é preciso cadastrar usuários de teste.
   - **Data Access:** nada a adicionar.
3. Em **Clients › Create client**, tipo **Web application**. Não preencha origens nem redirects. Copie o **Client ID** (termina em `.apps.googleusercontent.com`).
4. Descubra o SHA-1 do certificado de debug (na pasta `mobile/`), procurando a variante `debug`:

   ```bash
   JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" ./gradlew :androidApp:signingReport
   ```

5. **Create client** de novo, tipo **Android**: pacote `br.com.fatcatstudio.luzdafe` e o SHA-1 acima.

Os dois client IDs precisam estar no **mesmo projeto**. Ao publicar, crie mais dois do tipo Android: um com o SHA-1 da *upload key* e outro com o da *app signing key* (Play Console › Integridade do app).

## 2. Backend

Na pasta `backend/`, com o Docker aberto. Crie a chave de assinatura:

```bash
mkdir -p secrets && openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:3072 -out secrets/jwt-signing-key.pem && chmod 600 secrets/jwt-signing-key.pem
```

Crie o `.env` e preencha `DB_PASSWORD` e `GOOGLE_WEB_CLIENT_ID`:

```bash
cp .env.example .env
```

Suba o banco e depois a aplicação:

```bash
docker compose up -d
```

```bash
JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" ./gradlew bootRun --args='--spring.profiles.active=local'
```

<http://localhost:8080/actuator/health> deve responder `UP`.

## 3. App

Em `mobile/local.properties` (não versionado), acrescente o client ID **Web**:

```properties
luzdafe.googleWebClientId=SEU_CLIENT_ID_WEB.apps.googleusercontent.com
```

Rode o `androidApp` num emulador **com Google Play** e uma conta Google adicionada, e toque em **Perfil › Entrar com Google**.

Em celular físico, acrescente também `luzdafe.debugApiBaseUrl=http://localhost:8080` e rode `adb reverse tcp:8080 tcp:8080`.

O release só compila com `luzdafe.googleWebClientId` e `luzdafe.apiBaseUrl=https://…` definidos.

## Se não funcionar

| Sintoma | Causa provável |
|---|---|
| "O login ainda não foi configurado" | falta `luzdafe.googleWebClientId`; compile de novo depois de preencher |
| "Não foi possível conectar" | backend desligado, ou celular físico sem o `adb reverse` |
| Falha logo após escolher a conta | SHA-1 ou pacote errado no client ID Android, ou projetos diferentes. Mudanças no Console podem levar alguns minutos |
| Backend responde `INVALID_GOOGLE_TOKEN` | `GOOGLE_WEB_CLIENT_ID` diferente do usado no app, ou relógio do computador errado |
| Backend não inicia citando `app.jwt` | chave ausente em `backend/secrets/` |
