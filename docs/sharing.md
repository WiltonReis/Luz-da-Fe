# Compartilhamento e crescimento orgânico

Compartilhar orações é também o principal canal de aquisição gratuita.

## MVP

- Share sheet nativo via `ShareLauncher` (Android: `Intent.ACTION_SEND` + `Intent.createChooser`).
- Texto montado em `commonMain` a partir de template em `composeResources` (pt-BR), testável em teste unitário:

```
{texto da oração}

{referência bíblica} ({sigla da tradução})   ← obrigatório quando houver trecho bíblico (atribuição)

🙏 Compartilhe esta oração com alguém.

Baixe o aplicativo:
{link}
```

- Limite de tamanho: WhatsApp aceita textos longos, mas orações muito extensas devem ser truncadas com "…" + link (regra a validar com testes).
- Link no MVP (D-015): URL da Play Store com parâmetro `referrer` contendo UTM, ex.: `https://play.google.com/store/apps/details?id=<applicationId>&referrer=utm_source%3Dshare%26utm_medium%3Dapp%26utm_campaign%3Dprayer`. A Play Console mostra aquisição por campanha UTM sem SDK de analytics. **Confirmar o formato na doc atual da Play Console.**
- Nenhum identificador do usuário no link (privacidade).

### Palavra do Dia como imagem (feito em 2026-10-22)

- O botão de compartilhar da Palavra do Dia abre uma prévia com **"Compartilhar imagem"** e **"Enviar só o texto"**.
- Card fixo de **1080 × 1350 px** (4:5 — WhatsApp, Status, Instagram, e serve de material para TikTok), desenhado em Compose num espaço de 360 × 450 dp com densidade própria: sai igual em qualquer celular e tema. Contém versículo, **referência + sigla da tradução** (atribuição), data, nome do app e "Grátis na Play Store".
- Legenda que acompanha a imagem (`ShareTextBuilder.forDailyWordImage`): referência, convite e link da Play com `utm_campaign=daily_word_image` — permite comparar imagem × texto na Play Console.
- Android: PNG em `cache/shared_images/palavra-do-dia.png` (sobrescrito), entregue por `FileProvider` com permissão temporária de leitura.

## Fase 2 (planejado, não implementar)

- Domínio próprio (D-001) servindo `/.well-known/assetlinks.json` → **Android App Links** (`https://<dominio>/o/{slug}` abre a oração no app; sem o app, página web com a oração e botão da Play Store — também ajuda SEO).
- **Firebase Dynamic Links foi descontinuado** (2025) — não usar. App Links + página própria substituem.
- Referral: código de indicação opcional no link + Play Install Referrer API no primeiro uso. Exige revisão de privacidade antes.
- Contagem de compartilhamentos: evento anônimo agregado no backend, se necessário.

## Em aberto

- **DECISION NEEDED (D-015):** formato do link do MVP.
- TODO: texto final do convite (copy) — decisão de produto.
