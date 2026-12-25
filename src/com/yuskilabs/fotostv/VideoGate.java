package com.yuskilabs.fotostv;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Freno de las descargas a Google Fotos. Si Google contesta que hay demasiadas peticiones, la app deja de pedir vídeos (y de
 * revisar ubicaciones y cámaras) durante horas en vez de insistir. La app no abre vídeos por su cuenta: solo el que
 * se quiere ver, o aquel del que se pide la ficha.
 */
final class VideoGate {
    static final String MSG = "Google ha limitado los vídeos. Prueba de nuevo más tarde.";
    private static volatile Context app;
    private static volatile long videoUntil, scanUntil;
    private static int refused;
    private static String lastRefused = "";

    private VideoGate() { }

    static void init(Context c) {
        app = c.getApplicationContext();
        SharedPreferences m = Prefs.meta(app);
        videoUntil = m.getLong("gateVideo", 0);
        scanUntil = m.getLong("gateScan", 0);
    }

    /** ¿Están parados los vídeos porque Google los ha limitado? */
    static boolean blocked() { return FxLogic.waiting(videoUntil, System.currentTimeMillis()); }

    /** ¿Están paradas las revisiones automáticas de fotos (ubicación y cámara)? */
    static boolean scanStopped() { return FxLogic.waiting(scanUntil, System.currentTimeMillis()); }

    /** Apunta cómo ha contestado Google a esa dirección y, si está limitando, pone el freno. */
    static synchronized void answered(String url, int code, String type) {
        if (!FxLogic.isGooglePhoto(url)) return;
        boolean video = FxLogic.isVideoUrl(url);
        if (video) {
            if (code == 403 || (code == 200 && type != null && type.startsWith("text/html"))) {
                String base = url.substring(0, url.lastIndexOf('='));       // varias calidades del mismo vídeo cuentan como una
                if (!base.equals(lastRefused)) refused++;
                lastRefused = base;
            } else if (code == 200 || code == 206) { refused = 0; lastRefused = ""; }
        }
        long stop = FxLogic.gateStop(code, video ? refused : 0);
        if (stop == 0) return;
        long until = System.currentTimeMillis() + stop;
        refused = 0;
        lastRefused = "";
        videoUntil = Math.max(videoUntil, until);
        if (code == 429) scanUntil = Math.max(scanUntil, until);
        Context c = app;
        if (c != null) Prefs.meta(c).edit().putLong("gateVideo", videoUntil).putLong("gateScan", scanUntil).commit();
        Diag.i("vídeo", "Google está limitando las descargas (" + code + "): en pausa " + stop / 3600000L + " horas");
    }
}
