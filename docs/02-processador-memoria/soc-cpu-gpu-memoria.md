# Processador, GPU, memória e temperatura

| Item | Valor | Prova |
|---|---|---|
| SoC | Allwinner **H313** (`ro.sys.cputype=QuadCore-H313`) | ✔ `getprop ro.sys.cputype` |
| Núcleos | 4, ARMv8, CPU part 0xd03 = Cortex-A53 | ◐ 02 · ext (mapeamento 0xd03) |
| Frequências | 480 / 600 / 792 / 1008 / 1200 / 1344 MHz | ◐ 02 |
| Governadores disponíveis | interactive, conservative, ondemand, userspace, powersave, performance, schedutil | ◐ 02 |
| Governador atual | bloqueado (Permission denied) | ◐ 02 |
| GPU | ARM **Mali-G31**, OpenGL ES 3.2; frequência 600 MHz | ✔ `dumpsys SurfaceFlinger` · ◐ 02 |
| Driver GPU | módulo `mali_kbase` | ✔ `lsmod` |
| RAM | 2.024.368 kB (~1,93 GiB); livre ~1,4 GB | ✔ `/proc/meminfo` (1º teste) |
| zram | 1.518.272 kB, swappiness 60 | ◐ 03 |
| Temperatura (leitura única) | CPU 50,4 °C, GPU 50,8 °C, DDR 51,7 °C; trip 60 °C | ◐ 02, 11 |

**Correção registrada:** numa mensagem anterior o chip foi chamado de "H6". O valor correto, segundo o próprio sistema, é **H313**. `sun50iw9` é a família do H313, o que concorda com os dados.

O `dumpsys thermalservice` mostra "HAL Ready: false": o Android não gerencia a térmica; quem faz isso é o driver do kernel.
