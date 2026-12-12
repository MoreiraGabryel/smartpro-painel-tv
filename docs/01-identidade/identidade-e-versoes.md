# Identidade e versões

| Item | Valor | Prova |
|---|---|---|
| Fabricante | Proeletronic | ◐ 01 |
| Modelo | PROSB3000/16GB | ◐ 01 / foto da tela "Sobre" |
| Nome interno (device / name) | `eros-p1` / `walley` | ✔ `getprop ro.product.device`, `ro.product.name` |
| Marca no build | `google` (origem não explicada) | ✔ `getprop ro.product.brand` |
| Android | 10, SDK 29, patch 2019-12-05 | ◐ 01 / foto |
| Build | QP1A.191105.004, `PROSB3000/16GB_20230913-1144` | ◐ 01 / foto |
| Kernel | Linux 4.9.170 armv8l, compilado 2023-09-13 | ✔ `uname -a` |
| Tipo de build | `userdebug`, chaves `test-keys` | ◐ 01, 09 |
| Plataforma | `ro.hardware=sun50iw9p1`, `ro.board.platform=cupid` | ✔ `getprop` |
| ABI | 32 bits (`armeabi-v7a,armeabi`), `zygote32` | ✔ `getprop` |
| Característica | `tv`; idioma pt-BR; fuso America/Sao_Paulo | ◐ 01 |
| Número de série | PRO24JAN020184 | foto "Sobre" / ◐ 01 |

**Nota sobre o build:** o fingerprint do sistema é `google/walley/eros-p1` (userdebug), enquanto `product`, `system` e `vendor` trazem `google/walleye/walleye` (user, release-keys). Parece base de Pixel 2 (walleye) reaproveitada. Não confirmado (ver pendências).
