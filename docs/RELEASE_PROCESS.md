🇺🇸 **English** | 🇧🇷 [Português (Brasil)](RELEASE_PROCESS.pt-BR.md)

# Release process

## Versioning rules

- `version.txt` at the repository root stores the version as `X.Y.Z` (SemVer).
- It is the single source of truth: Gradle derives `versionName = X.Y.Z` and
  `versionCode = X*10000 + Y*100 + Z`.
- Convention for delivered builds: after every successful build, increment the
  patch number (`Z`) before committing the next delivered change. Use:

  ```bat
  gradlew.bat bumpVersion
  ```

- The initial release of this project is `1.0.0`.

## Release checklist

1. Update the feature/fix changes in both release note files:
   - `RELEASE_X.Y.Z.md` (English, default)
   - `RELEASE_X.Y.Z.pt-BR.md` (Brazilian Portuguese)
2. Keep both versions of every document under `docs/` updated:
   `NAME.md` and `NAME.pt-BR.md`, plus `README.md` and `README.pt-BR.md`.
3. Confirm `version.txt` contains the release version. Remember the convention
   to increment `Z` after a successful build for the next delivered build.
4. Build and test successfully:

   ```bat
   set JAVA_HOME=C:\Desenv\JDKs\jdk-21.0.7
   set PATH=%JAVA_HOME%\bin;%PATH%
   gradlew.bat assembleDebug lintDebug testDebugUnitTest connectedDebugAndroidTest
   ```

   (`connectedDebugAndroidTest` requires a connected, unlocked Android device.)

5. Confirm the generated APK metadata (version name and code):

   ```text
   build/outputs/apk/debug/PEIP9001Controller-debug.apk
   build/outputs/apk/debug/output-metadata.json
   ```

6. Commit and push with the Windows Git client, which uses the Windows
   credential helper:

   ```bat
   C:\Desenv\git\cmd\git.exe add -A
   C:\Desenv\git\cmd\git.exe commit -m "Release X.Y.Z"
   C:\Desenv\git\cmd\git.exe tag vX.Y.Z
   C:\Desenv\git\cmd\git.exe push origin HEAD --tags
   ```

7. Publish a GitHub Release for tag `vX.Y.Z` using both language notes
   (English followed by Portuguese), and attach the APK. Include its SHA-256
   hash.

## GitHub release body

The release body is composed from `RELEASE_X.Y.Z.md` and
`RELEASE_X.Y.Z.pt-BR.md`. Keep the tag as `vX.Y.Z` and the title as
`PEI-P9001 Controller X.Y.Z`.

## Current release

- **v1.0.1** — unit and instrumentation test suites.
  - English: [`RELEASE_1.0.1.md`](../RELEASE_1.0.1.md)
  - Português: [`RELEASE_1.0.1.pt-BR.md`](../RELEASE_1.0.1.pt-BR.md)
- **v1.0.0** — initial release.
  - English: [`RELEASE_1.0.0.md`](../RELEASE_1.0.0.md)
  - Português: [`RELEASE_1.0.0.pt-BR.md`](../RELEASE_1.0.0.pt-BR.md)
