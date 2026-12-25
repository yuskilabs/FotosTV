package com.yuskilabs.fotostv;

import android.app.Notification;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.net.wifi.WifiManager;
import android.os.IBinder;
import android.os.PowerManager;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/** Servicio en primer plano que va leyendo en segundo plano dónde se hizo cada foto y poniéndole nombre al lugar. */
public class GeoService extends Service {
    private static volatile boolean alive;
    private PowerManager.WakeLock wl;
    private WifiManager.WifiLock wf;

    static volatile boolean nudge;   // «reintentar nombres»: no esperar los 2 minutos entre pasadas

    static void start(Context c) {
        nudge = true;
        if (alive || GeoIndex.paused(c) || VideoGate.scanStopped()) return;
        try { c.getApplicationContext().startService(new Intent(c.getApplicationContext(), GeoService.class)); }
        catch (Throwable ignored) { }
    }

    @Override public IBinder onBind(Intent i) { return null; }

    @Override public int onStartCommand(Intent i, int flags, int id) {
        if (alive) return START_STICKY;
        alive = true;
        try {
            Notification n = new Notification.Builder(this).setSmallIcon(R.drawable.icon)
                    .setContentTitle("FotosTV").setContentText("Buscando dónde se hizo cada foto").setOngoing(true).build();
            startForeground(4711, n);
        } catch (Throwable ignored) { }
        try {
            wl = ((PowerManager) getSystemService(POWER_SERVICE)).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "fotostv:geo");
            wl.setReferenceCounted(false);
            wl.acquire(10L * 60 * 60 * 1000);
            wf = ((WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE)).createWifiLock(WifiManager.WIFI_MODE_FULL, "fotostv:geo");
            wf.setReferenceCounted(false);
            wf.acquire();
        } catch (Throwable ignored) { }
        new Thread(new Runnable() {
            public void run() {
                try { work(); } catch (Throwable ignored) { }
                finish();
            }
        }, "geo-index").start();
        return START_STICKY;
    }

    private void finish() {
        alive = false;
        GeoIndex.running = 0;
        try { if (wl != null && wl.isHeld()) wl.release(); } catch (Throwable ignored) { }
        try { if (wf != null && wf.isHeld()) wf.release(); } catch (Throwable ignored) { }
        try { stopForeground(true); } catch (Throwable ignored) { }
        stopSelf();
    }

    private boolean stop() { return GeoIndex.paused(this) || VideoGate.scanStopped(); }

    private void work() throws Exception {
        final Context c = this;
        final GeoIndex g = GeoIndex.get(c);
        int idle = 0, stuck = 0, before = -1;
        HashMap<String, Integer> fails = new HashMap<String, Integer>();
        while (!stop()) {
            nudge = false;
            List<Item> all = new ArrayList<Item>();
            GeoIndex.allItems(c, all);
            GeoIndex.total = all.size();
            HashSet<String> known = g.known();
            final List<Item> todo = new ArrayList<Item>();
            for (Item x : all) if (!known.contains(x.key())) todo.add(x);

            // por tandas de 400 fotos: primero las coordenadas (de una en una) y luego el nombre de los sitios nuevos,
            // así «Lugares» se va llenando desde el principio
            HashSet<String> skip = new HashSet<String>();
            HashMap<String, String> poor = new HashMap<String, String>();
            boolean lost = false;
            for (int from = 0; from < todo.size() && !stop(); from += 400) {
                lost |= readGps(c, g, todo.subList(from, Math.min(todo.size(), from + 400)));
                nameCells(c, g, skip, poor);
                idle = 0;
            }
            if (todo.isEmpty()) nameCells(c, g, skip, poor);
            if (stop()) break;
            // zonas a las que el servidor de nombres contesta tres veces sin nada mejor (mar, descampado…): se quedan con lo
            // que haya o como «Sin nombre», para que no estén pendientes eternamente. Sin red no cuentan.
            for (Map.Entry<String, String> e : poor.entrySet()) {
                String cell = e.getKey();
                int n = fails.containsKey(cell) ? fails.get(cell) + 1 : 1;
                fails.put(cell, n);
                if (n >= 3) { g.setPlace(cell, e.getValue().length() > 0 ? e.getValue() : "Sin nombre"); skip.remove(cell); fails.remove(cell); }
            }
            // todo al día: se vuelve a mirar cada hora por si hay fotos nuevas; tras unas pasadas sin novedades, se acaba
            if (!todo.isEmpty() || !skip.isEmpty()) {
                // si pasada tras pasada no se avanza nada (sin internet), se deja: vuelve a empezar al abrir la app
                int left = todo.size() * 10000 + skip.size();
                stuck = left == before ? stuck + 1 : 0;
                before = left;
                if (stuck >= 5) break;
                for (int w = lost ? 600 : skip.isEmpty() ? 1 : 120; w > 0 && !nudge && !stop(); w--) Thread.sleep(1000);
                continue;
            }
            if (++idle >= 2) break;
            Thread.sleep(1000);
        }
    }

    private final HashMap<String, Integer> gpsFails = new HashMap<String, Integer>();

    /** Lee las coordenadas de esas fotos. true si alguna no se ha podido mirar por la red (queda pendiente, no «sin ubicación»). */
    private boolean readGps(final Context c, final GeoIndex g, final List<Item> todo) throws InterruptedException {
        try { MetaFetcher.detectVideos(c, todo); } catch (Throwable ignored) { }     // saber cuáles son vídeos, para no descargarlos
        final java.util.Set<String> lost = java.util.Collections.synchronizedSet(new HashSet<String>());
        final AtomicInteger read = new AtomicInteger();
        final AtomicInteger next = new AtomicInteger(), fails = new AtomicInteger();
        Thread[] ts = new Thread[1];             // de una en una: sin prisa y sin cargar a Google
        for (int t = 0; t < ts.length; t++) {
            ts[t] = new Thread(new Runnable() {
                public void run() {
                    int i;
                    while (!stop() && (i = next.getAndIncrement()) < todo.size()) {
                        Item it = todo.get(i);
                        try {
                            double[] r = MetaFetcher.cachedGps(c, it);
                            Boolean vid = MetaFetcher.cachedVideo(c, it);
                            String[] cam = new String[1];
                            if (r == null && !(vid != null && vid.booleanValue())) r = MetaFetcher.quickGps(it, cam);
                            if (cam[0] != null) g.putCam(it.key(), cam[0]);   // de paso, la cámara (para filtrar y para las estadísticas)
                            if (r == null || Double.isNaN(r[0])) {
                                boolean[] net = new boolean[1];
                                // foto con EXIF pero sin ubicación: basta la ficha de Google; si no, lectura completa (vídeos, Live Photos…)
                                double[] f = r != null ? MetaFetcher.cardGps(it, net) : MetaFetcher.exif(c, it, net);
                                if (f == null) f = new double[]{Double.NaN, Double.NaN};
                                if (net[0]) { lost.add(it.key()); throw new java.io.IOException("sin red"); }
                                r = Double.isNaN(f[0]) ? new double[]{Double.NaN, Double.NaN} : new double[]{f[0], f[1]};
                            }
                            g.put(it.key(), r[0], r[1], !Double.isNaN(r[0]));
                            if (!Double.isNaN(r[0]) && MetaFetcher.cachedGps(c, it) == null) MetaFetcher.storeGps(c, it, r[0], r[1], 0);
                            fails.set(0);
                            read.incrementAndGet();
                        } catch (Throwable e) {
                            if (fails.incrementAndGet() > 5) {      // sin red: espera un poco
                                try { Thread.sleep(60000); } catch (InterruptedException ignored) { }
                                fails.set(0);
                            }
                        }
                    }
                }
            }, "geo-gps-" + t);
            ts[t].start();
        }
        for (Thread t : ts) t.join();
        // una foto que falla una y otra vez mientras las demás se leen bien no es cosa de la red: se deja para dentro de una semana
        if (read.get() > 0) for (String k : new ArrayList<String>(lost)) {
            int n = gpsFails.containsKey(k) ? gpsFails.get(k) + 1 : 1;
            gpsFails.put(k, n);
            if (n >= 4) { g.put(k, 0, 0, false); lost.remove(k); gpsFails.remove(k); }
        }
        return !lost.isEmpty();
    }

    /**
     * Pone nombre a las casillas de 0,01° que aún no lo tienen; las que fallan se anotan en skip y, si el servidor ha contestado
     * pero sin un nombre completo, en poor (con lo que haya). Tras varios fallos de red seguidos lo deja para la próxima vuelta.
     */
    private void nameCells(Context c, GeoIndex g, HashSet<String> skip, HashMap<String, String> poor) throws InterruptedException {
        String[] cell;
        int down = 0;
        while (!stop() && down < 5 && (cell = g.nextCell(skip)) != null) {
            double lat = Double.parseDouble(cell[1]), lon = Double.parseDouble(cell[2]);
            boolean[] info = new boolean[2];
            boolean cached = MetaFetcher.placeCached(c, lat, lon) != null;
            String p = MetaFetcher.place(c, lat, lon, info);
            if (p != null && p.length() > 0 && info[1]) g.setPlace(cell[0], p);
            else {
                skip.add(cell[0]);
                if (info[0]) poor.put(cell[0], p == null ? "" : p);
            }
            down = info[0] ? 0 : down + 1;
            if (!cached || !info[1]) Thread.sleep(1100);        // educación con el servidor de nombres
        }
    }

    @Override public void onDestroy() { alive = false; super.onDestroy(); }
}
