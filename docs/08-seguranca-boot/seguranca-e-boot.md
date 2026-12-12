# Segurança e boot

| Item | Valor | Prova | O que significa |
|---|---|---|---|
| `ro.adb.secure` | 0 | ✔ | `adb` aceita qualquer computador, sem tela de autorização |
| Porta 5555 | aberta na rede | ✔ | Qualquer um na rede local controla o aparelho |
| SELinux | Permissive | ✔ `getenforce` | Política não bloqueia |
| `ro.secure` / `ro.debuggable` | 1 / 0 | ◐ 09 | `adb root` não funciona |
| Build | userdebug, test-keys | ◐ 09 | Build de desenvolvimento |
| `su` | ausente | ◐ 09 | Sem root |
| `ro.oem_unlock_supported` / `sys.oem_unlock_allowed` | 1 / 0 | ✔ / ✔ | Suportado em tese, não liberado |
| Verified boot | `verifiedbootstate`, `flash.locked`, `vbmeta.device_state` vazios | ◐ 09 | Estado do bootloader **não legível** |
| `/`, `/vendor`, `/product` | somente leitura | ◐ 03 | Mudança no sistema exigiria remontar (root) |
| Criptografia | não suportada | ◐ 09 | `/data` sem criptografia |

## O que isso permite hoje (sem root)
Instalar/remover apps de usuário, trocar launcher, desativar apps de fábrica por usuário (`pm uninstall --user 0`), copiar arquivos, rodar Termux.

## O que ainda precisa de outro caminho
ROM nova, root, ler partições: dependem de bootloader desbloqueável ou do modo FEL do Allwinner (via USB, não testado), ou de uma ROM do fabricante.

## Recomendação de higiene
Desligar a depuração por rede quando terminar o trabalho.
