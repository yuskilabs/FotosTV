package com.yuskilabs.fotostv;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Funciones extra (versión 7.0). Todas vienen apagadas: con todo apagado la app se comporta como antes.
 * Se guardan en los ajustes del perfil (claves «fx_…») y viajan en la copia de seguridad.
 */
final class Extras {
    private Extras() { }

    // pase y salvapantallas
    static final String WEATHER = "fx_weather";        // tiempo junto al reloj
    static final String CITY = "fx_city";              // ciudad del tiempo (texto)
    static final String TODAY = "fx_today";            // recuerdos de hoy en el salvapantallas
    static final String NIGHT = "fx_night";            // franja de noche: off | 22-8 | 23-7 | 0-7
    static final String NIGHT_MODE = "fx_nightMode";   // dim (tenue) | black (pantalla negra)
    static final String PLACE = "fx_place";            // salvapantallas de un solo lugar ("" = todos)
    static final String PLACE_REGION = "fx_placeRegion";   // el lugar es una provincia/isla/país entero
    static final String TRIO3 = "fx_trio3";            // tres verticales juntas, de vez en cuando
    static final String CREDIT = "fx_credit";          // marca de agua con quién hizo la foto
    static final String CREDIT_RULES = "fx_credit_rules";   // reglas de quién es cada foto (texto, una por línea)
    static final String GRID4 = "fx_grid4";            // cuatro fotos cercanas en el tiempo, en cuadrícula
    static final String COLLAGE = "fx_collage";        // dos fotos verticales juntas
    static final String KEN_BURNS = "fx_kenBurns";     // movimiento suave
    static final String KB_STYLE = "fx_kbStyle";       // mix (variado) | in (acercar) | out (alejar) | pan (desplazar)
    static final String KB_SPEED = "fx_kbSpeed";       // slow (lenta) | normal
    static final String DATE_FMT = "fx_dateFmt";       // formato de fecha: long (por defecto) o short
    static final String DATE_FULL = "fx_dateFull";     // fecha del pase con día de la semana y hora
    static final String TODAY_WEEK = "fx_todayWeek";   // recuerdos de «esta semana» (3 días antes y después) y no solo del día exacto
    static final String MOSAICS = "fx_mosaics";        // mosaicos: off | few | normal | many (sustituye a collage / trio3 / grid4)
    static final String TRANSITION = "fx_transition";  // paso de una foto a otra: fade | cut | slide
    static final String PRESET = "fx_preset";          // preajuste elegido: "" (personalizado) | calm | party | memories
    static final String PRESET_BASE = "fx_presetBase"; // ajustes del pase tal como estaban antes de aplicar un preajuste (JSON)
    static final String TODAY_MIX = "fx_todayMix";     // recuerdos de hoy mezclados con el resto
    static final String KB_EDGE = "fx_kbEdge";         // bordes: hide (la foto va ampliada) | show (empieza entera y se ve el relleno)
    static final String BACKGROUND = "fx_bg";          // relleno de lo que la foto no llena: black | color | blur
    static final String CAPTIONS = "fx_captions";      // pies de foto
    static final String FAV_BOOST = "fx_favBoost";     // favoritas más a menudo (orden inteligente)
    static final String ALBUM_MUSIC = "fx_albumMusic"; // música propia de cada álbum
    static final String SOFT_DUCK = "fx_softDuck";     // con vídeo con sonido, la música baja en vez de callarse
    static final String TEXT_SIZE = "fx_textSize";     // tamaño del texto del pase: small | normal | big
    static final String INFO_POS = "fx_infoPos";       // información y hora: bottom (abajo) | top (arriba)
    static final String INFO_SHOW = "fx_infoShow";     // segundos que se ve el texto de cada foto (0 = siempre)
    static final String PASE_FILTER = "fx_paseFilter"; // filtro de «Filtrar» que limita las fotos del pase y el salvapantallas ("" = ninguno)
    static final String ONLY_FAV = "fx_onlyFav";       // el pase y el salvapantallas solo con favoritas
    static final String NIGHT_MUSIC = "fx_nightMusic"; // música de noche: off (se calla) | low (baja) | keep (sigue igual)
    static final String NIGHT_DIM = "fx_nightDim";     // oscuridad del modo noche tenue: soft | normal | strong
    static final String MUSIC_FADE = "fx_musicFade";   // segundos que tarda la música en llegar al volumen (0 = de golpe)
    static final String MUSIC_STOP = "fx_musicStop";   // hora a partir de la cual la música se calla hasta las 8: off | 21 | 22 | 23 | 0
    static final String MUSIC_ORDER = "fx_musicOrder"; // canciones de la carpeta: shuffle | order
    static final String VIDEO_MAX = "fx_videoMax";     // segundos máximos de cada vídeo en el pase (0 = entero)
    static final String PASE_VID = "fx_paseVid";       // vídeos en el pase: none (solo fotos) | few (pocos nuevos al día) | all (todos)
    static final String HIDE_OCULTAS = "fx_hideOcultas";   // esconde el álbum «Ocultas» de la lista de álbumes
    static final String TIMER = "fx_timer";            // temporizador del pase (minutos, 0 = no)
    // explorador
    static final String SEARCH = "fx_search";          // botón «Buscar»
    static final String VIRTUAL = "fx_virtual";        // álbumes virtuales (búsquedas guardadas)
    static final String DATE_JUMP = "fx_dateJump";     // botón «Fecha» en los mosaicos
    static final String TRIP_HOME = "fx_tripHome";     // «Viajes»: localidad donde está la casa ("" = se deduce de las fotos)
    static final String TRIP_KM = "fx_tripKm";         // «Viajes»: a partir de cuántos kilómetros de casa cuenta (0 = 30)
    static final String MULTI_COVER = "fx_multiCover"; // varias portadas por álbum
    static final String NEW_BADGE = "fx_new";          // marcar fotos nuevas
    static final String DUPES = "fx_dupes";            // buscar fotos repetidas
    static final String HOME_BG = "fx_homeBg";         // fondo de la pantalla principal: memory | photo | day | clave de un paisaje (Home.ART)
    static final String HOME_PHOTO = "fx_homePhoto";   // foto elegida para «Una foto tuya» (clave de la foto)
    static final String RELOAD = "fx_reload";          // recarga automática de álbumes (horas, 0 = no)

    static SharedPreferences sp(Context c) { return Prefs.sp(c); }

    static boolean on(Context c, String key) { return sp(c).getBoolean(key, false); }

    static String str(Context c, String key, String def) { return sp(c).getString(key, def); }

    static int num(Context c, String key) { return sp(c).getInt(key, 0); }

    /** Nivel de mosaicos. Quien tenía alguno de los tres interruptores antiguos encendidos empieza en «normal». */
    static String mosaics(Context c) {
        SharedPreferences s = sp(c);
        if (s.contains(MOSAICS)) return s.getString(MOSAICS, "off");
        return s.getBoolean(COLLAGE, false) || s.getBoolean(TRIO3, false) || s.getBoolean(GRID4, false) ? "normal" : "off";
    }

    /** Escala del texto del pase. */
    static float textScale(Context c) {
        String v = str(c, TEXT_SIZE, "normal");
        return "small".equals(v) ? 0.85f : "big".equals(v) ? 1.3f : 1f;
    }

    static boolean infoTop(Context c) { return "top".equals(str(c, INFO_POS, "bottom")); }

    /** Opacidad del velo del modo noche tenue. */
    static float nightDimAlpha(Context c) {
        String v = str(c, NIGHT_DIM, "normal");
        return "soft".equals(v) ? 0.55f : "strong".equals(v) ? 0.88f : 0.72f;
    }

    static String night(Context c) { return str(c, NIGHT, "off"); }

    static boolean nightBlack(Context c) { return "black".equals(str(c, NIGHT_MODE, "dim")); }

    static String background(Context c) { return str(c, BACKGROUND, "black"); }

    // ---- pies de foto (se guardan aunque la función se apague; solo dejan de verse)
    static String caption(Context c, String key) {
        if (!on(c, CAPTIONS)) return "";
        return sp(c).getString("cap_" + key, "");
    }

    static String rawCaption(Context c, String key) { return sp(c).getString("cap_" + key, ""); }

    static void setCaption(Context c, String key, String text) {
        String t = text == null ? "" : text.trim();
        if (t.length() == 0) sp(c).edit().remove("cap_" + key).apply();
        else sp(c).edit().putString("cap_" + key, t).apply();
    }

    // ---- música propia de un álbum («» = la de Ajustes)
    static String albumMusic(Context c, String albumUrl) {
        if (albumUrl == null || !on(c, ALBUM_MUSIC)) return "";
        return sp(c).getString("amusic_" + albumUrl, "");
    }

    static void setAlbumMusic(Context c, String albumUrl, String radioUrl) {
        if (radioUrl == null || radioUrl.length() == 0) sp(c).edit().remove("amusic_" + albumUrl).apply();
        else sp(c).edit().putString("amusic_" + albumUrl, radioUrl).apply();
    }

    // ---- portadas: una o varias claves separadas por comas en «cover_<url>»
    static java.util.List<String> covers(Context c, String albumUrl) {
        java.util.List<String> l = new java.util.ArrayList<String>();
        String v = sp(c).getString("cover_" + albumUrl, null);
        if (v == null) return l;
        for (String k : v.split(",")) if (k.trim().length() > 0) l.add(k.trim());
        if (!on(c, MULTI_COVER) && l.size() > 1) l = l.subList(0, 1);   // sin la función, solo cuenta la primera
        return l;
    }

    /** Todas las portadas guardadas, también las que no cuentan con «Varias portadas» apagada. */
    static java.util.List<String> allCovers(Context c, String albumUrl) {
        java.util.List<String> l = new java.util.ArrayList<String>();
        String v = sp(c).getString("cover_" + albumUrl, null);
        if (v != null) for (String k : v.split(",")) if (k.trim().length() > 0) l.add(k.trim());
        return l;
    }

    static void setCovers(Context c, String albumUrl, java.util.List<String> keys) {
        if (keys == null || keys.isEmpty()) { sp(c).edit().remove("cover_" + albumUrl).commit(); return; }
        StringBuilder b = new StringBuilder();
        for (String k : keys) { if (b.length() > 0) b.append(','); b.append(k); }
        sp(c).edit().putString("cover_" + albumUrl, b.toString()).commit();
    }

    // ---- álbumes virtuales: [{"name":…, "q":…}]
    static java.util.List<String[]> virtualAlbums(Context c) {
        java.util.List<String[]> l = new java.util.ArrayList<String[]>();
        try {
            org.json.JSONArray a = new org.json.JSONArray(sp(c).getString("valbums", "[]"));
            for (int i = 0; i < a.length(); i++) {
                org.json.JSONObject o = a.getJSONObject(i);
                String q = o.optString("q", "");
                if (q.length() > 0) l.add(new String[]{o.optString("name", q), q});
            }
        } catch (Exception ignored) { }
        return l;
    }

    static void saveVirtualAlbums(Context c, java.util.List<String[]> l) {
        org.json.JSONArray a = new org.json.JSONArray();
        try {
            for (String[] x : l) a.put(new org.json.JSONObject().put("name", x[0]).put("q", x[1]));
        } catch (Exception ignored) { }
        sp(c).edit().putString("valbums", a.toString()).commit();
    }

    /** ¿Es ahora de noche según la franja elegida? */
    static boolean isNight(Context c) {
        String w = night(c);
        if ("off".equals(w)) return false;
        return FxLogic.inWindow(w, java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY));
    }
}
