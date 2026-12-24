🇺🇸 [English](ARCHITECTURE.md) | 🇧🇷 **Português (Brasil)**

# Arquitetura

O PEI-P9001 Controller é um aplicativo Android de módulo único e activity única
escrito em Java. Ele depende apenas de APIs da plataforma Android; o
`build.gradle` não declara bibliotecas de terceiros.

## Estrutura do código

```text
src/main/java/com/peining/peip9001/MainActivity.java
    Activity Android, interface, permissões, teclas de mídia, descoberta, GATT
src/main/AndroidManifest.xml
    Features, permissões, application e activity inicial
res/layout/activity_main.xml
    Interface de tela única baseada em ScrollView
res/values/strings.xml
    Textos exibidos ao usuário (atualmente em português do Brasil)
res/values/plurals.xml
    Mensagem plural "dispositivos encontrados"
res/values/colors.xml, res/values/styles.xml
    Cores e tema Material Light da plataforma
res/drawable/ic_headphones.xml
    Ícone vetorial do app/launcher
```

O `build.gradle` mapeia intencionalmente `src/main/java` para Java, `res/` na
raiz do repositório para recursos e `src/main/AndroidManifest.xml` para o
manifesto.

## Responsabilidades da MainActivity

A `MainActivity` estende `android.app.Activity` da plataforma e concentra quase
todo o comportamento do app:

1. **Configuração da interface** — vincula botões, texto de status, texto de
   conexão, texto de bateria, lista de dispositivos e lista GATT a partir de
   `res/layout/activity_main.xml`.
2. **Inicialização Bluetooth** — obtém o `BluetoothAdapter` pelo
   `BluetoothManager`; desabilita a busca se o aparelho não tiver Bluetooth.
3. **Permissões** — solicita as permissões de runtime conforme a versão do
   Android:
   - Android 8–11 (API 26–30): `ACCESS_FINE_LOCATION` para busca BLE.
   - Android 12+ (API 31+): `BLUETOOTH_SCAN` (declarada com
     `neverForLocation`) e `BLUETOOTH_CONNECT`.
   As permissões legadas `BLUETOOTH` e `BLUETOOTH_ADMIN` são declaradas com
   `maxSdkVersion="30"`.
4. **Controles de mídia** — chama `AudioManager.adjustStreamVolume` para volume
   e `AudioManager.dispatchMediaKeyEvent` para anterior, reproduzir/pausar e
   próxima. Essas ações não dependem de conexão GATT.
5. **Descoberta** — combina a busca Bluetooth clássica
   (`BluetoothAdapter.startDiscovery`) com a busca BLE
   (`BluetoothLeScanner.startScan`), agrupa resultados por endereço MAC em um
   `LinkedHashMap`, inclui dispositivos pareados e para automaticamente após
   12 segundos. Um `BroadcastReceiver` escuta `ACTION_FOUND` e
   `ACTION_DISCOVERY_FINISHED`; resultados BLE chegam pelo `ScanCallback`.
6. **Renderização da lista** — cria um botão por dispositivo com nome, MAC, tipo
   de rádio, estado de pareamento e RSSI, quando disponível. O MAC alvo
   configurado (`41:42:FF:2E:10:54`) recebe um nome com prefixo e é inserido no
   topo.
7. **Seleção de dispositivo** — dispositivos BLE conectam via
   `BluetoothDevice.connectGatt` com `TRANSPORT_LE`; dispositivos clássicos não
   pareados chamam `createBond()`; dispositivos clássicos pareados exibem uma
   mensagem de pronto. O botão de configurações abre
   `Settings.ACTION_BLUETOOTH_SETTINGS`.
8. **Inspeção GATT** — após descobrir serviços, lista cada serviço e
   característica com UUID e propriedades. Características legíveis recebem um
   botão **Ler**; características com notify/indicate recebem um botão **Ativar
   notificações** que escreve o CCCD padrão (`0x2902`). Valores são exibidos em
   hexadecimal maiúsculo. O nível do Battery Service padrão (`0x180F`, `0x2A19`)
   atualiza o texto de bateria em porcentagem.
9. **Limpeza do ciclo de vida** — ao destruir a activity, cancela callbacks,
   para buscas, desregistra o receiver e fecha a conexão GATT.

## Comportamento do callback GATT

O `BluetoothGattCallback` trata tanto os callbacks legados quanto as sobrecargas
do Android 13+:

- Mudanças de estado da conexão atualizam o rótulo e fecham o GATT em erro ou
  desconexão.
- O sucesso na descoberta de serviços renderiza os serviços e solicita a
  bateria.
- Leituras e notificações de características atualizam o rótulo de valor
  correspondente.
- Escritas de descritor informam sucesso ou código de erro na linha de status.

O app nunca escreve valores de características. Veja
[BLE_PROTOCOL.pt-BR.md](BLE_PROTOCOL.pt-BR.md).

## Threads

Callbacks de Bluetooth e GATT chegam em threads de binder e publicam atualizações
de interface com `runOnUiThread`. Um `Handler` no looper principal agenda o
término da busca após 12 segundos. Não há serviço em segundo plano, worker ou
camada de persistência.

## Notas de compatibilidade

- Android 13+ (`TIRAMISU`) usa as novas sobrecargas de callback com valor de
  característica e o código de retorno de `writeDescriptor`; versões anteriores
  usam os caminhos antigos com array de bytes.
- `registerReceiver` usa `Context.RECEIVER_NOT_EXPORTED` no Android 13+.
- `getParcelableExtra` usa a sobrecarga tipada no Android 13+.
- O app não possui testes unitários nem de instrumentação. As únicas
  verificações automatizadas são o build Gradle e o lint Android.
