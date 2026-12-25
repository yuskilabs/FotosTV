package com.yuskilabs.fotostv;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.Date;
import java.util.Iterator;
import java.util.Locale;
import java.util.TreeMap;

/**
 * Cuentas de lo que esta tele pide a Google Fotos, por días (Ajustes → Diagnóstico): vídeos, intentos, megas y respuestas con error.
 * Sirve para saber cuánto se había descargado si Google pone un límite. Se guardan los últimos 14 días y los 10 últimos límites.
 */
final class Traffic {
    private static final int DAYS = 14, LIMITS = 10, LOG = 100;
    private static final long HOUR = 3600000L;

    /** Quién pide el vídeo en este hilo: «pase», «mano» (lo ha abierto el usuario) o «ficha». */
    static final ThreadLocal<String> WHO = new ThreadLocal<String>();

    /** Los últimos vídeos pedidos, uno por línea, lo más reciente al final. */
    private static final java.util.ArrayList<String> log = new java.util.ArrayList<String>();
    private static final ThreadLocal<String> LINE = new ThreadLocal<String>();     // la línea del vídeo que baja este hilo

    private static Context app;
    private static JSONObject days;
    private static long savedAt;
    private static final ArrayDeque<Long> lastVideo = new ArrayDeque<Long>(), lastAll = new ArrayDeque<Long>();

    private Traffic() { }

    static synchronized void init(Context c) {
        app = c.getApplicationContext();
        try { days = new JSONObject(Prefs.meta(app).getString("dlDays", "{}")); } catch (Exception e) { days = new JSONObject(); }
        log.clear();
        for (String l : Prefs.meta(app).getString("dlLog", "").split("\n")) if (l.length() > 0) log.add(l);
    }

    private static String day(long now) { return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date(now)); }

    private static JSONObject today() throws Exception {
        String k = day(System.currentTimeMillis());
        JSONObject o = days.optJSONObject(k);
        if (o == null) { o = new JSONObject(); days.put(k, o); }
        return o;
    }

    private static void add(JSONObject o, String k, long n) throws Exception { o.put(k, o.optLong(k, 0) + n); }

    private static void save(boolean now) {
        long t = System.currentTimeMillis();
        if (app == null || (!now && Math.abs(t - savedAt) < 20000)) return;
        savedAt = t;
        TreeMap<String, Boolean> ks = new TreeMap<String, Boolean>();
        for (Iterator<String> i = days.keys(); i.hasNext(); ) ks.put(i.next(), true);
        while (ks.size() > DAYS) days.remove(ks.pollFirstEntry().getKey());
        Prefs.meta(app).edit().putString("dlDays", days.toString()).putString("dlLog", android.text.TextUtils.join("\n", log)).apply();
    }

    private static int recent(ArrayDeque<Long> q, long now) {
        while (!q.isEmpty() && now - q.peekFirst() > HOUR) q.pollFirst();
        return q.size();
    }

    /** Una petición a Google Fotos y cómo ha contestado. */
    static synchronized void asked(String url, int code) {
        if (days == null) return;
        try {
            long now = System.currentTimeMillis();
            boolean video = FxLogic.isVideoUrl(url);
            JSONObject o = today();
            add(o, video ? "v" : url.endsWith("=d") ? "o" : url.contains("googleusercontent") ? "p" : "w", 1);
            if (code != 200 && code != 206) add(o, (video ? "v" : "x") + code, 1);
            recent(lastAll, now);
            lastAll.add(now);
            if (video) {
                recent(lastVideo, now);
                lastVideo.add(now);
                int q = url.lastIndexOf('=');
                String l = new SimpleDateFormat("dd/MM HH:mm:ss", Locale.getDefault()).format(new Date(now)) + "  " + who() + " · vídeo "
                        + Integer.toHexString(url.substring(0, q).hashCode()) + " · " + url.substring(q + 1) + " · código " + code;
                log.add(l);
                while (log.size() > LOG) log.remove(0);
                LINE.set(l);
            }
            save(video);
        } catch (Exception ignored) { }
    }

    /** Fin de una descarga de vídeo: bytes bajados y si llegó entero. */
    static synchronized void video(long bytes, boolean whole) {
        if (days == null || bytes <= 0) return;
        try {
            JSONObject o = today();
            add(o, "b", bytes);
            add(o, whole ? ("pase".equals(WHO.get()) ? "okp" : "okm") : "part", 1);
            int i = log.lastIndexOf(LINE.get());
            if (i >= 0) log.set(i, log.get(i) + " · " + (bytes + 524288) / 1048576 + " MB" + (whole ? "" : ", a medias"));
            LINE.remove();
            save(true);
        } catch (Exception ignored) { }
    }

    private static String who() {
        String w = WHO.get();
        return "pase".equals(w) ? "del pase" : "ficha".equals(w) ? "para su ficha" : "a mano";
    }

    /** Registro de los últimos vídeos pedidos, lo más reciente arriba. */
    static synchronized String videoLog() {
        if (log.isEmpty()) return "Todavía ninguno.\n";
        StringBuilder sb = new StringBuilder();
        for (int i = log.size() - 1; i >= 0; i--) sb.append(log.get(i)).append('\n');
        return sb.toString();
    }

    /** Se ha abierto un vídeo solo para leer su ficha. */
    static synchronized void card() {
        if (days == null) return;
        try { add(today(), "f", 1); save(true); } catch (Exception ignored) { }
    }

    /** Google ha puesto un límite: se guarda con todo el detalle. Devuelve el texto. */
    static synchronized String limited(String url, int code, String retry, long until) {
        long now = System.currentTimeMillis();
        String what = FxLogic.isVideoUrl(url) ? "un vídeo (" + url.substring(url.lastIndexOf('=') + 1) + ", " + who() + ")"
                : url.endsWith("=d") ? "los datos de una foto" : url.contains("googleusercontent") ? "una imagen" : "una página de álbum";
        String s = "código " + code + " al pedir " + what
                + (retry != null && retry.length() > 0 ? "; Google pide esperar: " + retry : "")
                + ". En la última hora: " + recent(lastVideo, now) + " peticiones de vídeo y " + recent(lastAll, now) + " en total. Ese día: "
                + (days == null ? "" : line(days.optJSONObject(day(now)))) + ". En pausa hasta " + when(until);
        if (app != null) {
            try {
                JSONArray a = new JSONArray(Prefs.meta(app).getString("dlLimits", "[]")), b = new JSONArray();
                b.put(when(now) + "  " + s);
                for (int i = 0; i < a.length() && i < LIMITS - 1; i++) b.put(a.get(i));
                Prefs.meta(app).edit().putString("dlLimits", b.toString()).commit();
            } catch (Exception ignored) { }
        }
        return s;
    }

    private static String when(long t) { return new SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(new Date(t)); }

    private static String line(JSONObject o) {
        if (o == null) return "nada";
        StringBuilder err = new StringBuilder();
        TreeMap<String, Long> es = new TreeMap<String, Long>();
        for (Iterator<String> i = o.keys(); i.hasNext(); ) {
            String k = i.next();
            if (k.matches("[vx]\\d+")) es.put(k.substring(1), (es.containsKey(k.substring(1)) ? es.get(k.substring(1)) : 0L) + o.optLong(k));
        }
        for (java.util.Map.Entry<String, Long> e : es.entrySet()) err.append(err.length() > 0 ? ", " : "").append(e.getKey()).append(" (").append(e.getValue()).append(")");
        return FxLogic.trafficLine(o.optLong("okp"), o.optLong("okm"), o.optLong("part"), o.optLong("f"), o.optLong("v"), o.optLong("b"),
                o.optLong("o"), o.optLong("p"), o.optLong("w"), err.toString());
    }

    /** Resumen para Diagnóstico: estado de ahora, límites que ha puesto Google y cuentas por día. */
    static synchronized String report() {
        if (app == null || days == null) return "";
        save(true);
        SharedPreferences m = Prefs.meta(app);
        StringBuilder sb = new StringBuilder("DESCARGAS DE GOOGLE FOTOS EN ESTA TELE\n");
        sb.append(VideoGate.state()).append('\n');
        try {
            JSONArray a = new JSONArray(m.getString("dlLimits", "[]"));
            sb.append(a.length() == 0 ? "Límites de Google: ninguno.\n" : "Límites de Google:\n");
            for (int i = 0; i < a.length(); i++) sb.append("  ").append(a.getString(i)).append('\n');
        } catch (Exception ignored) { }
        TreeMap<String, JSONObject> ks = new TreeMap<String, JSONObject>(java.util.Collections.reverseOrder());
        for (Iterator<String> i = days.keys(); i.hasNext(); ) { String k = i.next(); ks.put(k, days.optJSONObject(k)); }
        if (ks.isEmpty()) sb.append("Todavía no hay cuentas.\n");
        for (java.util.Map.Entry<String, JSONObject> e : ks.entrySet()) {
            String k = e.getKey();
            sb.append(k.substring(8)).append('/').append(k.substring(5, 7)).append("  ").append(line(e.getValue())).append('\n');
        }
        return sb.toString();
    }
}
