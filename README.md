# ADM — YOUR LIFE. YOUR QUEST.

Aplicativo Android nativo (Kotlin + Jetpack Compose + Room SQLite + WorkManager + IA Híbrida + Voz STT/TTS) desenvolvido pela **ADM Labs** com **atualização automática OTA integrada ao GitHub Releases**.

## Recursos Principais
- **Interface Dark-Fantasy + Pixel Art:** 20 telas completas (Splash, Login, Lobby, Quests, Calendário, Inventário, Loja, Assistente ADM, Estatísticas, Configurações, Chat com ADM, Notificações, Detalhes/Criar Quest, Modo Foco/Boss Fight, Personagem, Campanhas, Recompensas Reais, Battle Pass e Central de Integrações).
- **Motor ADM IA & Voz PT-BR:** Reconhecimento de voz nativo (`RecognizerIntent`), resposta falada (`TextToSpeech`), motor local inteligente offline + suporte opcional a Gemini API.
- **Auto-Updater OTA via GitHub Releases:** O app consulta `api.github.com/repos/Lucasmoney/adm-app/releases/latest` automaticamente ao abrir e em `Configurações -> Atualizações via GitHub`, baixa o APK com barra de progresso e abre o instalador nativo Android via `FileProvider`.

## Publicar Nova Versão (dispara atualização automática no celular)
```powershell
.\scripts\publish-release.ps1 -Version "1.0.3" -Notes "Descrição das melhorias"
```
