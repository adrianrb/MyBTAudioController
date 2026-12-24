🇺🇸 [English](BLE_PROTOCOL.md) | 🇧🇷 **Português (Brasil)**

# Status do protocolo BLE

## Resumo

Nenhum UUID GATT proprietário, opcode de comando, formato de payload ou resposta
esperada do PEI-P9001 está verificado no momento. Por isso o app é um
**inspetor GATT**, não uma ferramenta de configuração proprietária.

Ele **não**:

- escreve valores arbitrários em características;
- envia comandos proprietários do PEI-P9001;
- afirma alterar equalizador, ANC, modo jogo ou outras configurações dos fones.

## O que o app faz

1. Conecta a um dispositivo BLE selecionado com `BluetoothDevice.TRANSPORT_LE`.
2. Descobre e exibe todos os serviços e características GATT com seus UUIDs e
   propriedades.
3. Lê características legíveis sob demanda e exibe o valor bruto em bytes
   hexadecimais maiúsculos.
4. Assina notificações ou indicações em características compatíveis. Isso
   escreve apenas o **Client Characteristic Configuration Descriptor** padrão
   (`00002902-0000-1000-8000-00805f9b34fb`), que é o mecanismo padrão de
   ativação/desativação do BLE.
5. Se o dispositivo expuser o **Battery Service** padrão
   (`0000180f-0000-1000-8000-00805f9b34fb`) com a característica **Battery
   Level** legível (`00002a19-0000-1000-8000-00805f9b34fb`), exibe a porcentagem
   de bateria a partir do primeiro byte.

UUIDs padrão usados pelo app:

| Finalidade | UUID |
| --- | --- |
| Battery Service | `0000180f-0000-1000-8000-00805f9b34fb` |
| Battery Level | `00002a19-0000-1000-8000-00805f9b34fb` |
| Client Characteristic Configuration Descriptor | `00002902-0000-1000-8000-00805f9b34fb` |

## Dispositivo alvo

O endereço MAC informado do PEI-P9001 `41:42:FF:2E:10:54` é usado apenas para
destacar e priorizar esse dispositivo nos resultados da busca. Ele não habilita
nenhum protocolo específico.

## Adicionando controles específicos

Para adicionar controles documentados do PEI-P9001 no futuro:

1. Obtenha a documentação do fabricante ou uma captura verificada descrevendo
   UUIDs de serviço/característica, valores permitidos, tipo de escrita (write
   ou write-without-response) e respostas esperadas.
2. Implemente apenas os comandos documentados e o tratamento de erros.
3. Atualize as duas versões de idioma da documentação.
4. Teste em um PEI-P9001 físico e registre o comportamento observado.

Não invente UUIDs, payloads ou recursos sem informações verificadas do
protocolo.
