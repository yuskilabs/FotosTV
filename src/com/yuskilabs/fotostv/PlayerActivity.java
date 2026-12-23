package com.yuskilabs.fotostv;

import android.app.Activity;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.WindowManager;
import android.widget.FrameLayout;

/** Pantalla completa desde el explorador: visor manual o pase automático de un álbum. */
public class PlayerActivity extends Activity {
    private Slideshow show;
    private String guestId;
    private final android.os.Handler gh = new android.os.Handler();
    private final Runnable timerEnd = new Runnable() { public void run() { Session.markClosed(PlayerActivity.this); finish(); } };   // temporizador (función extra)
    private final Runnable guestCheck = new Runnable() {
        public void run() {
            if (guestId == null) return;
            Guest.purgeExpired(PlayerActivity.this);
            if (Guest.find(PlayerActivity.this, guestId) == null) { finish(); return; }
            gh.postDelayed(this, 20000);
        }
    };

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if (Session.items == null || Session.items.isEmpty()) { finish(); return; }
        Slideshow.Config cfg = new Slideshow.Config();
        cfg.items = Session.items;
        cfg.order = Session.order;
        cfg.manual = Session.manual;
        cfg.startKey = Session.startKey;
        cfg.guest = Session.guest;
        guestId = Session.guest ? Session.guestId : null;
        cfg.hint = cfg.manual
                ? "\u25C0 \u25B6 cambiar foto    OK pase automático    \u25B2 ocultar    \u25BC información    Atrás: mosaico"
                : "\u25C0 \u25B6 cambiar foto    OK pausa    \u25B2 ocultar    \u25BC información    Atrás: mosaico";
        if (cfg.guest) cfg.hint = cfg.manual
                ? "\u25C0 \u25B6 cambiar foto    OK pase automático    \u25BC información    Atrás: mosaico"
                : "\u25C0 \u25B6 cambiar foto    OK pausa    \u25BC información    Atrás: mosaico";
        FrameLayout root = new FrameLayout(this);
        setContentView(root);
        show = new Slideshow(this, root, true, cfg);
    }

    @Override protected void onResume() {
        super.onResume();
        if (guestId != null) { gh.removeCallbacks(guestCheck); guestCheck.run(); if (isFinishing()) return; }
        if (show != null) show.start();
        Session.playerOn = true;
        gh.removeCallbacks(timerEnd);
        if (Extras.num(this, Extras.TIMER) > 0) gh.postDelayed(timerEnd, Extras.num(this, Extras.TIMER) * 60000L);
        if (Music.enabled(this, false)) {
            if (!askedMusic && "folder".equals(Music.mode(this)) && android.os.Build.VERSION.SDK_INT >= 23 && checkSelfPermission(android.Manifest.permission.READ_EXTERNAL_STORAGE) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                askedMusic = true;          // una sola vez: si se niega, el pase sigue sin música
                requestPermissions(new String[]{android.Manifest.permission.READ_EXTERNAL_STORAGE}, 7);
            } else Music.start(this);
        }
    }

    private boolean askedMusic;

    @Override public void onRequestPermissionsResult(int code, String[] perms, int[] res) {
        if (code == 7 && Music.enabled(this, false)) Music.start(this);
    }

    @Override protected void onPause() {
        Session.playerOn = false;
        Music.stop();
        gh.removeCallbacks(guestCheck);
        gh.removeCallbacks(timerEnd);
        if (show != null) {
            String k = show.currentKey();
            if (k != null) Session.lastKey = k;
            show.stop();
        }
        super.onPause();
    }

    @Override public boolean dispatchKeyEvent(KeyEvent e) {
        if (show == null) return super.dispatchKeyEvent(e);
        int k = e.getKeyCode();
        boolean down = e.getAction() == KeyEvent.ACTION_DOWN && e.getRepeatCount() == 0;
        if (show.infoOpen()) {                                      // ficha abierta: Atrás vuelve al pase; las flechas y OK mueven y pulsan sus botones
            int kc = e.getKeyCode();
            if (kc == KeyEvent.KEYCODE_BACK || kc == KeyEvent.KEYCODE_ESCAPE) {
                if (e.getAction() == KeyEvent.ACTION_DOWN && !show.infoBack()) show.closeInfo();
                return true;
            }
            return super.dispatchKeyEvent(e);
        }
        if (Slideshow.isNavKey(k)) {
            if (down) show.onKey(k);
            return true;
        }
        return super.dispatchKeyEvent(e);                     // Atrás vuelve al mosaico
    }
}
