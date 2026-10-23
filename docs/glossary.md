# Glossário

Termos de domínio e o nome usado no código. Ao introduzir um conceito novo, adicione aqui antes de nomear classes/tabelas.

| Português (UI / negócio) | Código (inglês) | Observação |
|---|---|---|
| Luz da Fé | — | Nome do app (marca). Não confundir com a funcionalidade "Palavra do Dia" |
| Palavra do Dia | `DailyWord` | Conteúdo publicado para uma data. Tabela `daily_words`, rota `/daily-words` |
| Trecho bíblico / passagem | `Passage` | Intervalo de versículos (ex.: Sl 23:1-6) |
| Referência bíblica | `PassageReference` | Livro + capítulo + versículo inicial/final. Não é protegida por direito autoral |
| Versículo | `Verse` | |
| Livro (da Bíblia) | `BibleBook` | Código OSIS/USFM (ex.: `PSA`) |
| Tradução / versão bíblica | `BibleTranslation` | Ex.: BLIVRE. Carrega licença e atribuição |
| Oração | `Prayer` | Acervo permanente |
| Para cada momento / Tradicionais | `PrayerCollection.EVERYDAY` / `PrayerCollection.TRADITIONAL` | Abas da tela de Orações |
| Categoria (Manhã, Tarde, Dormir, Refeição…) | `PrayerCategory` | Só em "Para cada momento" |
| Liberação por anúncio | rewarded unlock (`NarrationAccess.UNLOCKED_BY_AD`) | Vale enquanto o usuário permanece no conteúdo |
| Reflexão / meditação | `Reflection` | Texto devocional da Palavra do Dia |
| Favorito | `Favorite` | |
| Playlist | `Playlist` | Lista de orações do usuário; leitura em sequência (`ReadingItem`) ou narração em fila |
| Compartilhamento | `Share` | |
| Usuário | `User` | |
| Identidade externa (conta Google) | `ExternalIdentity` | provider + subject (`sub`) |
| Assinatura | `Subscription` | Registro na loja (Google Play, futuramente App Store) |
| Plano | `Plan` | `FREE`, `PREMIUM` |
| Direito de acesso | `Entitlement` / `Feature` | O que o usuário pode usar agora (ex.: `AD_FREE`) |
| Loja | `Store` | `GOOGLE_PLAY`, futuramente `APP_STORE` |
| Token de compra | `purchaseToken` | Identificador da compra na Google Play — dado sensível em log |
| Notificação (lembrete diário) | `DailyReminder` | Notificação local |
| Narração (futuro) | `Narration` / `DailyWordAudio` | Ver ADR-010 |
| Administrador | `ADMIN` (role) | Publica conteúdo |
