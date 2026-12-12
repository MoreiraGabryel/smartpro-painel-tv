package br.local.tvpainel;

import android.app.Activity;
import android.graphics.Color;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.Gravity;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Writer;
import java.net.HttpURLConnection;
import java.net.URL;
import org.mozilla.geckoview.GeckoRuntime;
import org.mozilla.geckoview.GeckoRuntimeSettings;
import org.mozilla.geckoview.GeckoSession;
import org.mozilla.geckoview.GeckoView;

/**
 * Painel Time: somente exibicao. Health-check a cada 2 s no painel; reconecta sozinho.
 * Extras opcionais (usados só nas medicoes; sem extras = configuracao de producao):
 * url (str), fw/fh (int: tamanho fixo do SurfaceView interno), yaml (str: prefs do Gecko),
 * dens (str: displayDensityOverride), fission (str true/false), iso (int: isolamento de conteudo).
 */
public class GeckoMain extends Activity {
    static final String TAG = "TVPT";
    static final String DEFAULT_URL = "http://127.0.0.1:3100/";
    static final int HEALTH_MS = 2000;
    static GeckoRuntime runtime;

    private final Handler h = new Handler(Looper.getMainLooper());
    private GeckoView gv;
    private GeckoSession session;
    private TextView status;
    private boolean online;
    private String target;
    private Thread watchdog;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        target = getIntent().getStringExtra("url") == null ? DEFAULT_URL : getIntent().getStringExtra("url");
        if (runtime == null) runtime = GeckoRuntime.create(getApplicationContext(), settings());

        gv = new GeckoView(this);
        status = new TextView(this);
        status.setText("aguardando painel...");
        status.setTextSize(40);
        status.setTextColor(Color.WHITE);
        status.setBackgroundColor(Color.BLACK);
        status.setGravity(Gravity.CENTER);
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);
        root.addView(gv, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        root.addView(status, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        lockTag = new TextView(this);
        lockTag.setText("ARRASTO TRAVADO");
        lockTag.setTextSize(24);
        lockTag.setTextColor(Color.WHITE);
        lockTag.setBackgroundColor(0xCC000000);
        lockTag.setVisibility(View.GONE);
        root.addView(lockTag, new FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.START));
        setContentView(root);
        immersive();
        newSession();

        final int fw = getIntent().getIntExtra("fw", 0), fh = getIntent().getIntExtra("fh", 0);
        if (fw > 0 && fh > 0) gv.post(new Runnable() { public void run() { fixSurface(gv, fw, fh); } });

        watchdog = new Thread(new Runnable() {
            public void run() {
                while (!Thread.currentThread().isInterrupted()) {
                    final boolean ok = probe(target);
                    h.post(new Runnable() {
                        public void run() {
                            if (ok && !online) { online = true; Log.i(TAG, "ONLINE " + System.currentTimeMillis()); session.loadUri(target); }
                            else if (!ok && online) { online = false; Log.i(TAG, "OFFLINE " + System.currentTimeMillis()); status.setVisibility(View.VISIBLE); }
                            else if (!ok) status.setVisibility(View.VISIBLE);
                        }
                    });
                    try { Thread.sleep(HEALTH_MS); } catch (InterruptedException ie) { return; }
                }
            }
        }, "health-check");
        watchdog.setDaemon(true);
        watchdog.start();
        Log.i(TAG, "LOAD " + target);
    }

    private GeckoRuntimeSettings settings() {
        GeckoRuntimeSettings.Builder sb = new GeckoRuntimeSettings.Builder().consoleOutput(true);
        // Padrao de producao: composicao do Gecko por CPU (medido: 3,9 -> 12,5 fps). Medicao A0 = --es yaml 'prefs: {}'.
        String y = getIntent().getStringExtra("yaml");
        if (y == null) y = "prefs: {layers.acceleration.disabled: true, media.autoplay.default: 0, media.autoplay.blocking_policy: 0, media.autoplay.block-webaudio: false}"; // autoplay liberado: sons de status do painel tocam sem toque previo
        File f = new File(getFilesDir(), "gv-config.yaml");
        try (Writer w = new FileWriter(f)) { w.write(y); } catch (IOException e) { Log.w(TAG, "YAML_FAIL " + e); }
        sb.configFilePath(f.getAbsolutePath());
        String d = getIntent().getStringExtra("dens");
        if (d != null) sb.displayDensityOverride(Float.parseFloat(d));
        String fis = getIntent().getStringExtra("fission");
        if (fis != null) sb.fissionEnabled(Boolean.parseBoolean(fis));
        GeckoRuntimeSettings s = sb.build();
        int iso = getIntent().getIntExtra("iso", -1);
        if (iso >= 0) s.setWebContentIsolationStrategy(iso);
        return s;
    }

    private void newSession() {
        final GeckoSession s = new GeckoSession();
        s.setProgressDelegate(new GeckoSession.ProgressDelegate() {
            @Override
            public void onPageStop(GeckoSession x, boolean success) {
                Log.i(TAG, "PAGE_STOP " + System.currentTimeMillis() + " ok=" + success);
                if (online && success) status.setVisibility(View.GONE);
            }
        });
        s.setContentDelegate(new GeckoSession.ContentDelegate() {
            @Override
            public void onCrash(final GeckoSession x) {
                Log.i(TAG, "CONTENT_CRASH " + System.currentTimeMillis());
                h.post(new Runnable() {
                    public void run() {
                        // sessao com processo de conteudo morto: troca por uma nova; o health-check recarrega
                        if (session == x) { x.close(); online = false; status.setVisibility(View.VISIBLE); newSession(); }
                    }
                });
            }
            @Override
            public void onKill(GeckoSession x) { Log.i(TAG, "CONTENT_KILL " + System.currentTimeMillis()); }
        });
        s.open(runtime);
        session = s;
        gv.setSession(s);
    }

    private static boolean probe(String u) {
        try {
            HttpURLConnection c = (HttpURLConnection) new URL(u).openConnection();
            c.setConnectTimeout(2000);
            c.setReadTimeout(2000);
            int code = c.getResponseCode();
            c.disconnect();
            return code > 0;
        } catch (Exception e) {
            return false;
        }
    }

    private static void fixSurface(ViewGroup vg, int w, int h) {
        for (int i = 0; i < vg.getChildCount(); i++) {
            View c = vg.getChildAt(i);
            if (c instanceof SurfaceView) {
                ((SurfaceView) c).getHolder().setFixedSize(w, h);
                Log.i(TAG, "FIXED_SURFACE " + w + "x" + h);
            } else if (c instanceof ViewGroup) {
                fixSurface((ViewGroup) c, w, h);
            }
        }
    }

    private void immersive() {
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) immersive();
    }

    // Controle remoto: volume mexe no volume de midia; DPAD cima/baixo = zoom +/- do painel;
    // OK/ENTER = play/pausa do player (toque sintetico, tambem libera o audio). Demais teclas (BACK etc.) ignoradas.
    // Toques reais continuam ignorados (dispatchTouchEvent).
    // Coordenadas fracionarias do painel 1280x720: + (42,43), - (42,108), play (755,668).
    static final float PLUS_X = 42f / 1280, PLUS_Y = 43f / 720, MINUS_Y = 108f / 720, PLAY_X = 755f / 1280, PLAY_Y = 668f / 720;
    static final int ZOOM_REPEAT_MS = 250;
    private long lastZoomMs;

    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        if (e.getAction() != KeyEvent.ACTION_DOWN) return true;
        AudioManager am = (AudioManager) getSystemService(AUDIO_SERVICE);
        switch (e.getKeyCode()) {
            case KeyEvent.KEYCODE_VOLUME_UP: am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, AudioManager.FLAG_SHOW_UI); break;
            case KeyEvent.KEYCODE_VOLUME_DOWN: am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_LOWER, AudioManager.FLAG_SHOW_UI); break;
            case KeyEvent.KEYCODE_VOLUME_MUTE: am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_TOGGLE_MUTE, AudioManager.FLAG_SHOW_UI); break;
            case KeyEvent.KEYCODE_DPAD_UP: zoom(PLUS_X, PLUS_Y, e); break;
            case KeyEvent.KEYCODE_DPAD_DOWN: zoom(PLUS_X, MINUS_Y, e); break;
            case KeyEvent.KEYCODE_DPAD_CENTER:
            case KeyEvent.KEYCODE_ENTER: if (e.getRepeatCount() == 0) tap(PLAY_X, PLAY_Y); break;
        }
        return true;
    }

    private void zoom(float fx, float fy, KeyEvent e) {
        long now = SystemClock.uptimeMillis();
        if (e.getRepeatCount() > 0 && now - lastZoomMs < ZOOM_REPEAT_MS) return;
        lastZoomMs = now;
        tap(fx, fy);
    }

    // Toque sintetico (DOWN + UP 60 ms depois) direto no GeckoView, nas coordenadas relativas ao tamanho da view.
    private void tap(float fx, float fy) {
        final float x = gv.getWidth() * fx, y = gv.getHeight() * fy;
        final long t = SystemClock.uptimeMillis();
        MotionEvent down = MotionEvent.obtain(t, t, MotionEvent.ACTION_DOWN, x, y, 0);
        gv.onTouchEvent(down);
        down.recycle();
        h.postDelayed(new Runnable() {
            public void run() {
                MotionEvent up = MotionEvent.obtain(t, SystemClock.uptimeMillis(), MotionEvent.ACTION_UP, x, y, 0);
                gv.onTouchEvent(up);
                up.recycle();
            }
        }, 60);
    }

    // Mouse (controle IR no modo mouse do sistema) vira toque sintetico no GeckoView, como um dedo:
    // clique curto = toque (play, volume, +/-); segurar OK >= 600 ms trava o arrasto (o ponteiro arrasta
    // o painel ate o proximo clique). Toque real na tela continua ignorado.
    static final long LONG_PRESS_MS = 600;
    private boolean btn, down, locked, moved;
    private long pressMs;
    private TextView lockTag;

    private void mouse(MotionEvent e) {
        int a = e.getActionMasked();
        float x = e.getX(), y = e.getY();
        if ((a == MotionEvent.ACTION_DOWN || a == MotionEvent.ACTION_BUTTON_PRESS) && !btn) {
            btn = true;
            if (down) end(x, y);
            else { pressMs = SystemClock.uptimeMillis(); moved = false; down = true; send(MotionEvent.ACTION_DOWN, x, y); Log.i(TAG, "MOUSE_DOWN"); }
        } else if ((a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_BUTTON_RELEASE) && btn) {
            btn = false;
            if (!down || locked) return;
            if (moved || SystemClock.uptimeMillis() - pressMs < LONG_PRESS_MS) end(x, y);
            else { locked = true; lockTag.setVisibility(View.VISIBLE); Log.i(TAG, "LOCK_ON"); }
        } else if (down && (a == MotionEvent.ACTION_MOVE || a == MotionEvent.ACTION_HOVER_MOVE)) {
            moved = true;
            send(MotionEvent.ACTION_MOVE, x, y);
        }
    }

    private void end(float x, float y) {
        send(MotionEvent.ACTION_UP, x, y);
        down = locked = false;
        lockTag.setVisibility(View.GONE);
        Log.i(TAG, "MOUSE_UP");
    }

    private void send(int action, float x, float y) {
        MotionEvent m = MotionEvent.obtain(pressMs, SystemClock.uptimeMillis(), action, x, y, 0);
        gv.onTouchEvent(m);
        m.recycle();
    }

    @Override public boolean dispatchTouchEvent(MotionEvent e) { if (e.isFromSource(InputDevice.SOURCE_MOUSE)) mouse(e); return true; }
    @Override public boolean dispatchGenericMotionEvent(MotionEvent e) { if (e.isFromSource(InputDevice.SOURCE_MOUSE)) mouse(e); return true; }

    @Override
    protected void onDestroy() {
        if (watchdog != null) watchdog.interrupt();
        super.onDestroy();
    }
}
