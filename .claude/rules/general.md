# Regras gerais (todo o repositório)

## Comportamento do agente

- Faça o que foi pedido, no escopo pedido. Melhorias fora do escopo: **sugira**, não implemente.
- Não invente APIs, assinaturas de SDK, versões de biblioteca, regras de negócio ou textos legais. Se não souber, consulte a documentação oficial atual (WebFetch) ou pergunte.
- Antes de mudar arquitetura, leia `docs/architecture.md` e os ADRs em `docs/adr/`. Se a mudança contradiz um ADR, proponha um novo ADR que o substitua — não ignore o existente.
- Se uma tarefa depende de item em aberto em `docs/decisions.md`, pare e pergunte em vez de escolher silenciosamente.
- Não ignore erros de compilação, warnings de segurança ou vulnerabilidades conhecidas para "terminar a tarefa".
- Não duplique código conscientemente. Se a duplicação for proposital (ex.: DTO mobile × DTO backend), deixe isso explícito.

## Abstração

Crie interface **somente** quando houver ao menos um destes motivos:

| Motivo | Exemplo |
|---|---|
| Fronteira com infraestrutura (port/gateway) | `GooglePlayGateway`, `GoogleIdTokenVerifier` |
| Recurso de plataforma no KMP | `ShareLauncher`, `BillingClientFacade` |
| Duas implementações reais (agora ou já planejadas em ADR) | `StoreSubscriptionVerifier` (Play hoje, App Store no ADR-006) |
| Isolar algo lento/não determinístico em teste | relógio (`java.time.Clock`), gerador de IDs |

Proibido: `FooService` + `FooServiceImpl` com uma única implementação, factories de factories, camadas "por precaução".

## Nomes

- Inglês em código. Use o glossário `docs/glossary.md` para traduzir conceitos do domínio (ex.: Palavra do Dia = `DailyWord`, Oração = `Prayer`).
- Nomes descrevem intenção de negócio, não tecnologia (`FavoriteRepository`, não `FavoriteJpaDaoHelper`).

## Dependências — checklist obrigatório antes de adicionar

1. É realmente necessária? Existe solução na plataforma/stdlib/framework já usado?
2. Manutenção ativa (releases no último ano, issues respondidas)?
3. Licença compatível com uso comercial fechado (evite GPL/AGPL)?
4. No mobile: suporta **todos os targets do `shared`** (Android + iOS)? Se não, só pode entrar em `androidMain`/`androidApp`.
5. Vulnerabilidades conhecidas? Tamanho no APK? Custo (SaaS)?
6. Versão declarada no version catalog / BOM — nunca versão solta.
7. Se for arquiteturalmente relevante (framework, SDK de terceiro, serviço pago): registrar em ADR ou `docs/architecture.md`.

## Mensagens e i18n

- Texto exibido ao usuário em pt-BR, sempre em recursos (Compose Resources no mobile), nunca string literal em composable.
- Logs, exceções internas e códigos de erro em inglês.
