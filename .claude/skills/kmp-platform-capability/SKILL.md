---
name: kmp-platform-capability
description: Adiciona ao app KMP um recurso dependente de plataforma (billing, login Google, anúncios, compartilhamento, notificações, armazenamento seguro, etc.) mantendo commonMain livre de APIs Android. Use sempre que uma feature mobile precisar de SDK ou API nativa.
paths:
  - "mobile/**"
---

# Recurso de plataforma no KMP

## 1. Precisa mesmo de abstração?
- Já existe biblioteca multiplataforma que resolve (Ktor, kotlinx-datetime, DataStore, Room KMP)? Use-a direto — sem interface.
- É uma primitiva trivial (abrir URL, nome da plataforma)? `expect`/`actual` basta.
- É um serviço com comportamento (estado, callbacks, erros)? → interface (passos abaixo).

## 2. Interface em `commonMain`
- Local: `shared/src/commonMain/kotlin/<basepackage>/core/platform/`.
- Desenhe pela **necessidade do app**, não espelhando o SDK: tipos próprios (sealed classes para resultado/erro), `suspend`/`Flow` em vez de callbacks, nenhum tipo do SDK na assinatura.
- Pense no iOS ao desenhar (StoreKit, Keychain, UIActivityViewController), mas **não** implemente iOS.

## 3. Fake + testes em `commonTest` (feito pelo `qa-engineer`)
O `mobile-engineer` não escreve esta etapa: pede o `qa-engineer` e implementa depois que o teste falhar.
- Crie `Fake<Nome>` configurável (sucesso, erro, cancelamento).
- Teste o ViewModel/repositório que usa a interface com o fake (TDD: veja falhar primeiro).

## 4. Implementação Android em `androidMain`
- Consulte a documentação oficial **atual** do SDK antes de escrever (versões e APIs mudam).
- Converta callbacks em `suspend` com `suspendCancellableCoroutine`; mapeie erros do SDK para o tipo de erro da interface.
- Se precisar de `Activity`, receba-a de forma explícita e sem guardar referência longa (evitar vazamento de memória).
- Dependência do SDK declarada só no source set Android, versão no `libs.versions.toml`, passando pelo checklist de dependências.

## 5. Registro na DI
- Binding comum no módulo de DI em `commonMain`; binding Android em módulo de plataforma em `androidMain`.
- iOS: deixe ausente (sem stub) até existir tarefa de iOS; documente a pendência em `docs/architecture.md` se necessário.

## 6. Verificar
- Testes do `shared` verdes.
- `./gradlew :shared:compileKotlinIosSimulatorArm64` compila (prova que `commonMain` continua limpo).
- Atualize a tabela de interfaces de plataforma em `docs/architecture.md` e, se o SDK recebe dados pessoais, `docs/privacy.md`.
