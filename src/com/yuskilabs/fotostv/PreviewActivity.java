package com.yuskilabs.fotostv;

import android.app.Activity;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.WindowManager;
import android.widget.FrameLayout;

public class PreviewActivity extends Activity {
    private Slideshow show;
    private final android.os.Handler hh = new android.os.Handler();
    private final Runnable stopper = new Runnable() { public void run() { Session.markClosed(PreviewActivity.this); finish(); } };
    private final Runnable timerEnd = new Runnable() { public void run() { Session.markClosed(PreviewActivity.this); finish(); } };   // temporizador (función extra)

    /** El pase abierto solo por inactividad se cierra tras un rato sin tocar el mando (por si la tele está apagada). */
    private void armStop() {
        hh.removeCallbacks(stopper);
        int m = Prefs.autoStopMin(this);
        if (m > 0 && getIntent().getBooleanExtra("auto", false)) hh.postDelayed(stopper, m * 60000L);
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.BLACK));
        FrameLayout root = new FrameLayout(this);
        setContentView(root);
        if (getIntent().getBooleanExtra("auto", false)) {
            // entrada suave cuando se abre solo por inactividad
            root.setAlpha(0f);
            root.animate().alpha(1f).setDuration(1800).start();
        }
        show = new Slideshow(this, root, true);
    }

    @Override public void finish() {
        super.finish();
        overridePendingTransition(0, android.R.anim.fade_out);
    }

    @Override protected void onResume() {
        super.onResume();
        Session.previewOn = true;
        show.start();
        armStop();
        hh.removeCallbacks(timerEnd);
        if (Extras.num(this, Extras.TIMER) > 0) hh.postDelayed(timerEnd, Extras.num(this, Extras.TIMER) * 60000L);
        if (Music.enabled(this, true)) Music.start(this);
    }
    @Override protected void onPause() { Session.previewOn = false; hh.removeCallbacks(stopper); hh.removeCallbacks(timerEnd); show.stop(); Music.stop(); super.onPause(); }

    private boolean eatBackUp;     // Atrás cerró la ficha: al soltarla no debe cerrar la vista previa

    @Override public boolean dispatchKeyEvent(KeyEvent e) {
        int kc0 = e.getKeyCode();
        if (eatBackUp && (kc0 == KeyEvent.KEYCODE_BACK || kc0 == KeyEvent.KEYCODE_ESCAPE)) {
            if (e.getAction() == KeyEvent.ACTION_UP) eatBackUp = false;
            return true;
        }
        if (show.infoOpen()) {                                      // ficha abierta: Atrás vuelve al pase; las flechas y OK mueven y pulsan sus botones
            int kc = e.getKeyCode();
            if (kc == KeyEvent.KEYCODE_BACK || kc == KeyEvent.KEYCODE_ESCAPE) {
                if (e.getAction() == KeyEvent.ACTION_DOWN) { if (!show.infoBack()) show.closeInfo(); eatBackUp = true; }
                return true;
            }
            return super.dispatchKeyEvent(e);
        }
        if (Slideshow.isNavKey(e.getKeyCode())) {
            if (e.getAction() == KeyEvent.ACTION_DOWN && e.getRepeatCount() == 0) { show.onKey(e.getKeyCode()); armStop(); }
            return true;
        }
        if (e.getAction() == KeyEvent.ACTION_UP) finish();
        return true;
    }
}
