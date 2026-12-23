package com.yuskilabs.fotostv;

import java.util.List;

/** Datos que pasa el explorador de álbumes al reproductor (misma app, mismo proceso). */
class Session {
    static List<Item> items;
    static String order = "random";   // random | asc | desc | keep
    static boolean manual;            // true = visor: se mueve con las flechas y no avanza solo
    static String startKey;           // foto por la que empezar (visor)
    static boolean guest;             // el pase es de un álbum temporal de invitado
    static String guestId;            // cuál (para cerrar el pase cuando caduque)
    // cuándo cerró el pase el temporizador o «Cerrar pase» (0 = no): el inicio automático y el salvapantallas no lo reabren
    // hasta que se use la app o pasen 12 horas. Va también en disco, para que no se pierda si Android mata el proceso.
    private static volatile long autoClosedAt = -1;      // -1 = aún no leído del disco

    static void markClosed(android.content.Context c) { setClosed(c, System.currentTimeMillis()); }

    static void clearClosed(android.content.Context c) { if (closedAt(c) != 0) setClosed(c, 0); }

    static boolean isClosed(android.content.Context c) {
        return FxLogic.stillClosed(closedAt(c), System.currentTimeMillis());
    }

    private static long closedAt(android.content.Context c) {
        if (autoClosedAt < 0) {
            try { autoClosedAt = Prefs.meta(c).getLong("autoClosedAt", 0); } catch (Throwable t) { autoClosedAt = 0; }
        }
        return autoClosedAt;
    }

    private static void setClosed(android.content.Context c, long at) {
        autoClosedAt = at;
        try { Prefs.meta(c).edit().putLong("autoClosedAt", at).commit(); } catch (Throwable ignored) { }
    }
    static volatile boolean previewOn;   // la vista previa o el pase automático están en pantalla
    static volatile boolean playerOn;  // hay un pase abierto (el inicio automático no debe tapar un pase manual)
    static int music;                 // 0 = según los ajustes, 1 = con música aunque esté desactivada (menú «Pase con música»)
    static String musicUrl;           // emisora propia del álbum del pase (función extra «Música por álbum»); null = la de Ajustes
    static String gotoUrl, gotoKey;   // «Ir al álbum» desde la ficha: álbum y foto donde abrir el explorador
    static List<Item> placeItems;     // fotos de un lugar/zona para el mosaico de lugar
    static java.util.HashSet<String> mapScope;   // «Mapa» de un álbum: solo las fotos de ese álbum (se lee y se borra al abrir Lugares)
    static String mapTitle;
    static String placeTitle;         // nombre del lugar
    static String searchQuery;        // el mosaico viene de «Buscar»: búsqueda (para guardarlo como álbum virtual)
    static String lastKey;            // última foto vista, para volver al mosaico en ella
}
