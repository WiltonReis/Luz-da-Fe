# Registro de decisões

Duas listas: **pendentes** (precisam do dono do produto) e **ADRs** (decisões arquiteturais registradas em `docs/adr/`).
Ao resolver uma pendência: mova para "Resolvidas", com data e link para o ADR ou doc que a registra.

Legenda de prioridade: 🔴 bloqueia o bootstrap · 🟠 bloqueia a feature indicada · 🟢 pode esperar.

## Pendentes — DECISION NEEDED

| ID | Prio | Decisão | Recomendação | Afeta |
|---|---|---|---|---|
| D-001 | 🔴 | ~~Nome do app~~ (**resolvido: Luz da Fé**). Pendente: domínio próprio e **applicationId / pacote base** (o applicationId é imutável após publicar na Play Store) | Registrar um domínio (ex.: `luzdafe.com.br` ou `.app`, se disponível) e derivar o pacote dele (ex.: `br.com.luzdafe.app`). Até decidir, docs usam `<basepackage>`; o protótipo usa `com.palavradodia` / `com.palavradodia.prototype` | tudo |
| D-002 | 🔴 | Tradução bíblica do MVP | **Bíblia Livre (BLIVRE), CC BY 4.0**, após checagem jurídica. Ver `bible-content-licensing.md` e ADR-007 | bible, dailyword |
| D-003 | 🟠 | Login obrigatório para usar o app? | **Não.** Conteúdo (Palavra do Dia, orações) sem login; login exigido para favoritos sincronizados e assinatura. Reduz atrito de aquisição | auth, favoritos, UX |
| D-004 | 🟠 | "Cadastro/login" do MVP: só Google ou também e-mail/senha? | **Só Google** no MVP (primeiro login cria a conta). E-mail/senha exigiria fluxo de senha, verificação e recuperação — custo e risco altos. Ver ADR-004 | auth |
| D-006 | 🟠 | Origem e autoria do conteúdo diário (reflexões, orações): autoral, curado, licenciado? Fluxo editorial? | Conteúdo autoral do dono do produto, cadastrado via API admin + importação em lote (JSON). Sem painel admin no MVP | dailyword, prayer, licenciamento |
| D-007 | 🟠 | O que define "o dia" da Palavra do Dia | **Data local do dispositivo** (Brasil tem 4 fusos). Backend aceita até hoje+1 (UTC) para evitar raspagem de conteúdo futuro; datas passadas seguem a regra de acesso por plano (D-005) | dailyword |
| D-008 | 🟠 | Hospedagem do backend + PostgreSQL | VPS pequena (Docker Compose + Caddy + backups) **ou** PaaS com Postgres gerenciado. Comparação em `deployment.md` | deploy, custo, LGPD |
| D-010 | 🟢 | Analytics e crash reporting (provedor, consentimento) | MVP: relatórios da Play Console (Android vitals, aquisição com UTM) + logs do backend. Avaliar Crashlytics/Sentry antes do lançamento, com impacto LGPD documentado | privacidade |
| D-011 | 🟠 | Público-alvo/faixa etária declarada na Play Console | Declarar 18+ ou 13+ (não "crianças") para evitar Families Policy; filtrar categorias de anúncio sensíveis | ads, privacidade |
| D-014 | 🟢 | Onde aplicar rate limiting | No proxy reverso (Caddy/Nginx) + limite específico no endpoint de login no app | segurança |
| D-015 | 🟠 | Link no compartilhamento | MVP: link da Play Store com `referrer`/UTM (zero infra). Fase 2: domínio próprio + Android App Links + página web da oração | sharing |
| D-016 | 🔴 | Hospedagem do Git e CI | GitHub (repositório privado) + GitHub Actions | dev |
| D-017 | 🟠 | Conta de desenvolvedor e controlador LGPD: pessoa física ou jurídica (MEI/ME)? | Avaliar com contador. Conta **pessoal** na Play exige teste fechado com 12 testadores por 14 dias antes da produção; conta de organização exige D-U-N-S | publicação, privacidade, impostos |
| D-018 | 🟢 | Oferta de teste grátis / preço introdutório | Lançar sem trial; avaliar trial de 7 dias após medir conversão | monetização |
| D-019 | 🟠 | Como um usuário vira ADMIN | Lista de e-mails Google em variável de ambiente `ADMIN_EMAILS` aplicada no login (sem endpoint para promover) | segurança, conteúdo |
| D-021 | 🟠 | **Público confessional** (católico, evangélico ou cristão em geral). O app já tem orações católicas (Ave-Maria, Salve-Rainha, Credo com "santa Igreja Católica") a pedido do dono, mas a BLIVRE (D-002) segue o cânon protestante, **sem os livros deuterocanônicos** | Se o foco for católico: reavaliar a tradução (traduções católicas abertas em português são raras; licenciar pode ser necessário). Se for amplo: rotular orações por tradição e permitir ocultar a aba Tradicionais | bíblia, orações, marketing |
| D-022 | 🟠 | Redação e direitos das **orações tradicionais** | Usar versões populares de domínio comum; confirmar que não reproduzem tradução litúrgica protegida (ex.: textos oficiais da CNBB) e revisar a redação com alguém da tradição antes do lançamento | orações, jurídico |
| D-020 | 🟢 | Ferramenta de build do backend | **Gradle Kotlin DSL** (proposto no ADR-003). Maven é alternativa aceitável se o dono preferir | backend |

## ADRs

| ADR | Título | Status |
|---|---|---|
| [ADR-001](adr/ADR-001-kotlin-multiplatform.md) | Kotlin Multiplatform, Android primeiro | Aceito |
| [ADR-002](adr/ADR-002-compose-multiplatform.md) | Compose Multiplatform para UI compartilhada | Aceito |
| [ADR-003](adr/ADR-003-backend-java25-spring-boot.md) | Backend Java 25 + Spring Boot 4 + Gradle | Aceito (build tool: Proposto) |
| [ADR-004](adr/ADR-004-authentication.md) | Autenticação: Google ID token → sessão própria do backend | Proposto |
| [ADR-005](adr/ADR-005-postgresql-flyway.md) | PostgreSQL + Flyway | Aceito |
| [ADR-006](adr/ADR-006-monetization-entitlements.md) | Assinatura verificada no backend e modelo de entitlements | Proposto |
| [ADR-007](adr/ADR-007-bible-content.md) | Conteúdo bíblico: tradução com licença aberta | Proposto (depende de D-002) |
| [ADR-008](adr/ADR-008-testing-strategy.md) | Estratégia de testes e TDD | Aceito |
| [ADR-009](adr/ADR-009-modular-monolith.md) | Backend como monólito modular com ports & adapters seletivo | Proposto |
| [ADR-010](adr/ADR-010-ai-narration-deferred.md) | Narração por IA adiada, com pontos de extensão | Aceito |

## Resolvidas

| ID | Decisão | Data | Registro |
|---|---|---|---|
| D-013 | Mobile: banco local **Room 3 (KMP)** com SQLite empacotado (`androidx.room3`, `androidx.sqlite:sqlite-bundled`) para favoritos, playlists e preferências do aparelho (sem DataStore: uma tecnologia a menos). **DI manual** (`AppContainer`) por enquanto: o grafo cabe numa classe; Koin volta à mesa se o container ficar difícil de manter (ex.: com o backend) | 2026-10-22 | `docs/architecture.md` › Mobile |
| D-009 | Lembrete diário **local** com WorkManager (sem push, sem backend): permissão pedida no onboarding, horário escolhido pelo usuário, reagendado a cada abertura do app | 2026-10-22 | `docs/architecture.md` › Mobile, `docs/privacy.md` |
| D-012 | Formatos de anúncio (plano gratuito): **banner** na Home (entre reflexão e oração do dia) e no fim da oração + **intersticial em vídeo ao sair de uma oração** (revisado em 2026-10-22: era ao abrir), **a cada 5 orações, mínimo 3 min entre anúncios em tela cheia, nunca nas primeiras 24 h após instalar e adiado se houve anúncio premiado recente**. Premium não vê nenhum. + **Premiado (rewarded)** para abrir Palavra do Dia com mais de 7 dias e para **ouvir uma oração narrada**, sempre uma visita por anúncio. Decidido pelo dono do produto ("anúncio é o que vai pagar") | 2026-10-22 | `docs/monetization.md` › Anúncios |
| D-005 | Benefícios Premium no MVP: **sem anúncios** + **histórico completo de Palavras do Dia sem anúncio** (gratuito vê os últimos 7 dias; dias anteriores só assistindo a um anúncio premiado, por visita). narração por IA da Palavra do Dia (exclusiva) e das orações sem anúncio — ainda simulada (ADR-010) | 2026-10-22 | `docs/monetization.md`, `docs/product.md` |
| D-001 (parcial) | Nome do app: **Luz da Fé** (definido pelo dono). "Palavra do Dia" segue como nome da funcionalidade diária | 2026-10-22 | `CLAUDE.md`, `README.md`, strings do app |
