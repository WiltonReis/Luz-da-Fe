# ADR-003 — Backend Java 25 + Spring Boot 4 + Gradle

- **Status:** Aceito (Java 25 + Spring Boot) · **Proposto** (Gradle como build tool — D-020)
- **Data:** 2026-10-21
- **Relacionados:** ADR-005, ADR-009

## Contexto

Requisito do dono: Java 25 obrigatório, Spring Boot, Lombok. Spring Boot 4.x tem suporte oficial a Java 25; a linha 4.1 está GA desde junho/2026 (spring.io, verificado em 2026-10-21). O mobile já usa Gradle (Kotlin DSL).

## Decisão

1. **Java 25** (LTS) via toolchain do Gradle. **Sem preview features.**
2. **Spring Boot 4.1.x** (patch mais recente no bootstrap).
3. **Gradle com Kotlin DSL** como build tool do backend, em build independente do mobile.
4. Recursos modernos de Java quando melhoram modelagem/legibilidade: records, sealed types, pattern matching em `switch`, text blocks, Sequenced Collections; virtual threads habilitadas pelo Spring (decisão final no bootstrap, com teste de carga simples).
5. **Lombok** de forma restrita (regras em `.claude/rules/backend.md`); records têm prioridade para estruturas imutáveis. Versão gerenciada pelo BOM do Spring Boot — confirmar suporte a JDK 25 no bootstrap.
6. Starters mínimos: web, security, oauth2-resource-server, validation, data-jpa, flyway, actuator; testcontainers em teste.

### Por que Gradle e não Maven

| Critério | Gradle (KTS) | Maven |
|---|---|---|
| Consistência com o mobile | mesma ferramenta, mesma linguagem de build, mesmo raciocínio de version catalog | segunda ferramenta |
| Source set de integração separado | JVM Test Suite nativo | plugin Failsafe (também ok) |
| Builds incrementais/cache | melhor | ok |
| Simplicidade/declaratividade | menor | maior |

A vantagem decisiva é **uma ferramenta de build no projeto inteiro** (equipe pequena, agentes de IA com um só conjunto de convenções). Maven continua alternativa aceitável se o dono preferir (D-020) — nada na arquitetura depende disso.

## Alternativas consideradas

| Alternativa | Por que não |
|---|---|
| Kotlin no backend | Requisito explícito de Java 25 |
| Java 21 | Requisito explícito de Java 25; 25 também é LTS |
| Quarkus/Micronaut | Requisito de Spring Boot; ecossistema/familiaridade |

## Consequências

- Positivas: stack madura, LTS, suporte longo; recursos de linguagem que reduzem boilerplate sem Lombok excessivo.
- Negativas: Spring Boot 4 é recente — algumas bibliotecas de terceiros (ex.: springdoc) precisam de versão compatível; verificar cada uma.
- Mais difícil de mudar: framework web e de segurança.

## Gatilhos para revisitar

- Biblioteca essencial incompatível com Spring Boot 4/Java 25.
- Dono preferir Maven (antes do bootstrap, custo zero; depois, custo baixo).
