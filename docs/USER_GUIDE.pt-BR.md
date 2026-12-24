🇺🇸 [English](USER_GUIDE.md) | 🇧🇷 **Português (Brasil)**

# Guia do usuário

## Requisitos

- Celular Android com Android 8.0 (API 26) ou superior.
- Suporte a Bluetooth (clássico e/ou BLE).
- Fones PEI-P9001, ou qualquer dispositivo Bluetooth que você queira buscar ou
  inspecionar.

## Instalação

Gere o APK conforme descrito em [BUILD.pt-BR.md](BUILD.pt-BR.md) e instale:

```bat
adb install -r build\outputs\apk\debug\PEIP9001Controller-debug.apk
```

A interface atual do app está em português do Brasil. Os nomes dos botões
abaixo aparecem como na tela.

## Conectar os fones para áudio

Pareie e conecte os fones pelas configurações de Bluetooth do Android. O
Android precisa conectá-los como dispositivo de áudio para que os controles de
mídia afetem a reprodução. O botão **Configurações de Bluetooth** do app abre a
tela de Bluetooth do sistema.

Os controles de mídia não dependem de conexão BLE GATT:

- **Anterior** envia `KEYCODE_MEDIA_PREVIOUS`.
- **Reproduzir / pausar** envia `KEYCODE_MEDIA_PLAY_PAUSE`.
- **Próxima** envia `KEYCODE_MEDIA_NEXT`.
- **Volume −** e **Volume +** ajustam o volume `STREAM_MUSIC` do Android.

## Permissões

Toque em **Buscar Bluetooth** e conceda a permissão solicitada:

- **Android 8–11:** localização precisa (`ACCESS_FINE_LOCATION`) é exigida pelo
  Android para busca BLE.
- **Android 12+:** Bluetooth Scan e Connect (`BLUETOOTH_SCAN`,
  `BLUETOOTH_CONNECT`).

Se a permissão for negada, a linha de status informa que a permissão é
necessária. Toque novamente no botão de busca para solicitá-la.

## Buscando dispositivos

1. Toque em **Buscar Bluetooth**. Se o Bluetooth estiver desligado, o Android
   pede para ativá-lo.
2. O app executa a busca Bluetooth clássica e a busca BLE juntas por até
   12 segundos. Toque em **Parar busca** para encerrar antes.
3. Dispositivos já pareados são listados imediatamente. Dispositivos descobertos
   exibem nome (ou "Dispositivo sem nome"), endereço MAC, tipo de rádio, estado
   de pareamento e RSSI quando disponível.
4. O MAC alvo configurado `41:42:FF:2E:10:54` é destacado com o prefixo
   "Fone PEI-P9001 —" e colocado no topo da lista.
5. Ao terminar a busca, a linha de status mostra quantos dispositivos foram
   encontrados.

## Ações por dispositivo

- **Dispositivo clássico não pareado:** ao tocar, o app solicita o pareamento
  pelo Android. Confirme no diálogo do Android. Se a solicitação não puder ser
  iniciada, use as configurações de Bluetooth do sistema.
- **Dispositivo clássico pareado:** ao tocar, o app informa que o dispositivo
  está pareado e os controles de mídia estão prontos.
- **Dispositivo BLE:** ao tocar, o app para a busca e conecta com transporte
  BLE. O rótulo de conexão mostra **Conectando…**, depois **Conectado;
  consultando serviços…** e então **Conectado**.

## Inspetor GATT

Após conectar a um dispositivo BLE, o app lista todos os serviços e
características. Cada característica mostra seu UUID e propriedades (por exemplo
`READ`, `NOTIFY`, `INDICATE`).

- **Ler** lê uma característica legível e exibe o valor em bytes hexadecimais
  maiúsculos.
- **Ativar notificações** ativa notificações ou indicações escrevendo o
  descritor CCCD padrão quando a característica suporta. Valores recebidos
  atualizam o valor exibido automaticamente.
- Quando o dispositivo expõe o Battery Service padrão, a linha de bateria mostra
  **Bateria BLE: NN%**; caso contrário, informa que o serviço padrão não está
  disponível.
- **Desconectar** encerra a conexão GATT e limpa a lista de serviços.

## Limitações

- O app não escreve valores de características e não altera configurações
  proprietárias dos fones PEI-P9001.
- Nenhum UUID ou payload de comando proprietário do PEI-P9001 verificado está
  implementado.
- A busca Bluetooth clássica e a busca BLE são operações de rádio; os resultados
  dependem do anúncio do dispositivo e da pilha Bluetooth do Android.
- O app não persiste dispositivos nem configurações entre execuções.
- Nenhum dado de uso sai do dispositivo; o app não tem permissão de rede.
