# Deploy, operação e publicação

## Princípio de custo

MVP com **um processo de backend + um PostgreSQL**, backups e TLS. Nada de Kubernetes, filas, múltiplas regiões.

## Hospedagem — DECISION NEEDED (D-008)

| Opção | Custo aproximado | Prós | Contras |
|---|---|---|---|
| A. VPS pequena (2 vCPU / 2–4 GB) + Docker Compose (app + PostgreSQL) + Caddy (TLS automático) | baixo, fixo | Mais barato, controle total, rate limit no Caddy | Você opera SO, atualizações, backups (enviar para object storage) |
| B. PaaS para o app (container) + PostgreSQL gerenciado | baixo a médio | Backups/patches do banco gerenciados, deploy simples | Custo cresce com uso; free tiers podem hibernar (cold start) |
| C. Nuvem grande (GCP/AWS) com serviços gerenciados | médio | Proximidade com Pub/Sub (GCP) | Complexidade e custo desproporcionais para o MVP |

Recomendação: **A** se houver disposição para operar o servidor; **B** se o tempo do dono valer mais que a diferença de custo. Preços mudam — cotar na decisão. Considerar região: Brasil (latência, LGPD simplificada) vs. exterior (transferência internacional, ver `privacy.md`).

## Artefato

- Imagem OCI do backend (Spring Boot `bootBuildImage` ou Dockerfile multi-stage — decidir no bootstrap), versão = SHA do commit.
- Migrations Flyway executadas na inicialização da aplicação (adequado para instância única). Revisitar se houver várias instâncias.

## Observabilidade (começar simples)

| Agora (MVP) | Depois (quando houver dor real) |
|---|---|
| Logs estruturados JSON nativos do Spring Boot (`logging.structured.format.console`) com `requestId` | Loki + Grafana |
| `GET /actuator/health` (liveness/readiness) para o host/proxy | Alertas |
| Métricas Micrometer (HTTP, JVM, pool do banco) disponíveis no Actuator | `micrometer-registry-prometheus` + Prometheus + Grafana |
| Tratamento de erros consistente (`ProblemDetail`) e erros 5xx logados com stack trace no servidor | Tracing (Micrometer Tracing / OpenTelemetry) |
| Android vitals da Play Console | Crash reporting (D-010) |
| Monitor externo de uptime gratuito batendo no health check | — |

## Publicação Android

- Play App Signing; upload key fora do repositório (`security.md`).
- Trilhas: interno → fechado → produção.
- **Conta pessoal de desenvolvedor** (criada após nov/2023): exige teste fechado com **pelo menos 12 testadores por 14 dias contínuos** antes de liberar produção (regra vigente conforme Play Console — reconfirmar). Planejar recrutamento de testadores no roadmap. Conta de organização tem regras diferentes (D-017).
- Requisitos a reconfirmar na data do lançamento: target API level mínimo exigido pela Play, versão mínima da Play Billing Library, Data Safety, política de exclusão de conta, declaração de anúncios, público-alvo.
- Taxa única da conta de desenvolvedor Google Play.

## Pub/Sub (RTDN)

- Projeto no Google Cloud com tópico + assinatura push para o backend; service account com permissão mínima. Cota gratuita deve cobrir o MVP (confirmar preços).

## Futuro: áudio da narração (ADR-010)

- Object storage compatível com S3 + CDN; preferir provedor sem custo de egress. Não provisionar antes da feature.
