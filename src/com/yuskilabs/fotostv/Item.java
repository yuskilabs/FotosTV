package com.yuskilabs.fotostv;

class Item {
    final String url;
    final long ts;        // fecha de captura en ms (0 = desconocida)
    String album = "";
    String id = "";       // identificador de Google Fotos (AF1Qip…)
    String akey = "";     // clave del álbum compartido
    static final long NO_TZ = Long.MIN_VALUE;
    long tz = NO_TZ;      // diferencia horaria del lugar donde se hizo (ms respecto a UTC), si Google la da

    private static final java.util.concurrent.ConcurrentHashMap<Long, java.util.TimeZone> ZONES = new java.util.concurrent.ConcurrentHashMap<Long, java.util.TimeZone>();

    /** Zona horaria del lugar de la foto (la de este aparato si no se sabe): para que el día sea el mismo que se lee en su fecha. */
    java.util.TimeZone zone() {
        if (tz == NO_TZ) return java.util.TimeZone.getDefault();
        java.util.TimeZone z = ZONES.get(tz);
        if (z == null) { z = new java.util.SimpleTimeZone((int) tz, "foto"); ZONES.put(tz, z); }
        return z;
    }

    Item(String url, long ts) { this.url = url; this.ts = ts; }

    String key() { return Integer.toHexString(url.hashCode()) + url.length(); }
}
