package com.yuskilabs.fotostv;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Freno de las descargas a Google Fotos. Si Google contesta que hay demasiadas peticiones, la app deja de pedir vídeos (y de
 * revisar ubicaciones y cámaras) durante horas en vez de insistir. Los vídeos solo se abren para verlos o al pedir su
 * ficha, y el pase puede llevar un tope de vídeos nuevos al día.
 */
final class VideoGate {
    static final String MSG = "Google ha limitado los vídeos. Prueba de nuevo más tarde.";
    /** Con «pocos vídeos», los nuevos que el pase y el salvapantallas pueden descargar al día en esta tele. Los guardados no cuentan. */
    static final int PASE_PER_DAY = 5;
    /** El límite que Google puso el 25-12-2026 dura 24 h: hasta las 10:00 del día siguiente el pase no descarga ninguno. */
    private static final long PASE_FROM = 1798275600000L;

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
    static synchronized void answered(String url, int code, String type, String retry) {
        if (!FxLogic.isGooglePhoto(url)) return;
        Traffic.asked(url, code);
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
        Diag.i("vídeo", "Google está limitando las descargas: " + Traffic.limited(url, code, retry, until));
    }

    /** ¿Puede el pase descargar vídeos ahora? No, si Google los ha limitado. */
    static boolean paseOpen() { return !blocked() && System.currentTimeMillis() >= PASE_FROM; }

    /** Con «pocos vídeos», ¿queda alguno nuevo por descargar hoy? */
    static synchronized boolean paseRoom() {
        Context c = app;
        if (c == null || !paseOpen()) return false;
        SharedPreferences m = Prefs.meta(c);
        return FxLogic.paseRoom(m.getLong("paseDay", 0), m.getInt("paseN", 0), today(System.currentTimeMillis()), PASE_PER_DAY);
    }

    /** Gasta uno de los vídeos nuevos del día; false si ya no quedan. */
    static synchronized boolean takePase() {
        if (!paseRoom()) return false;
        SharedPreferences m = Prefs.meta(app);
        long d = today(System.currentTimeMillis());
        int n = m.getLong("paseDay", 0) == d ? m.getInt("paseN", 0) : 0;
        m.edit().putLong("paseDay", d).putInt("paseN", n + 1).commit();
        return true;
    }

    /** Cómo está el freno ahora, para Diagnóstico. */
    static String state() {
        Context c = app;
        if (c == null) return "";
        String s = blocked() ? "Vídeos en pausa hasta " + new java.text.SimpleDateFormat("dd/MM HH:mm", java.util.Locale.getDefault()).format(new java.util.Date(videoUntil)) + "."
                : "Vídeos sin límite de Google.";
        String m = !Prefs.video(c) ? "none" : Extras.str(c, Extras.PASE_VID, "few");
        SharedPreferences p = Prefs.meta(c);
        int n = p.getLong("paseDay", 0) == today(System.currentTimeMillis()) ? p.getInt("paseN", 0) : 0;
        return s + " En el pase: " + ("none".equals(m) ? "solo fotos." : "all".equals(m) ? "todos los vídeos." : "pocos vídeos, " + n + " de " + PASE_PER_DAY + " nuevos hoy.");
    }

    private static long today(long now) { return FxLogic.dayKey(now, java.util.TimeZone.getDefault()); }
}
