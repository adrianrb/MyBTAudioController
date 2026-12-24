🇺🇸 [English](BUILD.md) | 🇧🇷 **Português (Brasil)**

# Build e ambiente

## Ferramentas

| Ferramenta | Versão / caminho |
| --- | --- |
| Android Gradle Plugin | 9.5.3 |
| Gradle wrapper | 9.9.4 |
| Código Java (source/target) | Java 17 |
| compileSdk / targetSdk / minSdk | 37 / 35 / 26 |
| JDK verificado no host do projeto | `C:\Desenv\JDKs\jdk-21.0.7` |
| Android SDK no host do projeto | `C:\Desenv\Android\Sdk` |
| Raiz do JDK no Windows | `JAVA_HOME=C:\Desenv\JDKs\jdk-21.0.7` |

O AGP instala o Android SDK Platform 37 automaticamente quando a licença do SDK
é aceita, como configurado no host do projeto.

## Configurar o host Windows

No `cmd.exe`, a partir da raiz do repositório:

```bat
cd /d C:\Desenv\_Projetos\Java\MyBTAudioController
set JAVA_HOME=C:\Desenv\JDKs\jdk-21.0.7
set PATH=%JAVA_HOME%\bin;%PATH%
```

Se o SDK não for detectado, crie `local.properties` (ignorado pelo Git):

```properties
sdk.dir=C\:\\Desenv\\Android\\Sdk
```

Se os downloads de dependências do Gradle falharem na validação de certificados,
use o repositório de certificados do Windows:

```bat
set JAVA_TOOL_OPTIONS=-Djavax.net.ssl.trustStore=NONE -Djavax.net.ssl.trustStoreType=Windows-ROOT
```

## Comandos de build

```bat
gradlew.bat assembleDebug
gradlew.bat lintDebug
```

No WSL/Linux com ferramentas Gradle disponíveis:

```bash
./gradlew assembleDebug
./gradlew lintDebug
```

Saída do build:

```text
build/outputs/apk/debug/PEIP9001Controller-debug.apk
```

`build/` é ignorado pelo Git. Atualmente não há fontes de testes unitários; o
comando padrão de teste existe, mas não tem nada para executar:

```bat
gradlew.bat testDebugUnitTest
```

## Controle de versão

O `version.txt` na raiz do repositório é a fonte única da verdade no formato
`X.Y.Z` (SemVer). O `build.gradle`:

1. Lê e remove espaços do `version.txt`.
2. Falha o build se o conteúdo não seguir `\d+\.\d+\.\d+`.
3. Define `versionName` com o conteúdo do arquivo.
4. Define `versionCode` como `X*10000 + Y*100 + Z`.

Após um build bem-sucedido, incremente o número de patch (`Z`) antes de fazer o
commit da próxima entrega. A tarefa `bumpVersion` atualiza o `version.txt`:

```bat
gradlew.bat bumpVersion
```

## Configuração principal do Gradle

- `sourceSets.main` mapeia `src/main/java`, `res/` da raiz e
  `src/main/AndroidManifest.xml`.
- `compileOptions` define compatibilidade Java 17.
- Nenhuma dependência de terceiros é declarada.

## Instalar em um dispositivo

Com o Android platform-tools disponível:

```bat
adb install -r build\outputs\apk\debug\PEIP9001Controller-debug.apk
```

O APK de debug é assinado com a chave de debug local, não com uma chave de
release.
