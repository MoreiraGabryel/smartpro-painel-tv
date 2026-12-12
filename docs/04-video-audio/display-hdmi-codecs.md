# Vídeo e áudio

| Item | Valor | Prova |
|---|---|---|
| Resolução do Android | 1280x720, 240 dpi, 60 Hz | ✔ `wm size`, `wm density` (1º teste) |
| `sys.display-size` | 3840x2160 (**conflita** com acima) | ◐ 04 |
| HDMI | HPD=0 na leitura, EDID vazio, HDCP desligado | ◐ 04 |
| CEC | ativo, endereço lógico Playback_1, físico 0x1000 | ◐ 04 |
| Codecs de hardware | H.264 (até 4096x2160), H.265 (até 6144x3160), MJPEG, MPEG-1/2/4, H.263, VP6, VP8. **Sem VP9/AV1** | ◐ 04 (`/vendor/etc/media_codecs.xml`) |
| Saída de áudio | codec interno e HDMI disponível | ◐ 04 |
| Câmera | feature `camera`/front declarada; módulo `uvcvideo` (câmera USB UVC) | ✔ `lsmod` · ◐ 06 |

Consequência prática: serve bem para vídeo H.264/H.265; YouTube em VP9/AV1 pode cair em decodificação por software.
