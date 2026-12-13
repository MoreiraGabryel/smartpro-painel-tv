#!/usr/bin/env bash
# Reinicia o painel Pixel Agents no PC e o app da TV depois de uma mudança.
set -euo pipefail
umask 077

: "${PIXEL_AGENTS_DIR:?Defina PIXEL_AGENTS_DIR com a pasta do Pixel Agents}"
PORT="${PORT:-3100}"
TV="${TV:-}"                 # opcional, ip:5555 da caixa
ST="$HOME/.pixel-agents"     # pids, logs e token
mkdir -p "$ST"

# 1. Build: se falhar, sai antes de parar qualquer coisa
(cd "$PIXEL_AGENTS_DIR" && npm run build)

# 2. Para o servidor e a bridge anteriores
parar() {
  local f="$ST/$1.pid" pid
  [ -f "$f" ] || return 0
  pid=$(cat "$f")
  if [ -n "$pid" ] && kill -0 "$pid" 2>/dev/null; then
    kill "$pid"
    for _ in $(seq 50); do kill -0 "$pid" 2>/dev/null || break; sleep 0.1; done
    kill -0 "$pid" 2>/dev/null && kill -9 "$pid"
  fi
  rm -f "$f"
}
parar painel-server
parar painel-bridge

# 3. Sobe servidor e bridge (a bridge só se o arquivo existir)
(cd "$PIXEL_AGENTS_DIR"; nohup node dist/cli.js --port "$PORT" >"$ST/painel-server.log" 2>&1 & echo $! >"$ST/painel-server.pid")
if [ -f "$PIXEL_AGENTS_DIR/scripts/opencode-bridge.mjs" ]; then
  (cd "$PIXEL_AGENTS_DIR"; nohup node scripts/opencode-bridge.mjs >"$ST/painel-bridge.log" 2>&1 & echo $! >"$ST/painel-bridge.pid")
fi

# 4. Espera o painel responder (até 30 s)
up=0
for _ in $(seq 30); do
  if curl -fsS -o /dev/null "http://127.0.0.1:$PORT/" 2>/dev/null; then up=1; break; fi
  sleep 1
done
[ "$up" = 1 ] || { echo "Erro: o painel não respondeu em 30 s. Veja $ST/painel-server.log" >&2; exit 1; }

# 5. PC: aba nova sem cache (o token não vai para o terminal)
if [ -f "$ST/standalone-token" ]; then
  xdg-open "http://127.0.0.1:$PORT/?token=$(cat "$ST/standalone-token")&v=$(date +%s)" >/dev/null 2>&1 &
fi

# 6. TV: limpa o app e abre. Sem aparelho adb, pula a TV sem falhar
tv_ok=0
if [ -n "$TV" ]; then adb connect "$TV" >/dev/null 2>&1 || true; ADB=(adb -s "$TV"); else ADB=(adb); fi
if "${ADB[@]}" get-state >/dev/null 2>&1; then
  "${ADB[@]}" reverse "tcp:$PORT" "tcp:$PORT"
  "${ADB[@]}" shell pm clear br.local.tvpainel
  "${ADB[@]}" shell monkey -p br.local.tvpainel -c android.intent.category.LEANBACK_LAUNCHER 1 >/dev/null 2>&1
  tv_ok=1
fi

# 7. Resultado
echo "PC ok: painel reiniciado em http://127.0.0.1:$PORT"
if [ "$tv_ok" = 1 ]; then echo "TV ok: app limpo e aberto"; else echo "TV pulada: nenhum aparelho adb"; fi
