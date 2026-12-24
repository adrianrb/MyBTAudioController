🇺🇸 [English](README.md) | 🇧🇷 **Português (Brasil)**

# PEI-P9001 Controller — Documentação

Documentação técnica do aplicativo Android PEI-P9001 Controller. O inglês é o
idioma padrão; todo documento possui uma versão em português do Brasil.

| Documento | English | Português (Brasil) |
| --- | --- | --- |
| Visão geral do projeto | [README.md](../README.md) | [README.pt-BR.md](../README.pt-BR.md) |
| Arquitetura | [ARCHITECTURE.md](ARCHITECTURE.md) | [ARCHITECTURE.pt-BR.md](ARCHITECTURE.pt-BR.md) |
| Build e ambiente | [BUILD.md](BUILD.md) | [BUILD.pt-BR.md](BUILD.pt-BR.md) |
| Guia do usuário | [USER_GUIDE.md](USER_GUIDE.md) | [USER_GUIDE.pt-BR.md](USER_GUIDE.pt-BR.md) |
| Status do protocolo BLE | [BLE_PROTOCOL.md](BLE_PROTOCOL.md) | [BLE_PROTOCOL.pt-BR.md](BLE_PROTOCOL.pt-BR.md) |
| Processo de release | [RELEASE_PROCESS.md](RELEASE_PROCESS.md) | [RELEASE_PROCESS.pt-BR.md](RELEASE_PROCESS.pt-BR.md) |
| Notas da versão 1.0.1 | [RELEASE_1.0.1.md](../RELEASE_1.0.1.md) | [RELEASE_1.0.1.pt-BR.md](../RELEASE_1.0.1.pt-BR.md) |
| Notas da versão 1.0.0 | [RELEASE_1.0.0.md](../RELEASE_1.0.0.md) | [RELEASE_1.0.0.pt-BR.md](../RELEASE_1.0.0.pt-BR.md) |

## Fatos rápidos

- App: **PEI-P9001 Controller** (`com.peining.peip9001`)
- Plataforma: Android 8.0+ (`minSdk 26`), `targetSdk 35`, `compileSdk 37`
- Linguagem: Java com compatibilidade de código 17, módulo único, activity única
- Build: Gradle wrapper 9.9.4, Android Gradle Plugin 9.5.3
- Saída: `build/outputs/apk/debug/PEIP9001Controller-debug.apk`
- Fonte única da versão: [`version.txt`](../version.txt) — atualmente `1.0.1`
- MAC do dispositivo alvo destacado nos resultados: `41:42:FF:2E:10:54`
- Sem dependências de runtime de terceiros; usa apenas APIs da plataforma Android
- Dependências apenas de teste: JUnit 4, Robolectric, Mockito, AndroidX Test,
  Espresso, UIAutomator
- Verificação: `assembleDebug`, `lintDebug`, `testDebugUnitTest` (85 testes) e
  `connectedDebugAndroidTest` (9 testes em dispositivo Android desbloqueado)
