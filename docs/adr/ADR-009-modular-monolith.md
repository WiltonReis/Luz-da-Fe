# ADR-009 — Backend como monólito modular com ports & adapters seletivo

- **Status:** Proposto
- **Data:** 2026-10-21
- **Relacionados:** ADR-003, `docs/architecture.md`, `.claude/rules/backend.md`

## Contexto

Requisitos conflitantes a equilibrar: domínio independente de frameworks e Dependency Inversion **vs.** sem overengineering, sem interface para toda classe, sem camadas de mapeamento inúteis. MVP de baixo custo, uma pessoa + agentes de IA. Futuro com IA/áudio e App Store, sem microserviços.

## Decisão

1. **Um único deployable** (Spring Boot), organizado em **módulos por feature** (`identity`, `bible`, `dailyword`, `prayer`, `favorite`, `subscription`) + `shared` transversal.
2. Cada módulo: `domain` (Java puro), `application` (serviços concretos + ports), `api` (controllers/DTOs), `infrastructure` (adapters).
3. **Ports & adapters seletivo:** interface apenas em fronteira com infraestrutura externa ou quando há duas implementações reais/planejadas ou necessidade de fake em testes de regra crítica. Lista em `architecture.md`.
4. Módulos de conteúdo sem regra de domínio usam projeções diretas do repositório (sem entidade de domínio duplicada nem mapeamento extra). Domínio separado de JPA apenas onde há invariantes (identity, subscription).
5. Comunicação entre módulos por chamadas síncronas à camada `application`; sem eventos/filas no MVP.
6. Single Gradle module no início; separação física (multi-módulo Gradle ou Spring Modulith) só se as fronteiras forem violadas com frequência.
7. Proposto: testes ArchUnit verificando `domain` sem dependências de Spring/JPA e direção entre camadas.

## Alternativas consideradas

| Alternativa | Por que não |
|---|---|
| Camadas técnicas globais (`controllers/`, `services/`, `repositories/`) | Baixa coesão; features espalhadas; difícil extrair depois |
| Hexagonal/Clean "completo" em todo módulo | Interfaces e mapeamentos sem benefício em CRUD de conteúdo |
| Microserviços | Custo operacional sem necessidade; contraria o princípio do projeto |
| Spring Modulith desde o início | Dependência extra; reavaliar quando houver eventos entre módulos (ex.: narração) |

## Consequências

- Positivas: coesão por feature; Dependency Inversion onde importa; código simples onde não importa; extração futura de um módulo é possível.
- Negativas: a regra "quando criar port" exige julgamento — mitigado pela tabela em `architecture.md` e revisão do `code-reviewer`.

## Gatilhos para revisitar

- Necessidade de processamento assíncrono entre módulos (ex.: narração) → avaliar eventos de aplicação/Spring Modulith.
- Um módulo com escala ou ciclo de deploy muito diferente dos demais.
