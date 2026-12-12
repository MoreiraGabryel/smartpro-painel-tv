# Caminhos ranqueados (menos arriscado → mais)

| # | Caminho | Exige | Risco | Entrega ao dono |
|---|---|---|---|---|
| 1 | **Manter o Android** e transformar por apps/launcher | nada além do que já temos | nenhum | painel, player, quiosque |
| 2 | **Linux dentro do Android** (Termux + proot, SSH 8022) | instalar apps via `adb install` | baixo (reversível) | servidor leve, scripts, SSH |
| 3 | Imagem Linux por **microSD** (sem tocar a eMMC) | slot SD **a confirmar**, imagem com DTB compatível | médio: Wi-Fi XR819 provavelmente não funciona; só Ethernet | Linux real, mas sem Wi-Fi |
| 4 | Atualização `.zip` pelo menu do Android | `.zip` do fabricante, SD/pendrive | médio | só firmware oficial |
| 5 | FEL/PhoenixSuit | USB-OTG físico, PC | alto | restaura/instala firmware |
| 6 | Gravar na eMMC (bootloader/Linux) | FEL ou UART/maskrom | **alto, sem volta garantida** | ROM nova completa |
| 7 | Programador de eMMC | remover o chip | alto | recuperação extrema |

## Conclusão
- O medo do dono procede: **sem USB e sem root, trocar a ROM por rede é uma aposta sem rede de proteção**. Não recomendo tentar.
- Antes de qualquer decisão, falta **olhar a placa**: conector USB, slot microSD, botão no conector AV, pads de UART. Uma foto resolve parte disso.
- Se o objetivo for um servidor/painel, os caminhos 1 e 2 entregam o essencial **sem arriscar o aparelho**.
