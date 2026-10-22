# Regras de segurança e privacidade (todo o repositório)

Referências: `docs/security.md`, `docs/privacy.md`, `docs/authentication.md`.

## Segredos

- Nunca escreva secret, token, senha, chave privada, credencial de service account ou URL sensível em código, teste, doc ou commit. Use variável de ambiente / secret do ambiente; documente o **nome** da variável em `.env.example`.
- Se encontrar um segredo no repositório: pare, avise o usuário, não o reproduza na resposta.
- Não leia arquivos `.env`, keystores ou chaves (bloqueados em `.claude/settings.json`).

## Logs

- Nunca logar: ID token, access token, refresh token, purchase token, cabeçalho `Authorization`, e-mail completo, corpo de requisição de autenticação.
- Logue identificadores internos (UUID do usuário) e códigos de erro.

## Autenticação e autorização

- Nenhum endpoint fica público por omissão: a configuração do Spring Security nega por padrão e libera explicitamente.
- Identidade vem do token validado. Nunca confie em `userId`, `isPremium`, `email`, `productId` vindos do cliente sem verificar.
- Endpoints `/api/v1/admin/**` exigem papel `ADMIN`. Webhooks exigem autenticação própria (ex.: token OIDC do Pub/Sub).
- Implementar autenticação manual (hash de senha próprio, JWT "caseiro") é proibido — use Spring Security e bibliotecas consolidadas.

## Dados pessoais (LGPD)

- **Uso de app religioso pode revelar convicção religiosa — dado sensível (LGPD art. 5º, II).** Trate dados vinculados ao usuário (favoritos, histórico) com esse cuidado.
- Coleta mínima: antes de adicionar campo pessoal, justifique a finalidade e atualize o inventário em `docs/privacy.md`.
- Nenhum dado do usuário em query string/URL.
- Exclusão de conta deve remover/anonimizar todos os dados do usuário (ver `docs/privacy.md`).

## Mobile

- Tudo dentro do APK é público: nada de segredo no app.
- HTTPS obrigatório (sem cleartext em release).
- Tokens só em armazenamento protegido pelo Android Keystore.

## Dependências

- Não ignore vulnerabilidade conhecida (CVE) para concluir tarefa. Atualize ou registre a exceção com justificativa.
