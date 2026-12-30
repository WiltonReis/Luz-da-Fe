# Privacidade e LGPD

> Este documento é técnico, não é parecer jurídico. **A política de privacidade e os termos de uso devem ser revisados por profissional de direito antes do lançamento.**

## Ponto de atenção principal

A LGPD classifica **convicção religiosa como dado pessoal sensível** (art. 5º, II). O simples vínculo "esta pessoa tem conta neste app cristão" e seus favoritos podem revelar convicção religiosa. Consequências práticas:

- Base legal para dados vinculados à conta: provavelmente **consentimento específico e destacado** (art. 11, I) — confirmar com jurídico.
- Não usar dados de uso do app (favoritos, conteúdos lidos) para perfilamento de anúncios. O AdMob não recebe esses dados.
- Minimização agressiva: guardar só o que uma funcionalidade usa hoje.
- Uso sem login (D-003) reduz o volume de dados pessoais tratados.

## Inventário de dados (atualizar a cada mudança)

| Dado | Onde | Finalidade | Base legal (proposta) | Retenção |
|---|---|---|---|---|
| Google `sub` (identificador) | `external_identities` | Identificar a conta | consentimento / execução de contrato | até exclusão da conta |
| E-mail | `external_identities` | Contato sobre a conta/assinatura; ADMIN | idem | até exclusão |
| Nome de exibição | `users` | Saudação no app | consentimento | até exclusão |
| Foto do perfil Google | **não armazenar** | — | — | — |
| Hash de refresh tokens | `refresh_tokens` | Sessão | execução de contrato | até expiração/revogação |
| Hash de nonce de login (não identifica a pessoa) | `login_nonces` | Impedir reuso de login capturado | legítimo interesse | 10 min (apagado de hora em hora) |
| Sessão (tokens e nome de exibição, cifrados) | dispositivo (`session.bin`, chave no Android Keystore) | Manter a pessoa conectada | execução de contrato | até sair, excluir a conta ou desinstalar |
| Favoritos | `favorites` | Sincronizar favoritos | **consentimento (dado potencialmente sensível)** | até exclusão |
| Playlists de orações (nome dado pelo usuário + orações) | `playlists`, `playlist_items` | Montar e sincronizar playlists | **consentimento (dado potencialmente sensível)**; o nome é texto livre e pode conter dado pessoal | até exclusão |
| Assinatura (produto, estado, purchase token) | `subscriptions`, `subscription_events` | Liberar Premium, auditoria | execução de contrato | até exclusão (+ prazo legal se exigido — verificar) |
| IP, user agent | logs do proxy/backend | Segurança, abuso | legítimo interesse | 30 dias (proposta) |
| Favoritos e playlists (cópia local) | dispositivo (Room, `luz_da_fe.db`) | Funcionar sem conta e offline | idem às linhas acima | até o usuário remover ou desinstalar |
| Preferências do aparelho (onboarding concluído, lembrete ligado e horário) | dispositivo (Room) | Lembrete diário local | — (não sai do aparelho) | local |
| ID de publicidade, dados de anúncios | SDK AdMob | Anúncios | consentimento via UMP | política do Google |
| Dados de crash/analytics | D-010 | Qualidade | a definir | a definir |

### Proteções no aparelho

- **Sem backup nem transferência entre aparelhos:** `allowBackup=false` + `dataExtractionRules`/`fullBackupContent` excluindo tudo (`androidApp/src/main/res/xml/`). Favoritos e playlists não vão para o backup do Google. Quando houver conta, a sincronização com o backend repõe os dados num aparelho novo.
- **Notificação do lembrete com texto genérico** ("Sua Palavra do Dia chegou"): nada do usuário aparece na tela bloqueada.
- **Imagem compartilhada** fica em `cache/shared_images/` (um arquivo, sobrescrito a cada vez) e só é exposta ao app escolhido no Sharesheet, via `FileProvider` com permissão temporária de leitura.
- Excluir a conta também apaga favoritos e playlists do aparelho. Sair **não** apaga: ainda não há sincronização, e apagar seria perdê-los. TODO: rever o sair quando a sincronização existir.

## Serviços de terceiros que recebem dados

| Serviço | Dados | Observação |
|---|---|---|
| Google Identity | login | controlador próprio |
| Google Play / Billing / Developer API | compra, purchase token | — |
| Google AdMob + UMP | ID de publicidade, IP, dados de dispositivo; no SSV de anúncio premiado, um identificador opaco nosso (nunca e-mail) | consentimento; declarar no Data Safety |
| Provedor de hospedagem (D-008) | tudo do backend | operador; contrato com cláusulas LGPD. Se fora do Brasil: transferência internacional (Resolução CD/ANPD nº 19/2024 — cláusulas-padrão) |

## Exclusão de conta (obrigatória pela Google Play)

- **No app** (Perfil → Excluir conta) e por **link web** público informado na Play Console (exigência da Play para apps com criação de conta). O link web exige o domínio de D-001 ou uma página hospedada.
- Fluxo: confirmação → aviso de que a assinatura da Play **não** é cancelada automaticamente (link para gerenciar assinatura) → `DELETE /api/v1/users/me` → revoga sessões → apaga `users`, identidades, favoritos, tokens; assinaturas apagadas ou anonimizadas (definir se há obrigação de guardar).
- Backups: dados excluídos saem dos backups pela rotação de retenção — documentar o prazo na política de privacidade.
- Teste automatizado garante que nenhuma tabela mantém dados do usuário após exclusão.

## Consentimento e transparência

- Tela de consentimento no primeiro login (dados sensíveis) com link para a política.
- UMP para anúncios antes da primeira requisição.
- Notificações: permissão `POST_NOTIFICATIONS` (Android 13+) solicitada em contexto, não na abertura do app.
- Play Console: formulário **Data Safety** preenchido a partir deste inventário.

## Direitos do titular (art. 18)

- Acesso/confirmação: `GET /api/v1/users/me` + exportação simples (TODO: definir formato).
- Correção: nome de exibição editável.
- Eliminação: fluxo acima.
- Canal de contato do controlador/encarregado: **DECISION NEEDED (D-017)** — depende de pessoa física/jurídica.

## Pendências

- **DECISION NEEDED (D-017):** identidade do controlador.
- **DECISION NEEDED (D-010):** analytics/crash.
- **DECISION NEEDED (D-011):** público-alvo (menores → regras adicionais).
- TODO: política de privacidade e termos de uso (pt-BR), hospedados em URL pública.
