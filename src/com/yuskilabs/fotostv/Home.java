package com.yuskilabs.fotostv;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TimeZone;
import org.json.JSONArray;
import org.json.JSONObject;

/** Datos de la pantalla principal: el fondo elegido («Fondo de inicio»), su texto y la tira «Tus álbumes». */
final class Home {
    private Home() { }

    /** Paisajes dibujados (clave guardada en los ajustes, nombre y dibujo). El orden es el del menú. */
    static final String[] ART = {"mar", "sierra", "noche", "nieve", "campo", "lago", "desierto", "faro"};
    static final String[] ART_NAMES = {"Mar", "Sierra", "Noche", "Nieve", "Campo", "Lago", "Desierto", "Faro"};
    private static final int[] ART_RES = {R.drawable.bg_mar, R.drawable.bg_sierra, R.drawable.bg_noche, R.drawable.bg_nieve,
        R.drawable.bg_campo, R.drawable.bg_lago, R.drawable.bg_desierto, R.drawable.bg_faro};
    private static final int MAX_HERO = 12;
    private static final int MAX_BYTES = 5 * 1024 * 1024;

    static class Card {
        String title = "", sub = "", cover = "", go = "";
        boolean off, guest;
    }

    /** Una foto de fondo y su texto. */
    static class Hero {
        Item item;
        String key = "", eyebrow = "", title = "", sub = "";
    }

    static class Data {
        List<Card> cards = new ArrayList<Card>();
        List<Hero> heroes = new ArrayList<Hero>();
        String sum = "";                       // «6 álbumes · 1.451 elementos»
    }

    /** Fondo elegido: memory (un recuerdo o una favorita), day (un paisaje distinto cada día), photo (una foto tuya) o la clave de un paisaje. */
    static String mode(Context c) { return Extras.str(c, Extras.HOME_BG, "memory"); }

    static String modeName(Context c) {
        String m = mode(c);
        if ("day".equals(m)) return "paisaje del día";
        if ("photo".equals(m)) return "tu foto";
        for (int i = 0; i < ART.length; i++) if (ART[i].equals(m)) return ART_NAMES[i].toLowerCase();
        return "un recuerdo";
    }

    /** Paisaje que toca: el elegido o, en los demás casos (también mientras llega la foto), el del día. */
    static int artRes(Context c) {
        int i = java.util.Arrays.asList(ART).indexOf(mode(c));
        return ART_RES[i >= 0 ? i : java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR) % ART.length];
    }

    static int artRes(int i) { return ART_RES[i]; }

    static boolean usesPhoto(Context c) { String m = mode(c); return "memory".equals(m) || "photo".equals(m); }

    // ---- lectura de los álbumes (fuera del hilo de pantalla)
    static Data load(Context c) {
        Data d = new Data();
        for (Guest.G g : Guest.list(c)) {
            AlbumFetcher.AlbumData a = Guest.data(c, g);
            if (a == null) continue;
            Card k = new Card();
            k.guest = true;
            k.title = g.title();
            k.sub = "Quedan " + Guest.left(g.left());
            k.go = "guest:" + g.id;
            if (!a.items.isEmpty()) k.cover = a.items.get(0).url;
            d.cards.add(k);
        }
        Set<String> hid = Prefs.hiddenAll(c), seen = new HashSet<String>();
        List<Item> all = new ArrayList<Item>();
        boolean every = "all".equals(Prefs.albumMode(c));
        int day = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR), n = 0;
        long total = 0;
        for (Prefs.Album al : Prefs.albumsAll(c)) {
            AlbumFetcher.AlbumData a = Prefs.albumCache(c, al.url);
            Card k = new Card();
            n++;
            k.off = !(every || al.show);
            k.go = al.url;
            k.title = al.name.length() > 0 ? al.name : a != null && a.title.length() > 0 ? a.title : "Álbum";
            if (a != null) {
                List<Item> vis = new ArrayList<Item>();
                for (Item x : a.items) {
                    if (hid.contains(x.key())) continue;
                    x.album = k.title;
                    if (x.akey.length() == 0) x.akey = a.key;
                    vis.add(x);
                    if (seen.add(x.key())) { total++; if (!k.off) all.add(x); }
                }
                k.sub = num(vis.size()) + (vis.size() == 1 ? " elemento" : " elementos");
                Item cv = cover(c, al.url, vis, day);
                if (cv != null) k.cover = cv.url;
            } else k.sub = "Sin leer todavía";
            if (k.off) k.sub = "Oculto en el pase";
            d.cards.add(k);
        }
        if (n > 0) d.sum = n + (n == 1 ? " álbum" : " álbumes") + (total > 0 ? "  \u00B7  " + num(total) + " elementos" : "");
        try { heroes(c, d, all, hid); } catch (Throwable t) { Diag.e("fondo de inicio", t); }
        return d;
    }

    static String num(long n) { return String.format(java.util.Locale.GERMANY, "%,d", n); }

    /** Portada fijada o, si no hay, una foto que cambia cada día (así no baila cada vez que se vuelve a esta pantalla). */
    private static Item cover(Context c, String url, List<Item> vis, int day) {
        if (vis.isEmpty()) return null;
        List<String> pins = Extras.covers(c, url);
        if (!pins.isEmpty()) for (Item x : vis) if (pins.contains(x.key())) return x;
        int at = ((url.hashCode() + day * 7919) & 0x7fffffff) % vis.size();
        Item first = vis.get(at);
        for (int i = 0; i < 8; i++) {
            Item x = vis.get((at + i) % vis.size());
            Boolean v = MetaFetcher.cachedVideo(c, x);
            if (v == null || !v.booleanValue()) return x;
        }
        return first;
    }

    private static void heroes(Context c, Data d, List<Item> all, Set<String> hid) {
        String m = mode(c);
        if ("photo".equals(m)) {
            String want = Extras.str(c, Extras.HOME_PHOTO, "");
            Item it = null;
            for (Item x : all) if (x.key().equals(want)) { it = x; break; }
            if (it == null && want.length() > 0 && !hid.contains(want)) it = GeoIndex.allItems(c, null).get(want);   // de un álbum que no sale en el pase
            if (it != null) { Hero h = new Hero(); h.item = it; h.key = want; d.heroes.add(h); }     // sin texto propio: se ve el saludo
            return;
        }
        if (!"memory".equals(m)) return;
        TimeZone tz = TimeZone.getDefault();
        List<Item> l = noVideos(c, FxLogic.onThisDay(all, System.currentTimeMillis(), tz));
        String kind = "today";
        if (l.isEmpty()) {
            Set<String> fav = Prefs.favs(c);
            List<Item> f = new ArrayList<Item>();
            for (Item x : all) if (fav.contains(x.key())) f.add(x);
            l = noVideos(c, f);
            kind = "fav";
        }
        if (l.isEmpty()) { l = noVideos(c, all); kind = "any"; }
        Collections.shuffle(l);
        java.util.HashMap<String, String> places = null;
        try { places = GeoIndex.get(c).placeMap(); } catch (Throwable ignored) { }
        for (Item x : l) {
            if (d.heroes.size() >= MAX_HERO) break;
            Hero h = new Hero();
            h.item = x;
            h.key = x.key();
            h.title = x.album;
            h.eyebrow = "today".equals(kind) ? FxLogic.yearsAgo(x, System.currentTimeMillis(), tz) : "fav".equals(kind) ? "Una de tus favoritas" : "De tus álbumes";
            String p = places == null ? null : places.get(h.key);
            String dt = x.ts > 0 ? MetaFetcher.formatDate(x.ts, x.tz) : "";
            h.sub = dt + (dt.length() > 0 && p != null && p.length() > 0 ? "  \u00B7  " : "") + (p == null ? "" : p);
            d.heroes.add(h);
        }
    }

    private static List<Item> noVideos(Context c, List<Item> l) {
        List<Item> o = new ArrayList<Item>();
        for (Item x : l) { Boolean v = MetaFetcher.cachedVideo(c, x); if (v == null || !v.booleanValue()) o.add(x); }
        return o;
    }

    // ---- imagen del fondo
    /** Descarga la foto al tamaño de la pantalla. null si no se puede o si no queda bien de fondo (vídeo o vertical). */
    static Bitmap fetch(Context c, Hero h, int w, int hh, boolean strict) {
        try {
            if (strict && (ProjectivyService.ratio(c, h.item) < 1.15f || MetaFetcher.isVideo(c, h.item))) return null;
            byte[] b = AlbumFetcher.get(h.item.url + "=w" + w + "-h" + hh + "-c", MAX_BYTES);
            Bitmap bm = BitmapFactory.decodeByteArray(b, 0, b.length);
            if (bm != null) save(c, h, b);
            return bm;
        } catch (Throwable t) { return null; }
    }

    /** Lo último que se enseñó, para que la próxima vez salga al instante (también sin internet). */
    private static File file(Context c) { return new File(c.getCacheDir(), Prefs.own(c, "inicio") + ".jpg"); }

    private static void save(Context c, Hero h, byte[] b) {
        try {
            File f = file(c), tmp = new File(f.getPath() + ".tmp");
            java.io.FileOutputStream o = new java.io.FileOutputStream(tmp);
            try { o.write(b); } finally { o.close(); }
            if (!tmp.renameTo(f)) return;
            JSONObject j = new JSONObject();
            j.put("k", h.key).put("e", h.eyebrow).put("t", h.title).put("s", h.sub).put("d", today()).put("m", mode(c));
            Prefs.meta(c).edit().putString(Prefs.own(c, "homeHero"), j.toString()).apply();
        } catch (Throwable ignored) { }
    }

    private static String today() {
        java.util.Calendar k = java.util.Calendar.getInstance();
        return k.get(java.util.Calendar.YEAR) + "-" + k.get(java.util.Calendar.DAY_OF_YEAR);
    }

    /** La última foto guardada, si sigue valiendo (mismo día, mismo tipo de fondo y no se ha ocultado). */
    static Hero lastHero(Context c) {
        try {
            JSONObject j = new JSONObject(Prefs.meta(c).getString(Prefs.own(c, "homeHero"), ""));
            Hero h = new Hero();
            h.key = j.optString("k");
            h.eyebrow = j.optString("e");
            h.title = j.optString("t");
            h.sub = j.optString("s");
            String m = mode(c);
            if (!m.equals(j.optString("m")) || !file(c).exists() || Prefs.hiddenAll(c).contains(h.key)) return null;
            if ("photo".equals(m) ? !h.key.equals(Extras.str(c, Extras.HOME_PHOTO, "")) : !today().equals(j.optString("d"))) return null;
            return h;
        } catch (Throwable t) { return null; }
    }

    static Bitmap lastBitmap(Context c) {
        try { return BitmapFactory.decodeFile(file(c).getPath()); } catch (Throwable t) { return null; }
    }

    // ---- la tira de la última vez (para no abrir con la pantalla vacía mientras se leen los álbumes)
    static void saveCards(Context c, Data d) {
        try {
            JSONArray a = new JSONArray();
            for (Card k : d.cards) if (!k.guest) a.put(new JSONObject().put("t", k.title).put("s", k.sub).put("c", k.cover).put("g", k.go).put("o", k.off));
            Prefs.meta(c).edit().putString(Prefs.own(c, "homeCards"), new JSONObject().put("a", a).put("n", d.sum).put("h", Prefs.hiddenAll(c).hashCode()).toString()).apply();
        } catch (Throwable ignored) { }
    }

    static Data lastCards(Context c) {
        Data d = new Data();
        try {
            JSONObject j = new JSONObject(Prefs.meta(c).getString(Prefs.own(c, "homeCards"), ""));
            if (j.optInt("h") != Prefs.hiddenAll(c).hashCode()) return d;      // se ha ocultado o mostrado algo: no enseñar una portada que ya no toca
            Set<String> mine = new HashSet<String>();
            for (Prefs.Album al : Prefs.albumsAll(c)) mine.add(al.url);
            JSONArray a = j.getJSONArray("a");
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                if (!mine.contains(o.optString("g"))) continue;
                Card k = new Card();
                k.title = o.optString("t");
                k.sub = o.optString("s");
                k.cover = o.optString("c");
                k.go = o.optString("g");
                k.off = o.optBoolean("o");
                d.cards.add(k);
            }
            d.sum = j.optString("n");
        } catch (Throwable ignored) { }
        return d;
    }
}
