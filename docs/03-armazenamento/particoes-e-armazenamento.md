# Armazenamento e partições

Armazenamento único: **eMMC** `mmcblk0`, 15.388.672 kB (~15,75 GB). Não há NAND/MTD (`/proc/mtd` não existe). ◐ 03

## Tabela de partições (nomes ✔ `ls /dev/block/by-name`; tamanhos ◐ 03)
| # | Nome | Tamanho | Função |
|---|---|---|---|
| p1 | bootloader | 32 MB | Carregador de boot |
| p2 | env | 16 MB | Variáveis do bootloader |
| p3 | boot | 32 MB | Kernel + ramdisk |
| p4 | super | 2 GB | system, vendor, product (dinâmicas) |
| p5 | misc | 16 MB | Comunicação com recovery |
| p6 | recovery | 32 MB | Modo de recuperação |
| p7 | cache | 640 MB | Cache (ext4) |
| p8–p10 | vbmeta, vbmeta_system, vbmeta_vendor | 16 MB cada | Assinaturas AVB |
| p11 | metadata | — | Metadados |
| p12 | private | — | Dados privados |
| p13 | frp | 512 KB | Proteção de reset |
| p14 | empty | — | Reservada |
| p15 | media_data | — | Mídia |
| p16 | Reserve0 | 16 MB | Reserva (vfat) |
| p17 | UDISK | ~11,8 GiB | `/data` (f2fs) |
| — | mmcblk0boot0/boot1/rpmb | 4 MB cada | Áreas especiais da eMMC |

## Montagens ◐ 03
- `/` ext4 **ro**, 1,4 GB, 100% cheio; `/vendor` e `/product` **ro**, cheios.
- `/data` f2fs **rw**, 12 GB (1,8 GB usados, 10 GB livres; ✔ 1º teste com `df`).
- Criptografia de dispositivo: "unsupported" (`dumpsys device_policy`).
- Os nós `/dev/block/*` são root-only; **não é possível ler o conteúdo das partições** sem root.
