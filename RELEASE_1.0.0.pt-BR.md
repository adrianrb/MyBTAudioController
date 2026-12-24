🇺🇸 [English](RELEASE_1.0.0.md) | 🇧🇷 **Português (Brasil)**

# PEI-P9001 Controller 1.0.0

**Tag:** `v1.0.0`  
**Data:** 24/12/2026  
**Plataforma:** Android 8.0+ (API 26+, `minSdk 26`, `targetSdk 35`)  
**Build:** APK de debug

Versão inicial: um app Android nativo em Java para controlar os fones Peining
PEI-P9001, com controles de mídia do Android, descoberta clássica/BLE e um
inspetor GATT somente leitura.

## Destaques

- **Controles de mídia** — anterior, reproduzir/pausar, próxima, volume − e
  volume + usando teclas de mídia padrão do Android e o volume `STREAM_MUSIC`.
- **Descoberta clássica + BLE** — busca simultânea de 12 segundos, dispositivos
  pareados listados imediatamente, tipo de rádio, estado de pareamento e RSSI.
- **Dispositivo alvo** — destaca o MAC configurado do PEI-P9001
  `41:42:FF:2E:10:54` no topo da lista.
- **Fluxo clássico de pareamento/pronto** — solicita pareamento para
  dispositivos clássicos não pareados, confirma quando um dispositivo pareado
  está pronto para os controles de mídia e abre as configurações de Bluetooth do
  sistema.
- **Inspetor GATT BLE** — serviços e características com UUID e propriedades,
  valores legíveis em hexadecimal, ativação de notificações/indicações pelo CCCD
  padrão (`0x2902`) e controles de conexão/desconexão.
- **Battery Service padrão** — lê e exibe a porcentagem da bateria quando o
  dispositivo expõe `0x180F` / `0x2A19`.
- **Permissões conforme o Android** — localização precisa no Android 8–11;
  Bluetooth Scan e Connect no Android 12+.
- **Documentação bilíngue** — README, documentação técnica e notas da versão
  em inglês (padrão) e português do Brasil.

## Requisitos

- Android 8.0 (API 26) ou superior com Bluetooth.
- Para os controles de áudio, os fones precisam estar pareados/conectados como
  dispositivo de áudio do Android.

## Instalação

Baixe `PEIP9001Controller-debug.apk` nos arquivos da release e instale no
celular (permita a instalação da origem usada para transferir o arquivo), ou
compile localmente com `gradlew.bat assembleDebug`.

```bat
adb install -r PEIP9001Controller-debug.apk
```

## Arquivos

- `PEIP9001Controller-debug.apk`
- SHA-256: `f36905aa1e99631a162af43a4745eb5aab5110a04a4990eb2fdc3fdafbbd52aa`

## Versão

- `version.txt`: `1.0.0`
- `versionName`: `1.0.0`
- `versionCode`: `10000`

## Limitações conhecidas

- O BLE é somente leitura/notificação. O app não escreve valores de
  características nem implementa comandos proprietários do PEI-P9001; não há
  UUIDs ou payloads proprietários verificados disponíveis.
- Os textos da interface do app estão atualmente em português do Brasil.
- O APK de debug é assinado com a chave de debug local e não é um build assinado
  para release.
- Não há testes unitários nem de instrumentação; a verificação é `assembleDebug`
  e `lintDebug`.
- Nenhum arquivo de licença está incluído no repositório.

## Documentação

- [README (English)](README.md) / [README (Português)](README.pt-BR.md)
- [Architecture](docs/ARCHITECTURE.md) / [Arquitetura](docs/ARCHITECTURE.pt-BR.md)
- [Build](docs/BUILD.md) / [Build](docs/BUILD.pt-BR.md)
- [User guide](docs/USER_GUIDE.md) / [Guia do usuário](docs/USER_GUIDE.pt-BR.md)
- [BLE protocol status](docs/BLE_PROTOCOL.md) / [Status do protocolo BLE](docs/BLE_PROTOCOL.pt-BR.md)
- [Release process](docs/RELEASE_PROCESS.md) / [Processo de release](docs/RELEASE_PROCESS.pt-BR.md)
