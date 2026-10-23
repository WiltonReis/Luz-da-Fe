# Monetização

Decisão registrada no ADR-006. Regras de implementação no mobile em `.claude/rules/mobile.md`.

## Modelo

Separar **o que a loja diz** (assinatura) de **o que o usuário pode fazer** (entitlements):

```
Store (GOOGLE_PLAY | APP_STORE futuro)
  └─ Subscription  ── estado da loja (espelho normalizado)
        │  derivação pura, testada exaustivamente
        ▼
  Entitlements { plan: FREE | PREMIUM, features: Set<Feature>, validUntil }
        ▲
  Feature: AD_FREE, FULL_ARCHIVE, (futuro) AUDIO_NARRATION, ...
```

Por que não um enum `FREE / PREMIUM / EXPIRED` único: ele mistura dois eixos. "Expirado" é estado da assinatura; o direito resultante é FREE. Um usuário com assinatura cancelada ainda é PREMIUM até o fim do período. Com o modelo acima, novos planos (anual, família) e novas features só alteram a tabela de derivação, sem `if (isPremium)` espalhado.

### Estados normalizados da assinatura

Espelham os estados do `purchases.subscriptionsv2` da Google Play Developer API (**confirmar nomes na doc oficial ao implementar**):

| Estado (nosso) | Estado Play (`SUBSCRIPTION_STATE_*`) | Entitlement resultante |
|---|---|---|
| `PENDING` | `PENDING` | FREE |
| `ACTIVE` | `ACTIVE` | PREMIUM até `expiryTime` |
| `CANCELED` | `CANCELED` (renovação desligada, período vigente) | PREMIUM até `expiryTime` |
| `IN_GRACE_PERIOD` | `IN_GRACE_PERIOD` | PREMIUM |
| `ON_HOLD` | `ON_HOLD` | FREE |
| `PAUSED` | `PAUSED` | FREE |
| `EXPIRED` | `EXPIRED` | FREE |
| `REVOKED` | revogação/reembolso (notificação) | FREE imediatamente |

No Java, os resultados de verificação de compra são bons candidatos a `sealed interface` + `record` + `switch` exaustivo — o compilador garante que todo estado foi tratado.

### Benefícios por plano (D-005, 2026-10-22)

| Feature | Gratuito | Premium |
|---|---|---|
| Palavra do Dia | hoje + 6 dias anteriores | todo o acervo (`FULL_ARCHIVE`) |
| Anúncios | banner + intersticial (D-012) | nenhum (`AD_FREE`) |
| Narração da Palavra do Dia (botão central) | bloqueada → Planos | `AUDIO_NARRATION` |
| Narração das orações | ouvir com anúncio premiado (vale enquanto estiver na oração) | `AUDIO_NARRATION`, sem anúncio |
| Playlists | criar e **ler em sequência** com banner a cada 2 orações | ler sem anúncio + **ouvir a playlist inteira narrada** (`AUDIO_NARRATION`) |

Regra de datas implementada em `DailyWordAccessPolicy` (app) e a implementar igual no backend.

## Fluxo de compra (Google Play)

```
App                                     Backend                          Google Play
 │ 1. queryProductDetails(premium)        │                                 │
 │ 2. exibe preço formatado pela loja     │                                 │
 │ 3. launchBillingFlow(obfuscatedAccountId = hash do userId)               │
 │──────────────────────────────────────────────────────────────────────── ▶│
 │◀──────────────────────── Purchase(purchaseToken) ────────────────────────│
 │ 4. POST /api/v1/subscriptions/google-play/purchases {productId, purchaseToken}
 │──────────────────────────────────────▶│ 5. subscriptionsv2.get(token) ──▶│
 │                                        │◀────────── estado oficial ───────│
 │                                        │ 6. valida: packageName, productId conhecido,
 │                                        │    obfuscatedExternalAccountId == usuário,
 │                                        │    linkedPurchaseToken (upgrade/re-assinatura)
 │                                        │ 7. persiste (idempotente por purchaseToken)
 │                                        │ 8. acknowledge (prazo: 3 dias, senão reembolso automático)
 │◀────────────── Entitlements ───────────│
```

- **Idempotência:** o mesmo `purchaseToken` pode ser enviado várias vezes (retry, reinstalação, `queryPurchases` na abertura do app). Resultado sempre o mesmo.
- **Restaurar compras:** na abertura do app, `queryPurchasesAsync` e reenvio dos tokens ativos ao backend.
- Compra feita com uma conta Google e app logado em outra conta: `obfuscatedExternalAccountId` divergente → recusar vinculação e informar o usuário.

## Mudanças de estado fora do app

- **Real-time developer notifications (RTDN)** via Google Cloud Pub/Sub, assinatura push para `POST /api/v1/webhooks/google-play/rtdn`.
  - Autenticar a requisição do Pub/Sub (token OIDC no header; validar `aud` e e-mail da service account).
  - A notificação é só um gatilho: o backend **sempre** consulta `subscriptionsv2.get` para obter o estado real.
  - Persistir o evento bruto (`subscription_events`) para auditoria e reprocessamento.
- **Reconciliação diária** (`@Scheduled`): reconsulta assinaturas com `expiryTime` próximo ou estados transitórios. Rede de segurança caso uma RTDN se perca.
- Custo: Pub/Sub tem cota gratuita mensal que comporta o volume do MVP (confirmar na página de preços).

## Configuração (nada hardcoded)

| Item | Onde |
|---|---|
| Preço (R$ 7,90/mês), moeda, impostos | Play Console (base plan). App lê de `ProductDetails` |
| `productId` e `basePlanId` | Configuração do backend (`subscription.google-play.products`) + constante no app gerada da mesma fonte. Proposta: produto `premium`, base plan `monthly` |
| Service account da Play Developer API | Secret do ambiente (JSON) — nunca no repositório |
| Package name | Configuração |

Novos planos (anual, trial) = novo base plan/offer na Play Console + linha na tabela de mapeamento produto→features. Sem mudança estrutural.

## Anúncios (AdMob)

- Apenas usuários sem `Feature.AD_FREE`. Se o entitlement ainda não é conhecido (primeira abertura offline), tratar como FREE.
- Consentimento via **UMP SDK** (Google User Messaging Platform) antes de requisitar anúncios. Para LGPD, ver `privacy.md` — o público de um app religioso exige cautela com anúncios personalizados.
- Bloquear categorias sensíveis na conta AdMob (jogos de azar, namoro, álcool etc.) — revisar lista ao configurar.
- Formatos e posições (D-012, decidido em 2026-10-22):
  | Formato | Onde | Regra |
  |---|---|---|
  | Banner | Home, entre a reflexão e a oração do dia; rodapé da tela da oração | sempre visível no plano gratuito |
  | Intersticial (vídeo ou imagem, tela cheia) | **ao sair** de uma oração, de volta à lista (Orações ou Favoritos) | a cada **5** orações lidas; mínimo **3 min** desde qualquer anúncio em tela cheia (intersticial ou premiado); **nenhum nas primeiras 24 h** após instalar; se não carregar, tenta na próxima |
  | Premiado (rewarded) | Palavra do Dia com mais de 7 dias (calendário ou setas); **ouvir a narração de uma oração** | só após o usuário aceitar no diálogo "Ver a Palavra deste dia?"; libera **aquele dia, uma visita**: trocar de dia ou sair da Home bloqueia de novo. Fechar antes do fim não libera e não penaliza |
- Regra implementada em `InterstitialAdPolicy` (testada) + `InterstitialAdCoordinator`; anúncios premiados passam por `PacedRewardedAds`, que os conta na frequência. Valores em `InterstitialAdConfig`. O SDK fica atrás da interface `InterstitialAds` (`androidMain` usará `InterstitialAd` do Google Mobile Ads).
- Por que ao sair e não ao abrir: não interromper quem vai rezar; a saída é um ponto natural de pausa (orientação AdMob) — decisão do dono em 2026-10-22, priorizando retenção.
- Orientação oficial do AdMob (verificada em 2026-10-22, support.google.com/admob/answer/6066980): intersticial só em ponto natural de transição; nunca na abertura do app, antes do conteúdo carregar ou após toda ação; vídeo pode exigir até 5 s (ou 12 s em alta interação) antes do "fechar".
- Política AdMob para premiados (verificada em 2026-10-22, support.google.com/admob/answer/7313578): opt-in explícito antes de cada anúncio, divulgação clara da recompensa, fechar sem penalidade, recompensa não monetária e usável só no app — atendidos pelo diálogo de oferta.
- **Verificação da recompensa no servidor (obrigatório no app real):** como o backend bloqueia dias antigos para quem não tem `FULL_ARCHIVE`, ele precisa saber que o anúncio foi assistido. Usar o **Server-Side Verification (SSV)** do AdMob: o Google chama um endpoint do backend ao conceder a recompensa; o backend valida a assinatura do callback e emite uma liberação de uso único para aquela data. Nunca confiar em "assisti" vindo do app. `custom_data` do SSV deve levar um identificador opaco (sem e-mail). Detalhes da API AdMob SSV: consultar a doc oficial ao implementar.
- TODO: `InterstitialAdConfig` deve vir do backend (`GET /api/v1/app-config`) para calibrar retenção × receita sem nova versão do app.
- `app-ads.txt` no domínio do desenvolvedor (D-001) para não perder receita.

## Futuro App Store

- `Store.APP_STORE`, novo adapter de `StoreSubscriptionVerifier` com App Store Server API + App Store Server Notifications V2.
- `BillingClientFacade` no iOS com StoreKit 2.
- Um usuário pode ter assinaturas em lojas diferentes: entitlement = união dos direitos ativos.

## Em aberto

- **DECISION NEEDED (D-005):** benefícios Premium.
- **DECISION NEEDED (D-018):** trial/preço introdutório.
- TODO: verificar na doc atual a versão mínima da Play Billing Library exigida pela Play na data do lançamento.
