# Painel Pixel Agents na TV — testes reais (2026-12-12)

> ## ESTADO ATUAL (leia primeiro) — 2026-12-12
> - **O que está no aparelho:** APK "Painel Time" (`br.local.tvpainel`), sha256 `40affe4c…06bb`, que mostra o painel em tela cheia, somente leitura, ~12 fps. Fonte e build: `prototipo-painel-tv/final/`.
> - **Para funcionar:** o painel precisa estar rodando no PC (porta 3100) e o PC precisa rodar `adb reverse tcp:3100 tcp:3100` (refazer se o `adb` reiniciar ou o aparelho religar).
> - **Controle remoto:** modo normal = ↑/↓ escala, volume físico, OK liga/pausa a música. Botão de mouse do controle = modo mouse (clique como no PC; OK segurado 0,6 s = arrasto travado para centralizar). Detalhes e provas na seção "Atualização (3)" no fim deste arquivo.
> - **Desinstalar:** `adb uninstall br.local.tvpainel`. **Sem teste físico ainda:** o modo mouse com o controle IR real e o som audível.
> - **Os blocos abaixo são histórico, em ordem cronológica.** Valores antigos (3,75 fps, "mídia não testada", "110 pacotes", APK `bf565108…`) foram superados pelas atualizações seguintes.

Regra do dono: **nada novo no PC e nada alterado no painel/projeto**; toda adaptação fica no APK do aparelho.

## Resultado
| Item | Resultado | Prova |
|---|---|---|
| Painel no WebView do sistema (Chromium 80) | **NÃO funciona**: `SyntaxError: Unexpected token '='` (operadores `\|\|=`, `&&=`, `??=`; 75 no bundle). Tela preta | ✔ log e captura (`prototipo-painel-tv/evidencias/N1-*`) |
| Painel com **GeckoView 162** (Firefox embutido, 32 bits) | **Funciona**: escritório renderizado, modo "View only" | ✔ `prova-painel-no-aparelho.png` (aberta por mim) |
| Memória livre durante o uso | mínimo **1000 MB** (critério: 500) | ✔ `logs/N2.2-medicao.txt` |
| CPU / temperatura | ~53% dos 4 núcleos; 63–68 °C (o *trip* térmico lido antes era 60 °C) | ◐ agente |
| Fluidez | **~3,75 fps** com o painel parado; fluidez fraca | ◐ medição não repetida (SurfaceFlinger) |
| Tamanho | APK ~92 MB; ~229 MB instalado | ✔ `ls -l` |
| Espera/reconexão ("aguardando painel…") | funciona; volta em ~2,5 s | ✔ capturas N2-4-* (porta de teste, não o painel real) |
| Acesso do aparelho ao painel | `adb reverse tcp:3100 tcp:3100` (painel só escuta em 127.0.0.1) | ✔ |
| Início automático no boot | **não testado** (exigiria reiniciar) | — |

## Limites conhecidos
- O `adb reverse` roda no PC e some se o `adb` reiniciar; precisa ser refeito.
- Sem token: somente leitura (é o desejado). Modo interativo não testado de propósito.
- Mídia/áudio do GeckoView não testados; estabilidade acima de 120 s não testada.
- Dependências Kotlin do APK vieram do cache local do Gradle do PC (sha1 conferido), não de download.
- Fluidez baixa: causa provável (não provada) é renderização por software ou GPU lenta.

Arquivos do protótipo: `prototipo-painel-tv/` (build-gecko.sh, GeckoMain.java, evidências, logs). Aparelho voltou a 110 pacotes e sem regras `reverse`.

---

# Atualização 2026-12-12 — APK final e fluidez

## APK final
- Arquivo: `prototipo-painel-tv/final/painel-time.apk` (92.928.105 bytes), pacote `br.local.tvpainel`, nome "Painel Time".
- SHA-256: `bf56510838437c0caff40557caa218eee7a5cc9a89d7c5f94015e98caa66b093`. Assinatura verificada ✔. Assinado com a chave de **debug** do projeto (não é chave de loja).
- Tela cheia imersiva, tela sempre ligada, "aguardando painel…" com teste a cada 2 s, reconexão automática, entrada Leanback (aparece no menu da TV). Somente exibição: teclas e toque são ignorados (sair = Home ou forçar parada).
- Instalado e em primeiro plano no aparelho. Desinstalar: `adb uninstall br.local.tvpainel`.
- Rebuild: `prototipo-painel-tv/final/build-final.sh`. Biblioteca `snakeyaml-2.0.jar` (Apache-2.0) veio do cache Gradle local, como os jars Kotlin.
- Prova visual: `prova-apk-final.png` (painel real, "View only", v1.6).

## Fluidez: uma alavanca por vez (painel real, 60 s, fps via `dumpsys SurfaceFlinger --latency`)
| Alavanca | fps | Temp máx °C | Resultado |
|---|---|---|---|
| nenhuma (base, 2 medições) | 3,84 / 3,94 | 67–71 | referência |
| SurfaceView fixo 640×360 | 4,23 | 66 | **reprovada**: quebra o layout |
| `dom.ipc.processCount=1` | 3,94 | 68 | sem ganho |
| **`layers.acceleration.disabled=true`** | **12,5** (2 medições) | 69–71 | **adotada** |
| `gfx.canvas.accelerated=false` | 12,65 | 72 | mesmo teto |
| WebRender por software | 12,41 | 72 | mesmo teto |
| JIT desligado | 3,72 | 71 | sem ganho |
| `layout.frame_rate=30` | 3,89 | 72 | sem ganho |
| fission desligado | 3,70 | 73 | sem ganho |
| combinação B2+B3 | 12,40 | 73 | somar não ajuda |
| APK final (padrão = B2) | 12,34 | 75 | confirma |

Leitura: tirar a composição da GPU Mali triplica o fps (~3,9 → ~12,4). Custo: CPU de usuário ~37% → ~48% e temperatura máxima ~67–70 → ~69–75 °C. Brutos: `medicoes/`.

## Reconexão e entradas (servidor de teste na porta 3199, não o painel real)
Servidor fora → "aguardando"; sobe → carrega; cai → volta a "aguardando"; volta → recarrega; parar/iniciar o app → recarrega; BACK, DPAD, toque e swipe não derrubam o app.

## Não provado
- Estabilidade por horas, vazamento de memória, comportamento sob *throttling* térmico (só 60 s medidos; pico ~75 °C).
- Início automático depois de religar a caixa. O `adb reverse` (rodado no PC) precisa ser refeito se o `adb` reiniciar ou o aparelho religar; já aconteceu uma vez nos testes (adb ficou offline ~20 min, voltou sem reboot).
- TextureView e densidade de tela menor não testadas; nenhum tamanho intermediário de superfície testado.
- Recuperação de queda do processo de conteúdo implementada, não provocada.
- Divergência não explicada: o protótipo antigo mediu CPU sys 86–100%; a base nova mediu sys 16–17%.
- Fluidez subjetiva (sem vídeo); só fps e recursos.


---

# Atualização 2026-12-12 (2) — controle remoto: volume, escala e som

APK atualizado (mesmo pacote, `adb install -r`): SHA-256 `18144123ffcf29ff4b90d87b3973c71461476b2c1dc28866f5b1967e771c11e5` (92.928.105 bytes), assinatura verificada ✔ e igual ao instalado no aparelho ✔. Rollback: `prototipo-painel-tv/final/evidencias/team/painel-time-antes.apk` (versão anterior, sha `bf565108…b093`).

| Tecla | Efeito | Prova |
|---|---|---|
| VOLUME + / − / MUTE | ajusta o volume de mídia do Android (STREAM_MUSIC), com barra na tela | ✔ medido por mim: 10 → 11 → 9 |
| Seta ↑ | aumenta a escala (aciona o botão "+" do painel) | ✔ capturas: 3× depois de 2 pressões; botão apagado no limite |
| Seta ↓ | diminui a escala (botão "−") | ✔ idem; limite mínimo com "−" apagado |
| OK / ENTER | liga/pausa o player de música do painel (também libera o áudio) | ◐ medição não repetida: faixa de áudio ativa do app em `dumpsys media.audio_flinger` tocando; 0 faixas ativas pausado |
| BACK, ←, → | ignorados; o app não fecha | ✔ meu teste: segue em primeiro plano |
| Toque real na tela | ignorado | ◐ medição não repetida (capturas idênticas) |

Como funciona: toques sintéticos injetados no GeckoView nas posições dos botões do painel; nada muda no PC nem no painel.

Observações
- O mapeamento ↑ = aumentar foi **decisão do autor**; o autor escreveu "para cima e para baixo diminui e aumenta" (ambíguo). Inverter = trocar duas linhas em `dispatchKeyEvent` de `GeckoMain.java`.
- O volume do sistema é separado do volume próprio do painel (padrão 0,45, guardado no navegador do painel); o painel não é alterado.
- O som só toca depois do OK (o player nasce parado, por política de áudio do navegador).
- Não provado: som realmente audível na TV (provas são de mixer/stream), repetição ao segurar a tecla por vários segundos (só `--longpress` e sequências rápidas), e a primeira pressão de zoom pode levar mais de 1,5 s para aparecer.
- Estado deixado: som pausado, volume de mídia 15/15, escala 3×.

---

# Atualização 2026-12-12 (3) — modo mouse do controle

APK atualizado: SHA-256 `6e410675c89c913961cd9c9e92c1a6b48da3042f39cc93cf32a0c734c75c25bb`, assinatura verificada ✔, igual ao instalado ✔ (conferido por mim). Anterior (sha `18144123…11e5`) em `prototipo-painel-tv/final/evidencias/mouse/painel-time-antes.apk`. Capturas em `evidencias-mouse/`.

## Como o controle funciona (lido do aparelho)
- O controle é infravermelho (`sunxi-ir`). O botão "mouse" (scancode `0x0100`) liga um **modo mouse do próprio sistema**: surge o dispositivo `VirtualMouse`, as setas viram movimento de ponteiro (±20 por passo, ~12 por segundo) e o OK vira clique (~0,2 s). O Android desenha o ponteiro.
- Modo normal (mapa lido dos arquivos `.kl`): 0x0113 OK = DPAD_CENTER; 0x0118 = VOLUME_UP; 0x0110 = VOLUME_DOWN; 0x0116 = DPAD_UP; 0x011a = DPAD_DOWN; 0x0150/0x0151 = DPAD_RIGHT/LEFT; 0x0100 = botão mouse. Ou seja, o OK e o volume já chegavam ao app com os códigos tratados.
- Causa de "play e volume não funcionam" no modo mouse: o APK engolia todos os eventos de mouse. Agora eventos de mouse viram toque sintético no GeckoView (toques reais na tela continuam ignorados).

## Comportamento
- Clique curto no OK (modo mouse): clica como no PC (▶, ícone de volume e slider, +/−).
- **Arrasto travado:** OK segurado ≥ 600 ms sem mover deixa o "dedo preso"; as setas arrastam o painel; novo clique solta. Aviso "ARRASTO TRAVADO" no canto inferior esquerdo. Parâmetro: `LONG_PRESS_MS = 600`.
- Mantidos: zoom pelas setas, volume, OK = ▶ no modo normal.

## Provas
- ✔ Meu teste (`input mouse`): clique em ▶ → botão vira pausa e o visualizador anima; segundo clique → volta a ▶; clique em "+" → 4×; arrasto → painel se desloca; "−" → 3×.
- ◐ Medição não repetida, eventos injetados no `VirtualMouse` por `sendevent` (mesmo driver): clique real, arrasto simples, arrasto travado, slider de volume do painel (45 → 80 → 16).
- ✔ Sem FATAL no logcat; painel do dono intocado.

## Não provado
- Com o **controle IR físico**: clique curto, OK segurado 0,6 s, setas movendo com a trava, e se o IR repete o OK enquanto ele é segurado.
- Áudio audível na TV (a prova é de interface e do mixer). O contador de faixas do mixer fica em 1 ativa mesmo pausado, por um efeito sonoro do próprio painel ao tocar no canvas; a música pausada foi provada antes dos arrastos.
- Roda de rolagem e pinça.
- Logs MOUSE_DOWN/UP/LOCK_ON ficaram no APK final.
- Esta sessão deixou o painel deslocado pelos meus testes; centralizar = arrasto com o mouse.

---

# Atualização 2026-12-12 (4) — sons de status ("agente terminou") e autoplay

**Problema:** os sons de status do painel (tom de "terminou"/"permissão", feitos com Web Audio) não tocavam.

**Causa (✔ provada com página de teste carregada no próprio APK):** o GeckoView cria o `AudioContext` em estado `suspended` e só o liberta depois de uma interação do usuário (`touchend`/`click`; `touchstart` não basta). O painel chama `resume()` no momento do evento, sem interação, então o som nunca saía. Após um toque, o `resume()` pendente resolvia e o áudio rodava. Quem usa só o controle remoto nunca tocava na tela.

**Correção (dentro do APK):** prefs do Gecko `media.autoplay.default=0`, `media.autoplay.blocking_policy=0`, `media.autoplay.block-webaudio=false` (linha em `GeckoMain.java`, padrão do `yaml`). ✔ Página de teste: com o APK novo e **sem nenhum toque**, o contexto vai a `running` em ~0,3 s (antes ficava `suspended` indefinidamente). APK: sha256 `40affe4c6d992516f1269d9ae9b08c6259e19a1a26dee1a1b80cda31985406bb`, assinatura ✔, 92.932.201 bytes. Anterior: `prototipo-painel-tv/final/evidencias/painel-time-antes-autoplay.apk`.

**Teste com evento real (◐, indireto):** o aviso "terminou" é disparado quando o agente **principal** fica esperando (fim de um turno); subagentes não disparam. Com o APK antigo, o fim de turnos não gerou nenhum player de áudio do painel no `dumpsys audio`. Com o APK novo, recém-iniciado e sem toque, um player de áudio do painel (OpenSL ES) apareceu no instante em que um turno terminou. Resultado compatível com o som ter sido disparado; **não** é a prova de ter ouvido o som, e não separei a causa de outros gatilhos possíveis.

**Não provado:** áudio audível na TV; que o volume do sistema esteja alto o bastante; se o painel do dono tem os sons ligados (`soundEnabled` vem das configurações do servidor do painel). O poll por `dumpsys media.audio_flinger` é grosseiro demais para tons de ~0,3 s; o registro de eventos de `dumpsys audio` é mais confiável.
