# REAL CITY DIAGNOSTICS

Aplicativo Android nativo para análise local de imagens e diagnóstico do dispositivo.

## O que existe nesta primeira versão
- Interface escura adaptada para celular.
- Seleção de imagens usando o seletor oficial do Android.
- Pré-visualização e leitura da resolução da imagem.
- Diagnóstico de versão Android, arquitetura, núcleos e memória.
- Processamento local: imagens não são enviadas para servidores.

## Limites desta versão
O app não captura a tela de outros aplicativos, não cria janelas flutuantes, não lê memória de jogos, não identifica jogadores e não automatiza controles ou mira. A arquitetura pode receber módulos legítimos de análise de mídia e diagnóstico em versões futuras.

## Compilar
Requer JDK 17 e Android SDK 35. Abra o projeto no Android Studio ou execute:

```bash
gradle assembleDebug
```

O APK de depuração será gerado em `app/build/outputs/apk/debug/app-debug.apk`.


Build automatizado configurado pelo GitHub Actions.
