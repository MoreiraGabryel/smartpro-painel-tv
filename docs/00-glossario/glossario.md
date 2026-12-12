# Glossário

| Termo | Significado neste projeto |
|---|---|
| **ABI / armeabi-v7a** | Conjunto de instruções dos apps. Aqui só 32 bits (`armeabi-v7a`, `armeabi`); apps só 64 bits não rodam. |
| **adb / adbd** | Ferramenta no PC / serviço no aparelho para controle remoto. Porta 5555 (rede). |
| **AOSP** | Android puro, base do sistema. |
| **AVB / vbmeta** | *Android Verified Boot*: partições `vbmeta*` guardam assinaturas que o bootloader confere. |
| **bootloader** | Primeiro programa a rodar; carrega o kernel. Partição `bootloader` (p1). |
| **CEC** | Controle de eletrônicos pelo cabo HDMI (a TV comanda o box). Ativo. |
| **dm-verity** | Verificação de integridade de partições somente leitura em tempo de execução. |
| **dumpsys / getprop** | Comandos do Android que mostram o estado de um serviço / as propriedades do sistema. |
| **dynamic partitions / super** | Partição `super` (p4, 2 GB) contendo system/vendor/product como volumes lógicos. |
| **EDID** | Dados que a TV informa ao box (resoluções). Vazio na leitura. |
| **EHCI / OHCI** | Controladores USB 2.0 (480 Mb/s) / 1.1 (12 Mb/s). |
| **eMMC / RPMB** | Memória flash soldada / área protegida dela (`mmcblk0rpmb`). |
| **ext4 / f2fs** | Sistemas de arquivos: `/` e `/cache` em ext4; `/data` em f2fs. |
| **FEL** | Modo de recuperação do boot ROM Allwinner (via USB). Não testado. |
| **FRP** | Proteção contra reset de fábrica (partição `frp`). |
| **GLES** | OpenGL ES, API gráfica. |
| **GMAC** | Controlador de Ethernet do SoC (`sunxi-gmac`). |
| **GMS** | Serviços Google (Play Store, etc.). |
| **GPIO** | Pinos de uso geral (ex.: reset do Bluetooth). |
| **HPD / HDCP** | Detecção de TV conectada / proteção de conteúdo HDMI. |
| **Launcher** | Tela inicial. Aqui `com.droidlogic.launcherhui2`. |
| **Mali-G31** | GPU da ARM; driver `mali_kbase`. |
| **MTP** | Modo de transferência de arquivos por USB. |
| **OEM unlock** | Permissão para desbloquear o bootloader. `ro.oem_unlock_supported=1`, `sys.oem_unlock_allowed=0`. |
| **OTG / UDC** | USB em modo dispositivo (`5100000.udc-controller`). |
| **procfs / sysfs** | Arquivos virtuais do kernel em `/proc` e `/sys`. |
| **root / uid shell** | Administrador total / usuário limitado do `adb` (uid 2000). Estamos no segundo. |
| **SDIO** | Barramento do chip Wi-Fi (mmc2). |
| **SELinux Permissive** | Política de segurança só registra violações, não bloqueia. |
| **SoC** | Chip que integra CPU, GPU e controladores. Aqui Allwinner H313. |
| **sun50iw9p1** | Código interno Allwinner da plataforma (`ro.hardware`). |
| **test-keys / userdebug** | Build de desenvolvimento, não de varejo. |
| **UART** | Porta serial; o Bluetooth fala por `/dev/ttyS1`. |
| **UVC** | Câmera USB padrão (driver `uvcvideo`). |
| **zram** | Swap compactado em RAM (~1,5 GB). |
| **AC200** | Chip auxiliar (Ethernet PHY/áudio) usado em vários boxes H313; no aparelho não confirmado. |
| **Armbian** | Distribuição Linux (Debian/Ubuntu) para placas ARM. |
| **BROM / maskrom** | Código fixo no chip que decide de onde bootar (SD, eMMC ou FEL). |
| **DTB / DTS** | Descrição de hardware que o kernel Linux precisa para cada placa. |
| **mainline** | Kernel Linux oficial (kernel.org), em oposição ao kernel do fabricante (4.9.170, "vendor"). |
| **PhoenixSuit / PhoenixCard** | Ferramentas Allwinner para gravar firmware (USB) ou cartão SD. |
| **proot / Termux** | Linux em modo usuário dentro do Android, sem root; Termux é o app que o fornece. |
| **sdc0 / sdc1 / sdc2** | Controladores de cartão do SoC. Aqui: sdc0 livre (SD?), sdc1 Wi-Fi, sdc2 eMMC. |
| **sideload** | Instalar um `.zip` pela recovery usando adb. |
| **XR819** | Chip Wi-Fi 2,4 GHz da XRadio; sem driver no kernel mainline. |
