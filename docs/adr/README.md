# Architecture Decision Records

Registram decisões arquiteturais relevantes: difíceis de reverter, com trade-offs reais ou que orientam muitas outras decisões. Decisões triviais não viram ADR.

- Criar: skill `new-adr` (usa [`0000-template.md`](0000-template.md)).
- Status: `Proposto` → `Aceito` | `Rejeitado`; depois `Substituído por ADR-xxx` / `Obsoleto`.
- ADR aceito não é editado (exceto correções de digitação e links). Mudança de decisão = novo ADR.
- Índice com status: [`../decisions.md`](../decisions.md#adrs).

| ADR | Título |
|---|---|
| [001](ADR-001-kotlin-multiplatform.md) | Kotlin Multiplatform, Android primeiro |
| [002](ADR-002-compose-multiplatform.md) | Compose Multiplatform para UI compartilhada |
| [003](ADR-003-backend-java25-spring-boot.md) | Backend Java 25 + Spring Boot 4 + Gradle |
| [004](ADR-004-authentication.md) | Autenticação: Google ID token → sessão própria do backend |
| [005](ADR-005-postgresql-flyway.md) | PostgreSQL + Flyway |
| [006](ADR-006-monetization-entitlements.md) | Assinatura verificada no backend e entitlements |
| [007](ADR-007-bible-content.md) | Conteúdo bíblico com licença aberta |
| [008](ADR-008-testing-strategy.md) | Estratégia de testes e TDD |
| [009](ADR-009-modular-monolith.md) | Monólito modular com ports & adapters seletivo |
| [010](ADR-010-ai-narration-deferred.md) | Narração por IA adiada, com pontos de extensão |
