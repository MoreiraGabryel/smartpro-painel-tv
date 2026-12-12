# Limitações, riscos e o que não foi provado

## O que não dá para fazer neste aparelho (e por quê)
- **Trocar o sistema por Linux/ROM nova sem USB.** Todos os métodos conhecidos precisam de USB, microSD ou UART. Não foi encontrado nenhum método só por rede. Detalhes em [`docs/10-pesquisa-rom/`](docs/10-pesquisa-rom/README.md).
- **Linux "puro" mainline:** falta driver do Wi-Fi XR819 e da Ethernet (AC200) no kernel principal. LibreELEC não suporta o H313.
- **Sem firmware de fábrica** do PROSB3000 achado: não há como restaurar se algo der errado.
- **Dual boot e apagar o Android:** dependem de gravar boot/eMMC, que exige root ou outro acesso. Não foi tentado nem há exploit aqui.
- **Root:** nenhuma via viável foi encontrada (`ro.secure=1`, `/dev/block` só para root, bootloader sem desbloqueio).
- **"Drivers" que melhoram o hardware:** módulos de kernel, governador de CPU, zram e firmware do Wi-Fi exigem root.
- **Bluetooth:** o hardware existe mas está desligado de fábrica.
- **Servidor de IA local pesado:** 2 GB de RAM e CPU de 4× A53 comportam só modelos minúsculos. O mais realista é hospedar o modelo noutra máquina.

## Limites do APK "Painel Time"
- Só mostra o painel de **um PC na mesma máquina de `adb`**: o painel escuta em `127.0.0.1` e a ponte é um `adb reverse` rodado no PC. Ela some se o `adb` reiniciar ou a caixa religar.
- **Início automático depois de religar a caixa não foi testado.**
- **Fluidez:** ~12 fps com o painel real (3,9 fps sem o ajuste de composição). Os personagens se movem aos saltos.
- **Calor:** a temperatura máxima subiu para 69–75 °C nos testes de 60 s. **Estabilidade por horas, vazamento de memória e redução de clock por calor não foram testados.**
- O APK pesa ~92 MB (GeckoView) e é assinado com chave de **debug**.
- **Sons de status:** liberados por prefs de autoplay; provados só indiretamente (veja `docs/11-painel-tv`), sem ouvir. **Modo mouse e som:** testados com mouse simulado por `adb`. **Não foram testados com o controle infravermelho físico** nem com o som audível na TV (provas são de interface e do mixer de áudio).
- Roda de rolagem e pinça não implementadas. Toque físico é ignorado de propósito (a tela não é touch).
- Medido em **um único aparelho**; outros lotes podem ter hardware diferente.

## Segurança do aparelho
- **`adb` sem autenticação** na porta 5555 (`ro.adb.secure=0`): qualquer máquina da rede local pode controlá-lo enquanto a depuração estiver ligada. **Desligue a depuração quando terminar.**
- Veio com **AnyDesk e AnyDesk Control** (3 pacotes) instalados em 2024, depois do build do sistema, sem instalador. Foram desativados com `pm disable-user --user 0` (reversível com `pm enable --user 0`). Não foi achado sinal dos malwares conhecidos de TV box, mas não houve análise de binários.
- A porta TCP 14035 (serviço de áudio da Allwinner) aceita conexão da rede local; a finalidade não foi explicada e não dá para fechar sem root.
- Build `userdebug` com `test-keys`: o sistema não é de produção.

## Sobre as provas
Cada documento marca o que foi reproduzido de novo (✔) e o que foi só coletado e não repetido (◐).
