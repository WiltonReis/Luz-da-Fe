# Luz da Fé — mobile (protótipo visual)

App Kotlin Multiplatform + Compose Multiplatform (`shared` + `androidApp`, ADR-001/002).

> **Status: protótipo navegável com dados de exemplo.** Assinatura e anúncios são simulados
> (pacote `br.com.fatcatstudio.luzdafe.prototype`). O login com Google é real.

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
| Compartilhar a Palavra do Dia como imagem (card 1080×1350 + legenda com link) | real |
| Trechos bíblicos | texto real da Bíblia Livre (CC BY 4.0), com atribuição |
| Orações e reflexões | textos de exemplo |
| Palavra do Dia e orações | dados de exemplo, em memória |
| Favoritos, playlists, preferências (onboarding, lembrete) | **gravados no aparelho** (Room 3) |
| Primeira abertura (onboarding com escolha do lembrete) | real |
| Login com Google, sessão e exclusão de conta | real (Credential Manager + backend); exige configurar `docs/google-login-setup.md` |
| Assinatura e verificação da compra | simuladas (`PrototypeServices.kt`) |
| Anúncios | banner = placeholder visual; vídeo intersticial = simulação em tela cheia ao sair de uma oração, a cada 5 (mín. 3 min, nunca nas primeiras 24 h após instalar); vídeo premiado = simulação para abrir dias com mais de 7 dias (uma visita por anúncio); tudo só no plano gratuito |
| Lembrete diário | real: notificação local no horário escolhido (WorkManager); pede a permissão de notificação no Android 13+ |
| Narração das orações | player simulado em cada oração; Premium direto, gratuito com anúncio premiado simulado |
| Palavra do Dia narrada (botão central da barra) | só a interface: player com reprodução **simulada** (sem áudio), liberado para Premium. A narração por IA real segue o ADR-010 |

## Provisório

- DI manual (`AppContainer`) — decisão D-013: sem biblioteca enquanto o grafo couber nessa classe.

## Testar o lembrete sem esperar o dia seguinte

Escolha "Outro horário" no Perfil, marque 2–3 minutos à frente e aguarde. O WorkManager não roda o trabalho antes da hora, nem com `adb shell cmd jobscheduler run -f`.
