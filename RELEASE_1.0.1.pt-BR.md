🇺🇸 [English](RELEASE_1.0.1.md) | 🇧🇷 **Português (Brasil)**

# PEI-P9001 Controller 1.0.1

**Tag:** `v1.0.1`  
**Data:** 2026-12-24  
**Plataforma:** Android 8.0+ (API 26+, `minSdk 26`, `targetSdk 35`)  
**Build:** APK de debug

Versão de cobertura de testes: adiciona testes unitários JVM e testes de
instrumentação no dispositivo para o PEI-P9001 Controller sem alterar o
comportamento em execução.

## Destaques

- **85 testes unitários JVM** (`gradlew.bat testDebugUnitTest`):
  - Testes JUnit puros para seleção de permissões no Android 8–11 vs Android
    12+, nomes/fallback de propriedades GATT e formatação de bytes em
    hexadecimal.
  - 75 testes Robolectric + Mockito cobrindo a interface padrão da
    `MainActivity`, controles de mídia e volume, permissões e estados de
    Bluetooth, fluxos de busca clássica/BLE, mesclagem/renderização de
    dispositivos, destaque do MAC alvo, pareamento/conexão GATT, serviços e
    características GATT, leituras, notificações/CCCD, Battery Service,
    desconexão, intent de configurações de Bluetooth e limpeza do ciclo de vida.
- **9 testes de instrumentação** (`gradlew.bat connectedDebugAndroidTest`) em
  dispositivo físico Android 14:
  - Interface padrão, botões de mídia, ajuste de volume com restauração,
    desconectar, intent de configurações de Bluetooth, tratamento de resultados
    de permissão/atividade, recriação da activity e início/parada de busca
    Bluetooth real com restauração de estado.
- **Ferramentas de teste** adicionadas em `build.gradle`: JUnit 4, Robolectric,
  Mockito, AndroidX Test, Espresso e UIAutomator. Nenhuma dependência de runtime
  de terceiros foi adicionada.
- **Auxiliares testáveis**: a `MainActivity` expõe auxiliares estáticos
  package-private para seleção de permissões, nomes de propriedades GATT e
  formatação hexadecimal.
- **Documentação** atualizada em inglês e português do Brasil, incluindo
  comandos de build/teste e a URL renomeada do repositório
  (`https://github.com/adrianrb/MyBTAudioController.git`).

## Verificação

```bat
gradlew.bat assembleDebug lintDebug testDebugUnitTest connectedDebugAndroidTest
```

Todas as verificações passaram: 85/85 testes unitários e 9/9 testes de
instrumentação.

## Arquivos

- `PEIP9001Controller-debug.apk`
- SHA-256: `cd3709010dbf9761674068d51f85d403ee1e22c46cbcc6cbd28992256816f3be`

## Versão

- `version.txt`: `1.0.1`
- `versionName`: `1.0.1`
- `versionCode`: `10001`

## Limitações conhecidas

- O BLE é somente leitura/notificação; o app não escreve valores de
  características nem implementa comandos proprietários do PEI-P9001.
- Os textos da interface estão em português do Brasil.
- O APK de debug é assinado com a chave de debug local.
- Testes de instrumentação exigem um dispositivo Android conectado com a tela
  desbloqueada; verificações dependentes de Bluetooth exigem um adaptador
  Bluetooth.
- Nenhum arquivo de licença está incluído no repositório.

## Documentação

- [README (English)](README.md) / [README (Português)](README.pt-BR.md)
- [Build](docs/BUILD.md) / [Build](docs/BUILD.pt-BR.md)
- [Architecture](docs/ARCHITECTURE.md) / [Arquitetura](docs/ARCHITECTURE.pt-BR.md)
