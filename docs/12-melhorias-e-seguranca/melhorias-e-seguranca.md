# Melhorias sem root e verificação de segurança

## Segurança: o que o aparelho mostrou (✔ lido por mim)
- Nenhum pacote com nomes de malwares de TV box citados (XCPE `com.oemservice`/`x.cpe`/`com.abc.nexus`, BadBox, Vo1d). `/oem` vazio.
- **udp 40003** = `mdnsd` (uid mdnsr, serviço de descoberta do Android) → normal.
- **tcp 14035** = `audioserver` (uid 1041; HAL de áudio Allwinner). **Aceita conexão da LAN.** Finalidade **não encontrada em fonte nenhuma**. Sem prova de problema; sem como fechar sem root.
- **AnyDesk + AnyDesk Control** em `/data/app`, instalados em **2024-06-20** (4 min um do outro), depois da compilação do sistema (2023-09-13): acesso remoto instalado antes da venda. Configuração (acesso sem supervisão/senha) desconhecida.
- Contexto externo: FBI IC3 (2025-06-05) alerta BADBOX 2.0 em boxes sem certificação Play Protect; Malwarebytes/cnx-software (nov/2026) relatam XCPE em outros modelos. Nenhuma fonte liga o PROSB3000.

## Ações candidatas (ganhos NÃO medidos no aparelho)
| Ação | Sem root? | Risco | Reversível |
|---|---|---|---|
| `pm disable-user --user 0` AnyDesk e AnyDesk Control | sim | baixo | `pm enable --user 0 <pacote>` |
| Desativar apps de teste de fábrica (`com.android.app.cus.aging`, `com.softwinner.agingdragonbox`) e `com.yxt.memoryclean` | sim | baixo | idem |
| Escalas de animação 0,5 | provável (shell grava Settings.Global; não testado) | nulo | voltar para 1.0 |
| `cmd package compile -m speed-profile -f -a` | provável; Android 10 não confirmado | baixo | `-m verify -f` |
| Launcher TV Launcher (F-Droid, 1 MB) | sim; build 32 bits não confirmado | médio | voltar ao launcher de fábrica |
| Desativar Google/GMS | sim | alto (quebra login/notificações) | `pm install-existing` |
| zram, swappiness, governador, `low_ram` | **não** (precisa de root) | — | — |

## "Drivers"
Nada instalável por app ou shell sem root: módulos de kernel, firmware do Wi-Fi XR819, governador e térmica dependem do kernel. Não existe firmware/OTA oficial da Proeletronic encontrado.

Fontes e brutos: `99-dados-brutos/pesquisa-melhorias/`.

---

# Atualização 2026-12-12 — ações aplicadas (autorizadas pelo dono)

| Ação | Estado | Como desfazer |
|---|---|---|
| `pm disable-user --user 0` em `com.anydesk.anydeskandroid`, `com.anydesk.adcontrol.aosp` e `com.anydesk.adcontrol.aosp2` | **aplicada**, os três constam como desativados (`pm list packages -d`) | `pm enable --user 0 <pacote>` |
| Escalas de animação | já estavam em 0,5 (janela, transição, animador); nada a mudar | — |
| APK `br.local.tvpainel` instalado | aplicada | `adb uninstall br.local.tvpainel` |

- `com.anydesk.adcontrol.aosp2` (instalado em 2024-06-20 16:55:08, sem instalador, uid 10072) é um terceiro pacote da família AnyDesk que a primeira listagem não destacou; está nos dados brutos.
- Não aplicado ainda: desativar apps de teste de fábrica, `cmd package compile`, TV Launcher (aguardam ordem do dono).
- Melhoria medida de fato: a mudança de composição do GeckoView (ver `11-painel-tv`), não nenhuma das listadas acima.
- Estado depois: memória livre ~1,33 GB, 111 pacotes (110 + o APK).
