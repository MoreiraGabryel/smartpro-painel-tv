# Periféricos: Bluetooth, USB, entrada, energia

## Bluetooth
- Hardware declarado (`bluetooth`, `bluetooth_le`), controlador por UART `/dev/ttyS1`, reset no GPIO 211. ◐ 06, 10
- **Desligado**: `settings get global bluetooth_on` = 0; `bluetooth_manager` não existe. ✔ (1º teste)
- Lista de pareados: indisponível (`/data/misc/bluedroid/` negado).

## USB
- 3 controladores EHCI (usb2–4) + 3 OHCI (usb6–8), todos sem dispositivos ligados. ✔ `ls /sys/bus/usb/devices`
- Features `usb.host` e `usb.accessory` presentes. ✔ `pm list features`
- Modo device: `5100000.udc-controller` (`sunxi_usb_udc`). ◐ 07
- Drivers de classe presentes: ethernet USB (cdc_ether, r8152, ax88179), áudio, serial (ch341, cp210x, pl2303), UVC. ◐ 07
- O dono relatou **não ter encontrado porta USB** no aparelho. Os controladores existem no chip; falta confirmar se há conector físico.

## Entrada
- `sunxi-ir` (controle remoto infravermelho), `sunxi-ir-uinput`, `sunxi-keyboard` (botões do aparelho). ✔ 1º teste
- `dumpsys sensorservice`: nenhum sensor (apesar da feature acelerômetro). ◐ 06

## Energia
- **Sem bateria**: `/sys/class/power_supply` vazio, `dumpsys battery` sem fonte. ✔
- Alimentação externa; consumo/medição não disponível.
