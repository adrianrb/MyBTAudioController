🇺🇸 [English](README.md) | 🇧🇷 **Português (Brasil)**

# PEI-P9001 Controller

Aplicativo Android nativo em Java para controlar a reprodução de mídia do
Android e inspecionar dispositivos Bluetooth, com foco nos fones **Peining
PEI-P9001**.

- Pacote: `com.peining.peip9001`
- Android 8.0+ (`minSdk 26`), `targetSdk 35`, `compileSdk 37`
- Versão atual: **1.0.1** (armazenada em [`version.txt`](version.txt))
- MAC alvo destacado nos resultados da busca: `41:42:FF:2E:10:54`

## Recursos

- **Controles de mídia** — anterior, reproduzir/pausar, próxima, volume − e
  volume +. O app envia eventos padrão de teclas de mídia do Android e ajusta o
  `STREAM_MUSIC`; esses controles funcionam depois que o Android conecta os
  fones como dispositivo de áudio.
- **Descoberta Bluetooth** — inicia ao mesmo tempo a busca Bluetooth clássica e
  a busca BLE, lista dispositivos já pareados, exibe tipo de rádio, estado de
  pareamento e intensidade do sinal, e destaca o MAC configurado do PEI-P9001.
- **Bluetooth clássico** — ao selecionar um dispositivo clássico não pareado, o
  app solicita o pareamento pelo Android; ao selecionar um dispositivo pareado,
  informa que os controles de mídia estão prontos. Um atalho abre as
  configurações de Bluetooth do sistema.
- **Inspetor GATT BLE** — conecta a um dispositivo BLE, lista serviços e
  características com propriedades, lê características legíveis, exibe valores
  brutos em hexadecimal e ativa notificações/indicações.
- **Battery Service padrão** — quando o dispositivo expõe o serviço padrão de
  bateria BLE (`0x180F` / `0x2A19`), o app lê e exibe a porcentagem da bateria.
- **Permissões conforme a versão do Android** — Android 8–11 solicita localização
  precisa para buscas BLE; Android 12+ solicita `BLUETOOTH_SCAN` e
  `BLUETOOTH_CONNECT`.

## Importante: status do protocolo BLE

O app **lê e monitora** características GATT, mas **não escreve valores de
características** e não afirma alterar configurações proprietárias do PEI-P9001.
Não há UUIDs ou payloads de comando proprietários do PEI-P9001 verificados. A
única escrita GATT feita pelo app é no descritor padrão Client Characteristic
Configuration (`0x2902`), usada para ativar notificações ou indicações.

Veja [docs/BLE_PROTOCOL.pt-BR.md](docs/BLE_PROTOCOL.pt-BR.md) para detalhes.

## Requisitos

- Dispositivo Android com Android 8.0 (API 26) ou superior e Bluetooth.
- Host Windows para compilar (ou qualquer host com JDK 17+ e Android SDK):
  - JDK 21 (`C:\Desenv\JDKs\jdk-21.0.7`) — verificado no host do projeto
  - Android SDK (`C:\Desenv\Android\Sdk`)
- O repositório inclui o Gradle wrapper (Gradle 9.9.4) e usa Android Gradle
  Plugin 9.5.3.

## Build

Na raiz do repositório no Windows:

```bat
set JAVA_HOME=C:\Desenv\JDKs\jdk-21.0.7
set PATH=%JAVA_HOME%\bin;%PATH%
gradlew.bat assembleDebug
```

No WSL ou Linux, com Gradle disponível:

```bash
./gradlew assembleDebug
```

O APK de debug é gerado em:

```text
build/outputs/apk/debug/PEIP9001Controller-debug.apk
```

`local.properties` é específico da máquina e ignorado pelo Git; ele contém
`sdk.dir=C:\\Desenv\\Android\\Sdk` no host do projeto. Se downloads de
dependências do Gradle falharem na validação de certificados no Windows,
defina:

```bat
set JAVA_TOOL_OPTIONS=-Djavax.net.ssl.trustStore=NONE -Djavax.net.ssl.trustStoreType=Windows-ROOT
```

Mais detalhes: [docs/BUILD.pt-BR.md](docs/BUILD.pt-BR.md).

## Testes

O repositório inclui testes unitários JVM (JUnit 4, Robolectric, Mockito) e
testes de instrumentação no dispositivo (AndroidX Test, Espresso, UIAutomator):

```bat
gradlew.bat testDebugUnitTest
gradlew.bat connectedDebugAndroidTest
```

`connectedDebugAndroidTest` requer um dispositivo Android conectado com a tela
desbloqueada. Os testes de dispositivo podem ligar o Bluetooth e alterar o
volume de mídia, salvando e restaurando o estado quando possível; testes que
dependem de Bluetooth são ignorados quando o aparelho não tem adaptador.

## Uso

1. Instale `PEIP9001Controller-debug.apk` em um celular Android 8.0+.
2. Pareie/conecte os fones pelas configurações de Bluetooth do Android para que
   o Android encaminhe o áudio para eles.
3. Use os botões de mídia para testar anterior, reproduzir/pausar, próxima e
   volume.
4. Conceda a permissão solicitada e toque em **Buscar Bluetooth**. A busca dura
   12 segundos e lista dispositivos pareados e descobertos.
5. Toque em um dispositivo clássico para solicitar pareamento ou confirmar que
   está pronto; toque em um dispositivo BLE para conectar e inspecionar os
   serviços GATT.
6. Use **Ler** ou **Ativar notificações** nas características compatíveis; toque
   em **Desconectar** para encerrar a conexão GATT.

Os textos da interface do app estão atualmente em português do Brasil
(`res/values/strings.xml`). Instruções completas:
[docs/USER_GUIDE.pt-BR.md](docs/USER_GUIDE.pt-BR.md).

## Versionamento

O arquivo [`version.txt`](version.txt) é a fonte única da verdade no formato
`X.Y.Z`. O Gradle valida o formato e deriva:

- `versionName` = `X.Y.Z`
- `versionCode` = `X*10000 + Y*100 + Z`

Convenção: após cada build bem-sucedido, incremente `Z` antes de fazer o commit
da próxima alteração. A tarefa Gradle abaixo atualiza o `version.txt`:

```bat
gradlew.bat bumpVersion
```

## Estrutura do projeto

```text
src/main/java/com/peining/peip9001/MainActivity.java   UI, controles de mídia, descoberta, GATT
src/main/AndroidManifest.xml                           permissões e declaração do app
src/test/java/com/peining/peip9001/                    testes unitários JUnit, Robolectric e Mockito
src/androidTest/java/com/peining/peip9001/             testes instrumentados AndroidX Test/Espresso
res/                                                   layouts, strings, cores, estilos, ícone
docs/                                                  documentação técnica bilíngue
version.txt                                            versão atual do app (X.Y.Z)
build.gradle                                           configuração Android + versionamento
```

## Documentação

Toda a documentação está disponível em inglês (padrão) e português do Brasil:

| English | Português (Brasil) |
| --- | --- |
| [Documentation index](docs/README.md) | [Índice da documentação](docs/README.pt-BR.md) |
| [Architecture](docs/ARCHITECTURE.md) | [Arquitetura](docs/ARCHITECTURE.pt-BR.md) |
| [Build and environment](docs/BUILD.md) | [Build e ambiente](docs/BUILD.pt-BR.md) |
| [User guide](docs/USER_GUIDE.md) | [Guia do usuário](docs/USER_GUIDE.pt-BR.md) |
| [BLE protocol status](docs/BLE_PROTOCOL.md) | [Status do protocolo BLE](docs/BLE_PROTOCOL.pt-BR.md) |
| [Release process](docs/RELEASE_PROCESS.md) | [Processo de release](docs/RELEASE_PROCESS.pt-BR.md) |
| [Release 1.0.1 notes](RELEASE_1.0.1.md) | [Notas da versão 1.0.1](RELEASE_1.0.1.pt-BR.md) |
| [Release 1.0.0 notes](RELEASE_1.0.0.md) | [Notas da versão 1.0.0](RELEASE_1.0.0.pt-BR.md) |

## Licença

Nenhum arquivo de licença está incluído neste repositório no momento. Todos os
direitos são reservados ao proprietário do repositório, salvo se uma licença
for adicionada posteriormente.
