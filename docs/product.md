# Produto

## Visão

**Luz da Fé** — app cristão para o dia a dia: uma Palavra do Dia com trecho bíblico, reflexão e oração; orações para ler, favoritar e compartilhar. Gratuito com anúncios; Premium por assinatura (preço inicial planejado: R$ 7,90/mês, configurado na Play Console).

Estratégia de plataforma: **Android primeiro**, iOS no futuro sobre a mesma base Kotlin Multiplatform (ADR-001).

Objetivos do MVP: lançar rápido, operar barato (alvo: custo fixo de infraestrutura de poucas dezenas de reais/mês — validar em D-008), medir retenção e conversão.

## Escopo do MVP

| # | Funcionalidade | Notas / decisões |
|---|---|---|
| 1 | Cadastro/login | Somente Google (D-004); primeiro login cria conta |
| 2 | Login Google | Credential Manager + validação no backend (`authentication.md`) |
| 3 | Tela inicial | Palavra do Dia em destaque + acesso a orações |
| 4 | Palavra do Dia | Uma por data; data local do dispositivo (D-007) |
| 5 | Trecho bíblico | Da tradução escolhida em D-002, com atribuição |
| 6 | Oração | Associada à Palavra do Dia + lista de orações |
| 7 | Favoritos | Exige login (D-003); sincronizados no backend |
| 8 | Compartilhamento | Share sheet nativo com convite para instalar (`sharing.md`) |
| 9 | Anúncios | AdMob, só para quem não tem `AD_FREE` (`monetization.md`) |
| 10 | Assinatura Premium | Google Play Billing, verificada no backend |
| 11 | Perfil/configurações | Conta, assinatura, horário do lembrete, privacidade, **excluir conta** (obrigatório pela Play) |
| 12 | Notificações básicas | Lembrete diário local (D-009) |

## Fora do MVP (registrado para não ser esquecido)

- Histórico/progresso de leitura e leitor completo da Bíblia — aparece na visão, mas não na lista do MVP → fase 2 (`roadmap.md`).
- Narração por IA (ADR-010), push notifications, App Links com domínio próprio, referral, múltiplos planos, iOS.
- Microserviços, filas distribuídas, Kubernetes, recomendação.

## Regras de produto conhecidas

- Usuário sem login vê Palavra do Dia e orações, com anúncios (se D-003 confirmado).
- Premium não deve ver anúncios.
- **Orações** são um acervo permanente (não diário), favoritável, em duas abas: **Para cada momento** (Manhã, Tarde, Dormir, Refeição, Agradecimento, Proteção, Família, Cura, Paz — cada categoria com orações curtas e longas) e **Tradicionais** (Pai Nosso, Ave-Maria, Credo…, com a origem indicada). Cada oração tem player de narração por IA: Premium ouve direto; gratuito ouve após anúncio premiado.
- **Playlists** (em Favoritos, aba "Playlists"): o usuário cria listas de orações pelo ícone ao lado do coração e muda a ordem arrastando (pela alça ou tocando e segurando o card; leitor de tela tem as ações "Mover para cima/baixo"). Premium ouve a playlist inteira narrada em sequência; todos podem **ler em sequência** (no gratuito, banner a cada 2 orações). Em Favoritos, desmarcar o coração remove o item.
- Palavra do Dia narrada por IA (futuro, ADR-010): acesso pelo botão central em destaque da barra inferior; exclusiva para assinantes (`AUDIO_NARRATION`). Gratuito vê o player bloqueado com convite para os Planos.
- Palavra do Dia: gratuito acessa hoje e os 6 dias anteriores; dias mais antigos abrem assistindo a um anúncio premiado (vale só enquanto a pessoa estiver naquele dia; ao sair, precisa assistir de novo). Premium acessa todo o histórico sem anúncio. Datas futuras nunca. Escolha do dia por calendário.
- Usuário que cancela a assinatura continua Premium até o fim do período pago.
- Excluir a conta **não** cancela a assinatura na Google Play — o app deve informar e oferecer o link de gerenciamento da assinatura antes.

## Em aberto

- **DECISION NEEDED (D-006):** origem e fluxo editorial do conteúdo diário. Reflexões/orações geradas por IA no futuro precisam de revisão humana (precisão teológica) antes de publicar.
- **DECISION NEEDED (D-011):** público-alvo declarado.
