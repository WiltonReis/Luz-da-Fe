# Roadmap

Ordem pensada para entregar valor cedo e deixar integrações caras/arriscadas (billing, ads) para quando a base estiver testada.

## Fase 0 — Fundação (atual)

- [x] CLAUDE.md, `.claude/rules`, agentes, skills
- [x] `docs/` e ADRs iniciais
- [ ] Decisões bloqueantes: D-002 (tradução), D-016 (Git/CI). D-013 (DI/banco local) resolvida em 2026-10-22; D-001 (pacote `br.com.fatcatstudio.luzdafe`) em 2026-11-12.

## Protótipo visual (feito em 2026-10-21)

- `mobile/` com todas as telas do MVP navegáveis, dados de exemplo e serviços simulados (`mobile/README.md`). Serve para validar UX antes do backend; o pacote `prototype` será substituído por implementações reais.

## Fase 1 — Bootstrap

- (feito em 2026-12-29, sem CI) Backend gerado (Java 25, Spring Boot 4.1.x), PostgreSQL local, Flyway, health check, testes de integração com Testcontainers rodando.
- Mobile gerado (`shared` + `androidApp`, targets iOS só de compilação), tema base, navegação vazia, teste de exemplo.
- CI mínimo. Comandos reais no `CLAUDE.md`.

## Fase 2 — MVP (ordem sugerida)

1. **Conteúdo de leitura (backend):** importação da tradução (D-002), Palavras do Dia, orações, API admin mínima (D-006).
2. **App leitura:** home, Palavra do Dia, orações, cache offline. Sem login (D-003).
3. **Compartilhamento** (`sharing.md`).
4. **Lembrete diário local** (D-009) — feito no app em 2026-10-22 (WorkManager + onboarding).
5. **Login Google + sessão** (`authentication.md`) — feito em 2026-12-29 no backend e no app; falta configurar as credenciais (`google-login-setup.md`).
6. **Favoritos** sincronizados.
7. **Perfil/configurações + exclusão de conta + consentimento** (`privacy.md`).
8. **Anúncios** com UMP (D-011, D-012).
9. **Assinatura Premium** + RTDN + reconciliação (`monetization.md`, D-005).
10. **Lançamento:** política de privacidade/termos, Data Safety, teste fechado (12 testadores × 14 dias se conta pessoal), produção.

## Fase 3 — Pós-MVP

- Histórico/progresso de leitura e leitor da Bíblia (citado na visão, fora do MVP).
- Domínio + App Links + páginas web das orações; referral.
- Push notifications (se necessário), plano anual/trial, crash reporting/analytics (D-010).
- Observabilidade com Prometheus/Grafana/Loki se o volume justificar.

## Fase 4 — Palavra do Dia narrada por IA (ADR-010)

- Já existe no protótipo: botão central em destaque na barra inferior e tela do player (Premium; reprodução simulada). Falta: geração de texto/áudio no backend, armazenamento + CDN, interface de player de mídia na plataforma (Media3 / AVPlayer) e verificação de acesso no servidor.

## Fase 5 — iOS

- `iosApp`, implementações `iosMain` das interfaces de plataforma, Sign in with Apple, StoreKit 2 + App Store Server API.
