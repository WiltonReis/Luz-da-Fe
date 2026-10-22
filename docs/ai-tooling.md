# Ferramentas de IA (Claude Code)

Estrutura verificada na documentação atual do Claude Code em 2026-10-21 (code.claude.com/docs: memory, sub-agents, skills).

## Como as instruções se organizam

| Mecanismo | Arquivo | Quando carrega | Conteúdo |
|---|---|---|---|
| CLAUDE.md | `/CLAUDE.md` | toda sessão | contexto global, stack, comandos, ponteiros (< 200 linhas) |
| Rules sem `paths` | `.claude/rules/general.md`, `security.md` | toda sessão | regras transversais |
| Rules com `paths` | `backend.md`, `mobile.md`, `testing.md`, `documentation.md` | ao ler/editar arquivo que casa com o glob | regras do contexto |
| Skills | `.claude/skills/<nome>/SKILL.md` | sob demanda (invocação ou relevância) | procedimentos passo a passo |
| Agents | `.claude/agents/<nome>.md` | quando delegado | papéis especializados com ferramentas restritas |
| Permissões | `.claude/settings.json` | sempre (enforced) | bloqueio de leitura de segredos, comandos pré-aprovados |

Não existe arquivo `.rules` legado neste projeto.

## Agentes

| Agente | Responsabilidade | Pode modificar | Não deve modificar |
|---|---|---|---|
| `backend-engineer` | features do backend com TDD | `backend/**`, `docs/api.md`, `docs/database.md` | `mobile/**`, ADRs aceitos |
| `mobile-engineer` | features do app KMP com TDD | `mobile/**` | `backend/**`, contrato da API |
| `qa-engineer` | escrever/melhorar testes, investigar falhas | arquivos de teste, `docs/testing.md` | código de produção (sugere, não altera) |
| `code-reviewer` | revisão de arquitetura, segurança, testes, LGPD | nada (somente leitura) | tudo |

Evitar conflitos:
- Mudança de contrato de API: `backend-engineer` primeiro (backend + `docs/api.md`), depois `mobile-engineer` consome. Nunca em paralelo no mesmo endpoint.
- Agentes em paralelo só em áreas disjuntas (`backend/` × `mobile/`) ou em worktrees separados.
- Migrations com nome por timestamp evitam colisão de versão Flyway.
- `code-reviewer` roda ao final de cada feature, antes do commit.

## Skills do projeto (criadas)

| Skill | Uso |
|---|---|
| `new-adr` | Criar ADR numerado a partir do template e atualizar índices |
| `conventional-commit` | Checklist pré-commit + mensagem Conventional Commits (só invocada pelo usuário) |
| `backend-feature` | Roteiro TDD para uma fatia de feature no backend (migration → domínio → aplicação → API) |
| `kmp-platform-capability` | Adicionar recurso de plataforma (interface em commonMain + impl Android + fake de teste) |

### Skills sugeridas para depois (criar quando a feature chegar)

| Skill | Gatilho para criar |
|---|---|
| `play-billing-verification` | ao implementar `subscription` — checklist de verificação, estados, idempotência, RTDN |
| `lgpd-data-change` | ao primeiro dado pessoal novo pós-MVP — atualiza inventário, Data Safety, exclusão |
| `android-release` | antes do primeiro release — versionamento, assinatura, trilhas, checklist de políticas |
| `content-import` | quando o fluxo editorial (D-006) estiver definido |

Não criadas de propósito: skills genéricas de "Spring Boot", "Java 25", "PostgreSQL", "OAuth2" — o conteúdo útil está nas rules e docs; skills genéricas duplicariam e envelheceriam. Avaliar skills oficiais mantidas por fornecedores (ex.: JetBrains/Kotlin) antes de escrever as próprias, revisando o conteúdo antes de instalar.

## MCPs

Nenhum MCP é necessário para o MVP. Preferir CLI (mais barato em contexto e sem servidor extra).

| Necessidade | Recomendação | Custo |
|---|---|---|
| GitHub (PRs, issues, Actions) | `gh` CLI via Bash, em vez de MCP | grátis |
| Documentação oficial atual | WebFetch nas páginas oficiais (já disponível). Opcional: MCP de documentação de bibliotecas (ex.: Context7) — verificar plano gratuito e confiabilidade | grátis/freemium |
| PostgreSQL | Opcional: MCP Postgres **somente leitura** apontando para o banco **local**. Nunca produção | grátis (OSS) |
| Android | `adb` e Gradle via Bash. MCP de automação de dispositivo só se testes E2E manuais virarem gargalo | grátis |
| Observabilidade | MCP do Grafana apenas quando Grafana existir (fase 3) | — |

Antes de habilitar qualquer MCP: verificar mantenedor, permissões solicitadas e se ele envia dados do projeto a terceiros.
