# Mobile — protótipo visual

App Kotlin Multiplatform + Compose Multiplatform (`shared` + `androidApp`, ADR-001/002).

> **Status: protótipo navegável com dados de exemplo.** Login, assinatura e anúncios são simulados
> (pacote `com.palavradodia.prototype`). Nenhuma chamada a Google, Play ou backend.

## Abrir no Android Studio

1. **File › Open** → selecione a pasta `mobile/` (não a raiz do repositório).
2. Aguarde o Gradle sync. O Gradle JDK pode ser o JBR embutido do Android Studio (JDK 25).
3. Selecione a configuração **androidApp** e um emulador/dispositivo → **Run ▶**.

## Comandos

```bash
./gradlew :androidApp:assembleDebug              # APK debug
./gradlew :shared:testAndroidHostTest            # testes do código comum (JVM)
./gradlew :shared:compileKotlinIosSimulatorArm64 # guarda: commonMain sem APIs Android/JVM
```

## O que é real e o que é simulado

| Item | Situação |
|---|---|
| Telas, navegação, tema claro/escuro | real |
| Compartilhamento (Sharesheet Android + texto com convite e link da Play) | real |
| Trechos bíblicos | texto real da Bíblia Livre (CC BY 4.0), com atribuição |
| Orações e reflexões | textos de exemplo |
| Palavra do Dia, favoritos | em memória (somem ao fechar o app) |
| Login Google, assinatura, verificação no backend | simulados (`PrototypeServices.kt`) |
| Anúncios | banner = placeholder visual; vídeo intersticial = simulação em tela cheia ao sair de uma oração, a cada 5 (mín. 3 min, nunca nas primeiras 24 h após instalar); vídeo premiado = simulação para abrir dias com mais de 7 dias (uma visita por anúncio); tudo só no plano gratuito |
| Lembrete diário | só a preferência; nenhuma notificação é agendada |
| Narração das orações | player simulado em cada oração; Premium direto, gratuito com anúncio premiado simulado |
| Palavra do Dia narrada (botão central da barra) | só a interface: player com reprodução **simulada** (sem áudio), liberado para Premium. A narração por IA real segue o ADR-010 |

## Provisório

- `applicationId = com.palavradodia.prototype` e pacote `com.palavradodia` até D-001.
- DI manual (`AppContainer`) até D-013.
- Sem banco local (Room) até D-013.
