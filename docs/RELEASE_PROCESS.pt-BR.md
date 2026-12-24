🇺🇸 [English](RELEASE_PROCESS.md) | 🇧🇷 **Português (Brasil)**

# Processo de release

## Regras de versionamento

- O `version.txt` na raiz do repositório armazena a versão no formato `X.Y.Z`
  (SemVer).
- Ele é a fonte única da verdade: o Gradle deriva `versionName = X.Y.Z` e
  `versionCode = X*10000 + Y*100 + Z`.
- Convenção para builds entregues: após cada build bem-sucedido, incremente o
  número de patch (`Z`) antes de fazer o commit da próxima entrega. Use:

  ```bat
  gradlew.bat bumpVersion
  ```

- A versão inicial deste projeto é `1.0.0`.

## Checklist de release

1. Atualize as mudanças de recursos/correções nos dois arquivos de notas:
   - `RELEASE_X.Y.Z.md` (inglês, padrão)
   - `RELEASE_X.Y.Z.pt-BR.md` (português do Brasil)
2. Mantenha as duas versões de todo documento em `docs/` atualizadas:
   `NOME.md` e `NOME.pt-BR.md`, além de `README.md` e `README.pt-BR.md`.
3. Confirme que o `version.txt` contém a versão da release. Lembre-se da
   convenção de incrementar `Z` após um build bem-sucedido para a próxima
   entrega.
4. Gere o build e os testes com sucesso:

   ```bat
   set JAVA_HOME=C:\Desenv\JDKs\jdk-21.0.7
   set PATH=%JAVA_HOME%\bin;%PATH%
   gradlew.bat assembleDebug lintDebug testDebugUnitTest connectedDebugAndroidTest
   ```

   (`connectedDebugAndroidTest` requer um dispositivo Android conectado e
   desbloqueado.)

5. Confirme os metadados do APK gerado (nome e código da versão):

   ```text
   build/outputs/apk/debug/PEIP9001Controller-debug.apk
   build/outputs/apk/debug/output-metadata.json
   ```

6. Faça commit e push com o Git do Windows, que usa o credential helper do
   Windows:

   ```bat
   C:\Desenv\git\cmd\git.exe add -A
   C:\Desenv\git\cmd\git.exe commit -m "Release X.Y.Z"
   C:\Desenv\git\cmd\git.exe tag vX.Y.Z
   C:\Desenv\git\cmd\git.exe push origin HEAD --tags
   ```

7. Publique um GitHub Release para a tag `vX.Y.Z` usando as notas nos dois
   idiomas (inglês seguido de português) e anexe o APK. Inclua o hash SHA-256.

## Corpo do GitHub release

O corpo do release é composto por `RELEASE_X.Y.Z.md` e
`RELEASE_X.Y.Z.pt-BR.md`. Mantenha a tag como `vX.Y.Z` e o título como
`PEI-P9001 Controller X.Y.Z`.

## Release atual

- **v1.0.1** — suítes de testes unitários e de instrumentação.
  - English: [`RELEASE_1.0.1.md`](../RELEASE_1.0.1.md)
  - Português: [`RELEASE_1.0.1.pt-BR.md`](../RELEASE_1.0.1.pt-BR.md)
- **v1.0.0** — versão inicial.
  - English: [`RELEASE_1.0.0.md`](../RELEASE_1.0.0.md)
  - Português: [`RELEASE_1.0.0.pt-BR.md`](../RELEASE_1.0.0.pt-BR.md)
