# ADR-006 — Assinatura verificada no backend e modelo de entitlements

- **Status:** Proposto
- **Data:** 2026-10-21
- **Relacionados:** `docs/monetization.md`, D-005, D-012, D-018

## Contexto

Modelo freemium: anúncios para gratuitos, Premium por assinatura (R$ 7,90/mês inicialmente) via Google Play Billing. Futuro: outros planos e App Store. O app cliente pode ser adulterado, então status Premium decidido só no cliente é inseguro. Regras de assinatura espalhadas (`if (isPremium)`) tornam novos planos caros. A Google Play exige acknowledge da compra em até 3 dias e notifica mudanças por RTDN (Pub/Sub); o estado autoritativo vem da Play Developer API (`purchases.subscriptionsv2`).

## Decisão

1. **Backend é a fonte da verdade** do estado de assinatura e dos direitos.
2. Dois conceitos separados:
   - `Subscription`: espelho normalizado do estado da loja (`PENDING, ACTIVE, CANCELED, IN_GRACE_PERIOD, ON_HOLD, PAUSED, EXPIRED, REVOKED`), com `Store` (`GOOGLE_PLAY`; `APP_STORE` futuro).
   - `Entitlements`: `plan` (`FREE`/`PREMIUM`), `features` (`AD_FREE`, …) e `validUntil`, **derivados** por função pura e testada.
3. Port `StoreSubscriptionVerifier` com adapter Google Play; App Store será outro adapter.
4. Compra: app envia `purchaseToken` → backend consulta Play, valida pacote/produto/conta (`obfuscatedExternalAccountId`), persiste idempotente, faz acknowledge, retorna entitlements.
5. Mudanças assíncronas: RTDN (Pub/Sub push autenticado) como gatilho + **reconciliação diária** como rede de segurança. Notificação nunca é confiada sozinha.
6. App consulta `Entitlements` (com cache local até `validUntil`) e decide UI por `features`, nunca por booleano espalhado.
7. Preço, moeda e ofertas vivem na Play Console; o app exibe o preço de `ProductDetails`.

## Alternativas consideradas

| Alternativa | Por que não |
|---|---|
| Validar só no cliente (Billing Library) | Fácil de burlar; sem visão de cancelamento/estorno no backend |
| Enum único `FREE/PREMIUM/EXPIRED` | Mistura estado da loja com direito de acesso; não expressa "cancelado mas válido até X" nem múltiplos planos |
| Serviço terceiro de assinaturas (RevenueCat etc.) | Reduz trabalho, mas adiciona custo percentual e mais um processador de dados pessoais; reavaliar ao entrar no iOS |
| Polling sem RTDN | Atraso na detecção de cancelamento/estorno; mais chamadas à API |

## Consequências

- Positivas: regras de assinatura em um único lugar; novos planos/lojas sem refatoração; segurança contra adulteração do app.
- Negativas: precisa de Google Cloud (Pub/Sub, service account) e endpoint de webhook; mais testes de estados.
- Mais difícil de mudar: formato de `Entitlements` exposto ao app (mudanças só aditivas).

## Gatilhos para revisitar

- Entrada no iOS: comparar custo de implementar App Store Server API × serviço terceiro.
- Volume de RTDN ou custo de Pub/Sub fora do esperado.
