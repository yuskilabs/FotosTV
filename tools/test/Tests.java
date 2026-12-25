package com.yuskilabs.fotostv;

import java.util.*;

/**
 * Pruebas automáticas de la lógica de FotosTV (la que no depende de Android): se ejecutan en un ordenador con
 * tools/test/run.sh. Cada comprobación que falla se apunta y al final el programa termina con error.
 */
public class Tests {
    static int ok, bad;

    static void check(String name, boolean cond) {
        if (cond) ok++; else { bad++; System.out.println("FALLA: " + name); }
    }

    static void eq(String name, Object a, Object b) {
        boolean same = a == null ? b == null : a.equals(b);
        if (same) ok++; else { bad++; System.out.println("FALLA: " + name + "  (salió «" + a + "», se esperaba «" + b + "»)"); }
    }

    static final TimeZone UTC = TimeZone.getTimeZone("UTC");

    static long at(int y, int m, int d) {
        Calendar c = Calendar.getInstance(UTC);
        c.clear();
        c.set(y, m - 1, d, 12, 0, 0);
        return c.getTimeInMillis();
    }

    static boolean dm(String q, long ts) { return FxLogic.dateMatches(FxLogic.parse(q), ts, UTC); }

    static List<Item> items(long... ts) {
        List<Item> l = new ArrayList<Item>();
        for (int i = 0; i < ts.length; i++) l.add(new Item("u" + i, ts[i]));
        return l;
    }

    /** Filtro con esos álbumes marcados. */
    static String fq82(String... albums) {
        List<Set<String>> s = new ArrayList<Set<String>>();
        for (int i = 0; i < FilterData.N; i++) s.add(new LinkedHashSet<String>());
        s.get(5).addAll(Arrays.asList(albums));
        return FilterData.encode(s);
    }

    /** Añade n fotos seguidas (una por minuto) hechas en «p» (null = sin ubicación). */
    static void trip(List<Item> l, Map<String, double[]> pos, long t, int id, int n, double[] p) {
        for (int i = 0; i < n; i++) {
            Item it = new Item("https://x/v" + t + "_" + id + "_" + i, t + i * 60000L);
            l.add(it);
            if (p != null) pos.put(it.key(), p);
        }
    }

    public static void main(String[] a) {
        // ---- modo noche
        check("noche 22-8 a las 23", FxLogic.inWindow("22-8", 23));
        check("noche 22-8 a las 3", FxLogic.inWindow("22-8", 3));
        check("noche 22-8 a las 12", !FxLogic.inWindow("22-8", 12));
        check("noche off", !FxLogic.inWindow("off", 23));

        // ---- viajes: casa y fotos de lejos
        double[] casa = {36.43, -5.15}, lejos = {36.13, -5.85}, playa = {28.1, -16.7};
        List<Item> tv = new ArrayList<Item>();
        Map<String, double[]> tp = new HashMap<String, double[]>();
        for (int m = 1; m <= 8; m++) trip(tv, tp, at(2025, m, 5), 0, 2, casa);                 // casa: pocas fotos, pero en muchos meses
        for (int d = 1; d <= 28; d++) trip(tv, tp, at(2025, 7, d) + 3600000L, 0, 3, playa);    // veraneo largo: muchos días en un mes
        double[] hm = FxLogic.homeOf(tv, tp);
        check("casa: gana la zona con más meses, no el veraneo", hm != null && FxLogic.km(hm, casa) < 1);
        check("casa: sin meses suficientes, no se sabe", FxLogic.homeOf(tv.subList(0, 6), tp) == null);
        check("distancia Estepona a Zahara, unos 70 km", Math.abs(FxLogic.km(casa, lejos) - 71) < 3);
        List<Item> vv = new ArrayList<Item>();
        Map<String, double[]> ap = new HashMap<String, double[]>();
        long d0 = at(2025, 10, 10), hr = 3600000L;
        trip(vv, ap, d0, 0, 4, casa);
        trip(vv, ap, d0 + 5 * hr, 1, 5, lejos);
        trip(vv, ap, d0 + 11 * hr, 2, 3, null);          // sin ubicación, en medio del viaje
        trip(vv, ap, d0 + 20 * hr, 3, 5, lejos);
        trip(vv, ap, d0 + 27 * hr, 4, 2, null);          // sin ubicación, al final
        trip(vv, ap, d0 + 30 * hr, 5, 6, casa);
        trip(vv, ap, d0 + 36 * hr, 6, 5, playa);         // otra salida, tras pasar por casa
        List<FxLogic.Trip> tr = FxLogic.awayTrips(vv, ap, new HashMap<String, String>(), casa, 30, 30 * hr, 5);
        eq("viajes: pasar por casa los separa", tr.size(), 2);
        eq("viajes: entran las de en medio sin ubicación, no las del final ni las de casa", tr.get(1).items.size(), 13);
        eq("viajes: el más reciente primero", tr.get(0).items.size(), 5);
        eq("viajes: con 100 km de margen, solo el lejano", FxLogic.awayTrips(vv, ap, new HashMap<String, String>(), casa, 100, 30 * hr, 5).size(), 1);
        eq("viajes: mínimo de fotos", FxLogic.awayTrips(vv, ap, new HashMap<String, String>(), casa, 30, 30 * hr, 10).size(), 1);
        trip(vv, ap, d0 + 6 * hr, 7, 2, casa);       // fotos de quien se quedó en casa, en pleno viaje
        eq("viajes: las fotos de quien se quedó en casa no parten el viaje", FxLogic.awayTrips(vv, ap, new HashMap<String, String>(), casa, 30, 30 * hr, 5).get(1).items.size(), 13);
        eq("viajes: empieza en la primera foto de fuera", tr.get(1).start, d0 + 5 * hr);

        // ---- recuerdos de hoy y de la semana
        long now = at(2026, 11, 17);
        List<Item> l = items(at(2020, 11, 17), at(2020, 11, 19), at(2020, 11, 25), at(2026, 11, 17), 0, at(2019, 11, 14), at(2018, 3, 3));
        eq("hoy: solo el mismo día de años anteriores", FxLogic.onThisDay(l, now, UTC).size(), 1);
        List<Item> w = FxLogic.onThisWeek(l, now, UTC);
        eq("hoy hace 6 años", FxLogic.yearsAgo(l.get(0), now, UTC), "Hoy hace 6 años");
        eq("hoy hace 1 año", FxLogic.yearsAgo(items(at(2025, 11, 17)).get(0), now, UTC), "Hoy hace 1 año");
        eq("saludo de mañana y de tarde", FxLogic.greeting(9) + FxLogic.greeting(14), "Buenos díasBuenas tardes");
        eq("saludo de noche", FxLogic.greeting(2) + FxLogic.greeting(22), "Buenas nochesBuenas noches");
        eq("semana: 17, 19 y 14 de noviembre", w.size(), 3);
        check("semana: no entra el 25", !w.contains(l.get(2)));
        check("semana: no entra el de este año", !w.contains(l.get(3)));
        List<Item> ny = items(at(2020, 12, 30), at(2020, 1, 2), at(2020, 1, 20));
        eq("semana cruzando fin de año", FxLogic.onThisWeek(ny, at(2026, 1, 1), UTC).size(), 2);
        eq("años de diferencia", FxLogic.yearsAgo(at(2020, 11, 17), now, UTC), 6);

        // ---- mosaicos
        eq("mosaicos normal", FxLogic.mosaicOdds("normal", 14), 14);
        eq("mosaicos pocos", FxLogic.mosaicOdds("few", 14), 28);
        eq("mosaicos muchos", FxLogic.mosaicOdds("many", 14), 7);
        eq("mosaicos muchos mínimo 1", FxLogic.mosaicOdds("many", 1), 1);

        // ---- preajustes
        for (String id : FxLogic.PRESET_IDS) check("preajuste con valores: " + id, !FxLogic.presetValues(id).isEmpty());
        check("preajuste desconocido vacío", FxLogic.presetValues("x").isEmpty());
        eq("siguiente preajuste desde personalizado", FxLogic.nextPreset(""), "calm");
        eq("siguiente preajuste del último", FxLogic.nextPreset("memories"), "calm");
        eq("nombre personalizado", FxLogic.presetName(""), "Personalizado");
        Map<String, Object> now1 = new HashMap<String, Object>(FxLogic.presetValues("party"));
        check("coincide con el preajuste aplicado", FxLogic.presetMatches(now1, "party"));
        now1.put("interval", 99);
        check("cambiar algo a mano lo deja personalizado", !FxLogic.presetMatches(now1, "party"));
        check("lo que falta cuenta como distinto", !FxLogic.presetMatches(new HashMap<String, Object>(), "calm"));
        Map<String, Object> before = new LinkedHashMap<String, Object>();
        before.put("order", "asc"); before.put("interval", 60); before.put("fx_kenBurns", true);
        String enc = FxLogic.encodeBase(before, FxLogic.presetValues("calm").keySet());
        Map<String, Object> back = FxLogic.decodeBase(enc);
        eq("volver: texto", back.get("order"), "asc");
        eq("volver: número", back.get("interval"), 60);
        eq("volver: sí/no", back.get("fx_kenBurns"), true);
        check("volver: lo que no existía se quita", back.containsKey("fx_mosaics") && back.get("fx_mosaics") == null);
        eq("decodificar texto vacío", FxLogic.decodeBase("").size(), 0);

        // ---- autor por cámara
        eq("autor iPhone 13", FxLogic.credit("Apple iPhone 13", null, null), "Lola");
        eq("autor iPhone 14 Pro", FxLogic.credit("Apple iPhone 14 Pro", null, null), "Alex");
        eq("autor reglas propias", FxLogic.credit("Apple iPhone 13", null, "cámara: iphone 13 = Marta"), "Marta");

        // ---- búsqueda
        List<Item> s = items(at(2023, 8, 10), at(2024, 8, 10), at(2024, 1, 5));
        Map<String, String> places = new HashMap<String, String>();
        places.put(s.get(0).key(), "Motril, Granada");
        eq("buscar por lugar", Search.filter(s, places, "motril").size(), 1);
        eq("buscar por año", Search.filter(s, places, "2024").size(), 2);

        // ---- fechas: rangos, días sueltos, épocas
        check("junio julio agosto 2026: julio", dm("junio julio agosto 2026", at(2026, 7, 15)));
        check("junio julio agosto 2026: junio", dm("junio julio agosto 2026", at(2026, 6, 2)));
        check("junio julio agosto 2026: septiembre no", !dm("junio julio agosto 2026", at(2026, 9, 2)));
        check("junio julio agosto 2026: otro año no", !dm("junio julio agosto 2026", at(2025, 7, 15)));
        check("junio-agosto 2026 incluye julio", dm("junio-agosto 2026", at(2026, 7, 15)));
        check("de junio a agosto 2026", dm("de junio a agosto 2026", at(2026, 8, 31)));
        check("junio-agosto 2026 no incluye mayo", !dm("junio-agosto 2026", at(2026, 5, 31)));
        check("2023-2025 incluye 2024", dm("2023-2025", at(2024, 3, 3)));
        check("2023-2025 no incluye 2026", !dm("2023-2025", at(2026, 3, 3)));
        check("15 de agosto de 2025", dm("15 de agosto de 2025", at(2025, 8, 15)));
        check("15 agosto 2025: otro día no", !dm("15 agosto 2025", at(2025, 8, 16)));
        check("15/08/2025", dm("15/08/2025", at(2025, 8, 15)));
        check("2025-08-15", dm("2025-08-15", at(2025, 8, 15)));
        check("del 10 al 20 de agosto 2025: 20", dm("del 10 al 20 de agosto 2025", at(2025, 8, 20)));
        check("del 10 al 20 de agosto 2025: 21 no", !dm("del 10 al 20 de agosto 2025", at(2025, 8, 21)));
        check("agosto 2024 y agosto 2025: 2025", dm("agosto 2024 y agosto 2025", at(2025, 8, 3)));
        check("agosto 2024 y agosto 2025: 2024", dm("agosto 2024 y agosto 2025", at(2024, 8, 3)));
        check("agosto 2024 y agosto 2025: 2023 no", !dm("agosto 2024 y agosto 2025", at(2023, 8, 3)));
        check("verano 2026: julio", dm("verano 2026", at(2026, 7, 1)));
        check("verano 2026: 21 de junio", dm("verano 2026", at(2026, 6, 21)));
        check("verano 2026: 20 de junio no", !dm("verano 2026", at(2026, 6, 20)));
        check("verano sin año: cualquier año", dm("verano", at(2019, 8, 1)));
        check("navidad 2025: 25 de diciembre de 2025", dm("navidad 2025", at(2025, 12, 25)));
        check("navidad 2025: 3 de enero de 2026", dm("navidad 2025", at(2026, 1, 3)));
        check("navidad 2025: 3 de enero de 2025 no", !dm("navidad 2025", at(2025, 1, 3)));
        check("navidad sin año: enero", dm("navidad", at(2021, 1, 5)));
        check("semana santa 2026 (5 de abril es Pascua)", dm("semana santa 2026", at(2026, 4, 5)));
        check("semana santa 2026: Domingo de Ramos", dm("semana santa 2026", at(2026, 3, 29)));
        check("semana santa 2026: 6 de abril no", !dm("semana santa 2026", at(2026, 4, 6)));
        check("sin fecha no encaja con una fecha", !dm("agosto 2025", 0));
        FxLogic.Query qw = FxLogic.parse("Lara junio-agosto 2026");
        eq("palabras que no son fecha", qw.words.toString(), "[lara]");
        eq("la fecha escrita se conserva", FxLogic.parse(FxLogic.parse("Zahara junio-agosto 2026").dateText).dates.size(), 1);

        // ---- novedades
        String md = "# Historial\n\n## 7.2\n- Uno\n- Dos\n\n## 7.1\n- Antiguo\n";
        List<String[]> secs = Novedades.parse(md);
        eq("novedades: secciones", secs.size(), 2);
        eq("novedades: versión", secs.get(0)[0], "7.2");
        check("novedades: viñetas", secs.get(0)[1].startsWith("• Uno"));
        eq("novedades desde 7.1", Novedades.since(secs, "7.1", 4).size(), 1);
        eq("novedades sin versión previa", Novedades.since(secs, "", 4).size(), 2);

        // ---- copia entre teles
        eq("dirección simple", TvCopy.cleanAddr("192.168.1.20"), "192.168.1.20:8080");
        eq("dirección con http y barra", TvCopy.cleanAddr(" http://192.168.1.20:8080/ "), "192.168.1.20:8080");
        eq("dirección rara", TvCopy.cleanAddr("miweb.com"), null);
        eq("dirección vacía", TvCopy.cleanAddr(""), null);

        // ---- filtro guardado (álbum virtual)
        java.util.List<java.util.Set<String>> fs = new java.util.ArrayList<java.util.Set<String>>();
        for (int i = 0; i < FilterData.N; i++) fs.add(new java.util.HashSet<String>());
        fs.get(0).add("2024"); fs.get(0).add("2025"); fs.get(4).add("Zahara de los Atunes");
        String fq = FilterData.encode(fs);
        java.util.List<java.util.Set<String>> fback = FilterData.decode(fq);
        eq("filtro: años", fback.get(0).size(), 2);
        check("filtro: localidad", fback.get(4).contains("Zahara de los Atunes"));
        check("filtro: vacía", fback.get(1).isEmpty());
        String[][] ft = new String[FilterData.N][3];
        for (int k = 0; k < FilterData.N; k++) { ft[k][0] = "x"; ft[k][1] = "x"; ft[k][2] = "x"; }
        ft[0][0] = "2024"; ft[4][0] = "Zahara de los Atunes";
        ft[0][1] = "2025"; ft[4][1] = "Otra";
        ft[0][2] = "2023"; ft[4][2] = "Zahara de los Atunes";
        check("filtro: cumple", FilterData.matches(ft, fback, 0, -1));
        check("filtro: otra localidad no", !FilterData.matches(ft, fback, 1, -1));
        check("filtro: otro año no", !FilterData.matches(ft, fback, 2, -1));

        // ---- IP de la tele en casa
        List<String[]> ips = new ArrayList<String[]>();
        ips.add(new String[]{"docker0", "172.17.0.1"});
        ips.add(new String[]{"wlan0", "192.168.1.40"});
        eq("ip: wifi antes que 172", FxLogic.bestIp(ips), "192.168.1.40");
        List<String[]> ips2 = new ArrayList<String[]>();
        ips2.add(new String[]{"tun0", "10.8.0.2"});
        ips2.add(new String[]{"eth0", "172.20.1.5"});
        eq("ip: cable 172 antes que vpn", FxLogic.bestIp(ips2), "172.20.1.5");
        List<String[]> ips3 = new ArrayList<String[]>();
        ips3.add(new String[]{"wlan0", "192.168.1.40"});
        ips3.add(new String[]{"eth0", "192.168.1.41"});
        eq("ip: cable antes que wifi", FxLogic.bestIp(ips3), "192.168.1.41");
        eq("ip: sin conexiones", FxLogic.bestIp(new ArrayList<String[]>()), null);

        // ---- 8.2: tramos de fechas
        check("tramo entre meses: 30 jul", dm("28 de julio al 5 de agosto", at(2025, 7, 30)));
        check("tramo entre meses: 4 ago", dm("del 28 de julio al 5 de agosto 2025", at(2025, 8, 4)));
        check("tramo entre meses: 6 ago no", !dm("del 28 de julio al 5 de agosto 2025", at(2025, 8, 6)));
        check("tramo entre meses: 10 jul no", !dm("del 28 de julio al 5 de agosto 2025", at(2025, 7, 10)));
        check("tramo entre meses: otro año no", !dm("del 28 de julio al 5 de agosto 2025", at(2024, 8, 1)));
        check("tramo entre años: enero", dm("diciembre 2025 a febrero 2026", at(2026, 1, 15)));
        check("tramo entre años: diciembre anterior no", !dm("diciembre 2025 a febrero 2026", at(2026, 12, 15)));
        check("tramo entre años: marzo no", !dm("diciembre 2025 a febrero 2026", at(2026, 3, 1)));
        check("diciembre-febrero 2026: dic 2025", dm("diciembre-febrero 2026", at(2025, 12, 20)));
        check("diciembre-febrero 2026: dic 2026 no", !dm("diciembre-febrero 2026", at(2026, 12, 20)));
        check("entre años: 2024", dm("entre 2023 y 2025", at(2024, 5, 5)));
        check("entre años: 2022 no", !dm("entre 2023 y 2025", at(2022, 5, 5)));
        check("desde 2023: 2026", dm("desde 2023", at(2026, 5, 5)));
        check("desde 2023: 2022 no", !dm("desde 2023", at(2022, 5, 5)));
        check("hasta 2020: 2019", dm("hasta 2020", at(2019, 5, 5)));
        check("hasta 2020: 2021 no", !dm("hasta 2020", at(2021, 5, 5)));
        check("desde-hasta años: 2024", dm("desde 2023 hasta 2025", at(2024, 5, 5)));
        check("desde-hasta años: 2026 no", !dm("desde 2023 hasta 2025", at(2026, 5, 5)));
        check("entre dos días", dm("entre el 10 y el 20 de agosto", at(2025, 8, 15)) && !dm("entre el 10 y el 20 de agosto", at(2025, 8, 21)));
        check("junio-agosto igual que antes", dm("junio-agosto 2026", at(2026, 7, 1)) && !dm("junio-agosto 2026", at(2025, 7, 1)));

        // ---- 8.2: semana de recuerdos en Año Nuevo
        List<Item> an = items(at(2025, 12, 30), at(2024, 12, 30), at(2025, 1, 2));
        List<Item> anw = FxLogic.onThisWeek(an, at(2026, 1, 1), UTC);
        check("año nuevo: hace dos días no es un recuerdo", !anw.contains(an.get(0)));
        eq("año nuevo: las de otros años sí", anw.size(), 2);
        eq("año nuevo: diciembre de 2024 fue hace un año", FxLogic.yearsAgo(at(2024, 12, 30), at(2026, 1, 1), UTC), 1);
        eq("semana: cuatro días antes no", FxLogic.onThisWeek(items(at(2020, 11, 13)), at(2026, 11, 17), UTC).size(), 0);

        // ---- 8.2: vídeos y cierre automático
        eq("vídeo: lo que queda y margen", FxLogic.videoLeft(60000, 20000, 20000, 0), 55000L);
        eq("vídeo: con máximo", FxLogic.videoLeft(300000, 10000, 10000, 30000), 20000L);
        eq("vídeo: máximo ya pasado", FxLogic.videoLeft(300000, 40000, 40000, 30000), 0L);
        eq("vídeo: más corto que el máximo", FxLogic.videoLeft(20000, 0, 0, 30000), 35000L);
        check("cierre: a la hora sigue", FxLogic.stillClosed(1000, 1000 + 3600000L));
        check("cierre: a las 13 horas no", !FxLogic.stillClosed(1000, 1000 + 13 * 3600000L));
        check("cierre: no se cerró", !FxLogic.stillClosed(0, 5000));

        // ---- 8.2: álbum que cambia de nombre dentro de un filtro
        String rn = FilterData.renameAlbum(fq82("Lisboa", "Roma"), "Lisboa", "Lisboa 2024", false);
        check("renombrar: el nuevo está", FilterData.has(rn, "Lisboa 2024") && FilterData.has(rn, "Roma"));
        check("renombrar: el antiguo no", !FilterData.has(rn, "Lisboa"));
        check("renombrar: si otro se sigue llamando así, los dos", FilterData.has(FilterData.renameAlbum(fq82("Lisboa"), "Lisboa", "X", true), "Lisboa"));
        eq("renombrar: una búsqueda normal no cambia", FilterData.renameAlbum("Lisboa", "Lisboa", "X", false), "Lisboa");

        // ---- 8.2: álbum con una fecha en el nombre
        List<Item> av = items(at(2023, 7, 1), at(2024, 1, 1), at(2023, 7, 2));
        av.get(0).album = "Verano 2023"; av.get(1).album = "Verano 2023"; av.get(2).album = "Otro";
        eq("buscar «Verano 2023»: el álbum entero y las de esa fecha", Search.filter(av, new HashMap<String, String>(), "verano 2023").size(), 3);

        // ---- 8.2: hora del lugar
        Item tk = new Item("tokio", at(2024, 5, 1) + 6 * 3600000L);    // 18:00 UTC: en Tokio ya es día 2
        tk.tz = 9 * 3600000L;
        eq("huso de la foto", FxLogic.dayKey(tk.ts, tk.zone()) % 100, 2);

        // ---- 8.2: orden de las reglas de autor
        String rl = "archivo: PIC = Lara\ncámara: iphone = Lola";
        check("autor: la regla de archivo va antes", FxLogic.fileRuleFirst("Apple iPhone 13", rl));
        check("autor: con las de fábrica, la cámara va antes", !FxLogic.fileRuleFirst("Apple iPhone 13", null));
        eq("autor: gana la primera", FxLogic.credit("Apple iPhone 13", "PIC_1.jpg", rl), "Lara");

        // ---- 9.1.2: freno de las descargas
        long hh = 3600000L;
        eq("freno: «demasiadas peticiones» para un día", FxLogic.gateStop(429, 0), 24 * hh);
        eq("freno: un vídeo rechazado no para nada", FxLogic.gateStop(403, 1), 0L);
        eq("freno: tres vídeos rechazados seguidos, seis horas", FxLogic.gateStop(403, 3), 6 * hh);
        check("freno: en espera", FxLogic.waiting(1000 + hh, 1000));
        check("freno: ya ha pasado", !FxLogic.waiting(1000, 1000 + hh));
        check("freno: con el reloj cambiado no se queda parado", !FxLogic.waiting(1000 + 500 * hh, 1000));
        check("pase: al quinto vídeo nuevo del día se para", FxLogic.paseRoom(20261226, 4, 20261226, 5) && !FxLogic.paseRoom(20261226, 5, 20261226, 5));
        check("pase: al día siguiente vuelve a haber", FxLogic.paseRoom(20261226, 5, 20261227, 5));
        eq("diagnóstico: un día de descargas", FxLogic.trafficLine(3, 1, 2, 0, 7, 50L << 20, 12, 40, 2, "404 (1)"),
                "vídeos: 4 (3 del pase, 1 a mano), 2 a medias · 7 intentos · 50 MB · fotos: 40 imágenes, 12 datos · páginas: 2 · errores: 404 (1)");
        check("freno: direcciones de vídeo", FxLogic.isVideoUrl("https://lh3.googleusercontent.com/pw/x=dv") && FxLogic.isVideoUrl("https://lh3.googleusercontent.com/pw/x=m22"));
        check("freno: una foto no es un vídeo", !FxLogic.isVideoUrl("https://lh3.googleusercontent.com/pw/x=w1920-h1080") && !FxLogic.isVideoUrl("https://lh3.googleusercontent.com/pw/x=d"));

        System.out.println(ok + " comprobaciones bien, " + bad + " mal.");
        if (bad > 0) System.exit(1);
    }
}
