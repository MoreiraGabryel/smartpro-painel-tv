# Pendências, contradições e bloqueios

## Contradições nos dados (não resolvidas)
| Tema | Dado A | Dado B |
|---|---|---|
| Resolução | `wm size` 1280x720 | `sys.display-size` 3840x2160 |
| Energia | `dumpsys power`: `mIsPowered=true` | `dumpsys battery`: não presente |
| Sensores | feature `accelerometer` | `sensorservice`: nenhum sensor |
| Origem do build | `brand=google`, `walleye` | hardware Allwinner (Pixel 2 não tem relação) |
| SoC | "H6" (dito antes no chat, **errado**) | H313 (sistema) |

## Bloqueado sem root (mensagem: Permission denied)
`/proc/cmdline`, `/proc/iomem`, governador atual da CPU, `/data/misc/bluedroid/`, conteúdo de `/dev/block/*`.

## Inexistente neste aparelho
`/proc/mtd`, `bluetooth_manager`, `media.codec`, `/sys/class/power_supply/*`, `ext_csd` da eMMC.

## Não coletado (pode ser pedido)
`dmesg`, `/proc/config.gz`, logs de boot, versão do bootloader/U-Boot, conteúdo de boot/recovery.

## Perguntas em aberto para o dono
1. Há conector USB físico no aparelho (a olho nu ou na foto traseira)?
2. Havia TV ligada no HDMI na hora da leitura (HPD=0)?
3. O Bluetooth pode ser ligado para listarmos os pareados?
4. O que o aparelho deve virar (define se vale tentar FEL/ROM nova)?

## Atualização 2026-12-12 (pesquisa de ROM)
- **Resolvido:** eMMC = `sdc2` (mmc0), Wi-Fi XR819 = `sdc1` (SDIO, aparece como mmc2 no Android), `sdc0` (mmc1) = controlador sem cartão. Prova: `readlink /sys/class/mmc_host/mmc*`.
- **Ainda aberto:** existe slot microSD físico? conector USB? botão no AV? pads UART? Precisa de foto/inspeção.
- **Ainda aberto:** Ethernet usa PHY externo (AC200) ou direto? Origem do firmware (`walleye`/google)?
- **Não encontrado:** firmware de fábrica do PROSB3000, selo Anatel verificado.

## Atualização 2026-12-12 (painel na TV)
- **Aberto:** testar o modo mouse com o controle IR físico (clique, OK segurado 0,6 s, setas com a trava) e ouvir o som do painel na TV.
- **Aberto:** estabilidade térmica/memória por horas (só 60 s medidos, pico 75 °C); início automático depois de religar (o `adb reverse` precisa ser refeito no PC).
- **Aberto:** apps de fábrica de teste (`com.android.app.cus.aging`, `com.softwinner.agingdragonbox`, `com.yxt.memoryclean`), `cmd package compile` e outro launcher aguardam ordem do dono. Origem da porta TCP 14035 ainda sem explicação.
- **Decidido pelo dono:** AnyDesk desativado; painel só leitura; nada alterado no PC/painel.
