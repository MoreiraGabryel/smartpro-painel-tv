# Métodos de instalação sem USB

| Método | Precisa de | Passa pela rede? | Fonte | Estado |
|---|---|---|---|---|
| `adb sideload` pela rede na recovery | adbd na recovery | Teoria | recovery AOSP: adbd só inicia sozinho em build *debuggable* | Aqui `ro.debuggable=0`. **Sem evidência** de que funcione. ✔ man page do adb não exige USB, mas não prova |
| Atualizar por `.zip` no menu do Android | `.zip` feito para o aparelho em SD/pendrive | Não ("Network updates: None") | androidpctv.com/?p=2314 | ✔ guia lido. Não confirmado para este modelo |
| Gravar imagem em cartão SD (PhoenixCard / U-Boot) | **slot microSD** | Não | U-Boot `sunxi.rst`: BROM lê SD no setor 16 (8 KB), ou 256 (128 KB) | ✔ doc lida. Slot não confirmado |
| PhoenixSuit / FEL | **USB-OTG** + PC + botão do AV | Não | sunxi-fel(1) | Sem conector, só com solda/pads |
| Root + `dd` nas partições | root (não temos) | Sim, depois do root | guia X96Q (Magisk + `dd` em `by-name/boot`) | Sem root e sem exploit documentado para este aparelho |
| Programador de eMMC | remover o chip | Não | — | Último recurso |

## O que o aparelho mostra sobre cartão SD (✔ lido no aparelho)
| Host MMC (Android) | Controlador | Conteúdo |
|---|---|---|
| `mmc0` | `sdc2` | **eMMC** (tipo MMC, nome Q3J96R) |
| `mmc1` | `sdc0` | **sem cartão** nesta leitura; listado em `ro.boot.boot_devices` |
| `mmc2` | `sdc1` | **SDIO = chip Wi-Fi XR819** |

Leitura: existe um controlador de SD livre (`sdc0`) que o bootloader conhece, o que é compatível com um **slot microSD**, mas isso **não prova** que o conector está na caixa. Precisa de inspeção física (foto da placa, fresta lateral).
Isto corrige uma dúvida anterior e a nota em `05-rede`: o XR819 está no `sdc1` (aparece como `mmc2` no Android); a eMMC é `sdc2`.

## Pontos de falha (para qualquer gravação)
- Recovery: o canal de rede pode sumir no reboot. Sem teste controlado, é suposição.
- Sistema novo: nada garante `adb`/SSH por rede no primeiro boot.
- Sem root, `/dev/block/*` é ilegível: **não dá para fazer backup** de boot/recovery/partições. `misc` e `frp` o shell não grava.
- Sem firmware de estoque do PROSB3000 (não encontrado), a volta não tem base.
- Sem FEL/UART, uma eMMC sem bootloader válido **não tem recuperação por software documentada**.
- Aviso do guia AndroidPC: não tente atualizar um box que não tem botão de reset.

## Modelo específico
Nenhum firmware, manual, teardown, FCC ou fórum do PROSB3000 achado. Só anúncio de varejo (sem SoC). Selo Anatel citado em anúncios, **não verificado**.
