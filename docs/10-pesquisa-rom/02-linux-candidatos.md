# Linux/ROMs candidatos (H313 / família sun50iw9 = H616)

## Verificado por mim (✔)
- **Mainline X96Q (H313):** o DTS marca `/* TODO: XRadio XR819 WLAN @ mmc1 */` e `/* TODO: EMAC1 connected to AC200 PHY */`: **Wi-Fi XR819 e Ethernet não funcionam no mainline**. Arquivo: `99-dados-brutos/pesquisa-roms/verif-mainline-x96q.dts`.
- **Armbian X96Q** (`BOARDFAMILY=sun50iw9`) usa a extensão `uwe5622-allwinner`: outro chip de Wi-Fi, **não serve** ao XR819.
- **LibreELEC:** "support doesn't exist" para o H313 (forum.libreelec.tv, 2025-01-02). **Descartado**.

## Relatos de comunidade (◐, não testados por mim)
| Caixa | Resultado | Fonte |
|---|---|---|
| MX10 mini H313 (Debian 13, kernel 6.18, de microSD, 2026-10) | HDMI OK, Ethernet OK 100 Mb/s; **XR819 não enumera**; eMMC não gravada | forum.armbian.com tópico 62718 |
| MX10 F1 H313 | HDMI/USB/SD/eMMC OK; Ethernet e BT não; Wi-Fi (outro chip) só com extensão específica | tópico 61275 |
| "In Xplus" H313 | boota, **sem Wi-Fi nem Ethernet** | tópico 58939 |
| MXQ Pro 5G H313 | não bootou por SD / "heavily locked"; adb USB não funcionou | tópicos 54412, 56641 |
| Caixa vendida como H313 | era RK3229 (1 GB/8 GB) | hackaday 2025-11-03 |

## SSH sem tela e sem teclado (Armbian)
- Dá para pré-configurar rede e senha editando `/root/.not_logged_in_yet` (ou `PRESET_*`) na imagem antes de gravar. Doc: docs.armbian.com/user-guide/autoconfig/.
- **Não confirmado:** se o `sshd` sobe antes do assistente; senha padrão; nenhum relato de teste real sem tela.
- Driver XR819 externo (karabek/xradio) testado só em kernels 4.14–5.6.

## Rodar Linux dentro do Android (sem trocar a ROM)
| Opção | Observação |
|---|---|
| Termux + `openssh` | `sshd` na porta 8022; não persiste sem Termux:Boot. Wiki oficial não abri (bloqueio anti-bot) |
| proot-distro | Roda sem root e sem kernel próprio; aceita arquitetura `arm` (32 bits). ✔ README lido. Sem systemd, sem acesso direto a hardware, 2 GB de RAM |
| Linux Deploy, UserLAnd, chroot | **Não pesquisados** |

Ponto a validar no aparelho: se o Termux instala em Android 10 de 32 bits (conhecimento externo: costuma suportar, **não confirmado**).

## adb por rede e persistência
- "Depuração sem fio" com pareamento só existe a partir do Android 11; aqui é o `adb tcpip` antigo. ✔ developer.android.com/tools/adb
- Um relato (Home Assistant) diz que `persist.adb.tcp.port` sem root não persiste, mas desligar e religar a depuração USB reativa a rede. Coincide com o que vimos: a 5555 **abriu depois** que o dono ativou a depuração. Mecanismo exato **não identificado**.
