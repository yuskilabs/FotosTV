package com.yuskilabs.fotostv;

import android.content.Context;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Pequeña web local para configurar el álbum desde el móvil. */
class WebConfigServer extends Thread {
    interface Listener { void onSaved(); void onGuest(String id); void onProfile(); }

    private final Context ctx;
    private final Listener listener;
    private ServerSocket server;
    int port;

    WebConfigServer(Context ctx, Listener l) {
        this.ctx = ctx.getApplicationContext();
        this.listener = l;
        setDaemon(true);
    }

    /** Intenta siempre el 8080 (la dirección no debe cambiar); solo si sigue ocupado tras varios intentos usa otro. */
    boolean open() {
        for (int t = 0; t < 8; t++) {
            try {
                ServerSocket ss = new ServerSocket();
                ss.setReuseAddress(true);
                ss.bind(new java.net.InetSocketAddress(8080));
                server = ss;
                port = 8080;
                return true;
            } catch (IOException ignored) { }
            try { Thread.sleep(300); } catch (InterruptedException e) { break; }
        }
        for (int p = 8081; p < 8090; p++) {
            try {
                ServerSocket ss = new ServerSocket();
                ss.setReuseAddress(true);
                ss.bind(new java.net.InetSocketAddress(p));
                server = ss;
                port = p;
                return true;
            } catch (IOException ignored) { }
        }
        return false;
    }

    /** Solo el puerto de siempre (8080): para el mando durante un pase, si la pantalla principal ya no lo tiene abierto. */
    boolean openExact() {
        for (int t = 0; t < 10; t++) {
            try {
                ServerSocket ss = new ServerSocket();
                ss.setReuseAddress(true);
                ss.bind(new java.net.InetSocketAddress(8080));
                server = ss;
                port = 8080;
                return true;
            } catch (IOException ignored) { }
            try { Thread.sleep(500); } catch (InterruptedException e) { break; }
        }
        return false;
    }

    void close() {
        try { if (server != null) server.close(); } catch (IOException ignored) { }
    }

    private final java.util.concurrent.ExecutorService pool = java.util.concurrent.Executors.newFixedThreadPool(6);

    @Override public void run() {
        while (server != null && !server.isClosed()) {
            try {
                final Socket s = server.accept();
                // cada conexión en su propio hilo: los navegadores abren conexiones «de reserva» vacías
                // que, atendidas de una en una, dejaban la página colgada hasta agotar su tiempo
                pool.submit(new Runnable() {
                    public void run() {
                        try {
                            s.setSoTimeout(10000);
                            handle(s);
                        } catch (IOException ignored) {
                        } finally {
                            try { s.close(); } catch (IOException ignored) { }
                        }
                    }
                });
            } catch (IOException ignored) {
            }
        }
        pool.shutdownNow();
    }

    private static String readLine(InputStream in) throws IOException {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        int c;
        while ((c = in.read()) != -1 && c != '\n') if (c != '\r') b.write(c);
        return b.toString("UTF-8");
    }

    private void handle(Socket s) throws IOException {
        InputStream in = new BufferedInputStream(s.getInputStream());
        String req = readLine(in);
        if (req.length() == 0) return;
        int len = 0;
        String cookie = "";
        String line;
        while ((line = readLine(in)).length() > 0) {
            if (line.toLowerCase().startsWith("content-length:"))
                len = Integer.parseInt(line.substring(15).trim());
            else if (line.toLowerCase().startsWith("cookie:"))
                cookie = line.substring(7);
        }
        String[] parts = req.split(" ");
        String method = parts[0], path = parts.length > 1 ? parts[1] : "/";
        String body;
        String ctype = "text/html; charset=utf-8";
        // la página de invitado y las imágenes son libres; todo lo demás pide el PIN que sale en la tele
        if (!path.startsWith("/g/") && !path.equals("/g") && !path.startsWith("/img/")) {
            String pin = Prefs.webPin(ctx);
            profileLine = Prefs.profilesOn(ctx) ? "<p class='muted' style='text-align:center'>Perfil: " + Prefs.profileName(ctx, Prefs.profile(ctx)).replace("<", "&lt;") + "</p>" : "";
            boolean ok = (";" + cookie.replace(" ", "")).contains(";fp=" + pin);
            if (!ok) {
                int q = path.indexOf("pin=");
                boolean given = q >= 0 && path.substring(q + 4).startsWith(pin);
                OutputStream o = s.getOutputStream();
                if (given) {
                    o.write(("HTTP/1.1 302 Found\r\nLocation: /\r\nSet-Cookie: fp=" + pin
                            + "; Path=/; Max-Age=2592000\r\nContent-Length: 0\r\nConnection: close\r\n\r\n").getBytes("UTF-8"));
                } else if (isApi(path)) {
                    // petición de una página abierta con el PIN antiguo: se contesta con un error claro, no con la página del PIN
                    byte[] eb = "ER\nEl PIN de la tele ha cambiado. Vuelve a cargar esta página y escribe el nuevo.\n".getBytes("UTF-8");
                    o.write(("HTTP/1.1 403 Forbidden\r\nContent-Type: text/plain; charset=utf-8\r\nContent-Length: " + eb.length
                            + "\r\nConnection: close\r\n\r\n").getBytes("UTF-8"));
                    o.write(eb);
                } else {
                    byte[] pb = page((path.startsWith("/save") ? "<p class='muted'>\u2716 No se ha guardado: el PIN de la tele ha cambiado.</p>" : "")
                            + "<h2>Escribe el PIN</h2><p class='muted'>Es el número de 4 cifras que sale en la tele, en la pantalla principal de FotosTV.</p>"
                            + "<form method='get' action='/'><input name='pin' inputmode='numeric' maxlength='4' autocomplete='off' placeholder='PIN'>"
                            + "<button>Entrar</button></form>").getBytes("UTF-8");
                    o.write(("HTTP/1.1 200 OK\r\nContent-Type: text/html; charset=utf-8\r\nContent-Length: " + pb.length
                            + "\r\nConnection: close\r\n\r\n").getBytes("UTF-8"));
                    o.write(pb);
                }
                o.flush();
                return;
            }
        }
        if (path.startsWith("/img/pi/") || path.startsWith("/img/pp.png")) {
            byte[] png = profileIconPng(path);
            OutputStream o3 = s.getOutputStream();
            o3.write(("HTTP/1.1 200 OK\r\nContent-Type: image/png\r\nCache-Control: no-cache\r\nContent-Length: "
                    + png.length + "\r\nConnection: close\r\n\r\n").getBytes("UTF-8"));
            o3.write(png);
            o3.flush();
            return;
        }
        if (path.startsWith("/img/")) {
            int id = path.startsWith("/img/yuski") ? R.drawable.yuski_logo : R.drawable.logo_full;
            java.io.InputStream ri = ctx.getResources().openRawResource(id);
            java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
            byte[] tmp = new byte[8192];
            int rn;
            while ((rn = ri.read(tmp)) > 0) bo.write(tmp, 0, rn);
            ri.close();
            OutputStream o2 = s.getOutputStream();
            o2.write(("HTTP/1.1 200 OK\r\nContent-Type: image/png\r\nCache-Control: max-age=86400\r\nContent-Length: "
                    + bo.size() + "\r\nConnection: close\r\n\r\n").getBytes("UTF-8"));
            o2.write(bo.toByteArray());
            o2.flush();
            return;
        }
        if (path.startsWith("/g/") || path.equals("/g")) {
            byte[] gb = new byte[0];
            if ("POST".equals(method) && len > 0) {
                gb = new byte[len];
                int off = 0;
                while (off < len) { int n = in.read(gb, off, len - off); if (n < 0) break; off += n; }
            }
            String[] gp = path.split("\\?")[0].split("/");          // "", "g", token, [add]
            String tok = gp.length > 2 ? gp[2] : "";
            boolean add = gp.length > 3 && "add".equals(gp[3]);
            if (!Guest.tokenOk(ctx, tok)) {
                body = guestPage("<h2>Este código ya no vale</h2><p class='muted'>Pide que vuelvan a mostrar el código QR de invitado en la tele y escanéalo de nuevo.</p>");
            } else if (add && "POST".equals(method)) {
                body = guestAdd(parseForm(new String(gb, 0, gb.length, "UTF-8")));
                ctype = "text/plain; charset=utf-8";
            } else {
                body = guestForm(tok);
            }
        } else if (path.startsWith("/export")) {
            body = exportJson();
            ctype = "text/plain; charset=utf-8";
        } else if ("POST".equals(method) && path.startsWith("/profile")) {
            byte[] buf = new byte[len];
            int off = 0;
            while (off < len) { int n = in.read(buf, off, len - off); if (n < 0) break; off += n; }
            body = saveProfile(parseForm(new String(buf, 0, off, "UTF-8")));
            ctype = "text/plain; charset=utf-8";
        } else if ("POST".equals(method) && path.startsWith("/import")) {
            byte[] buf = new byte[len];
            int off = 0;
            while (off < len) { int n = in.read(buf, off, len - off); if (n < 0) break; off += n; }
            body = importJson(parseForm(new String(buf, 0, off, "UTF-8")));
        } else if ("POST".equals(method) && path.startsWith("/addmany")) {
            byte[] buf = new byte[len];
            int off = 0;
            while (off < len) { int n = in.read(buf, off, len - off); if (n < 0) break; off += n; }
            body = addMany(parseForm(new String(buf, 0, off, "UTF-8")));
        } else if (path.startsWith("/progress")) {
            body = progress();
        } else if ("POST".equals(method) && path.startsWith("/add")) {
            byte[] buf = new byte[len];
            int off = 0;
            while (off < len) { int n = in.read(buf, off, len - off); if (n < 0) break; off += n; }
            body = add(parseForm(new String(buf, 0, off, "UTF-8")));
        } else if ("POST".equals(method) && path.startsWith("/save")) {
            byte[] buf = new byte[len];
            int off = 0;
            while (off < len) { int n = in.read(buf, off, len - off); if (n < 0) break; off += n; }
            boolean saved = save(parseForm(new String(buf, 0, off, "UTF-8")));
            if (saved && listener != null) listener.onSaved();
            body = page((saved ? "<p class='ok'>\u2714 Guardado. En la tele se comprueban los álbumes.</p>"
                    : "<p class='ok'>\u2716 No se ha guardado: en la tele se ha cambiado de perfil desde que abriste la página.</p>")
                    + "<p><a href='/'>Volver a los ajustes</a></p>");
        } else {
            body = form();
        }
        byte[] out = body.getBytes("UTF-8");
        OutputStream o = s.getOutputStream();
        o.write(("HTTP/1.1 200 OK\r\nContent-Type: " + ctype + "\r\nContent-Length: "
                + out.length + "\r\nConnection: close\r\n\r\n").getBytes("UTF-8"));
        o.write(out);
        o.flush();
    }

    /** Direcciones que usa la página por dentro (no se abren directamente en el navegador). */
    private static boolean isApi(String path) {
        for (String p : new String[]{"/export", "/import", "/profile", "/progress", "/add"}) if (path.startsWith(p)) return true;
        return false;
    }

    private static Map<String, String> parseForm(String s) throws IOException {
        Map<String, String> m = new HashMap<String, String>();
        for (String kv : s.split("&")) {
            int i = kv.indexOf('=');
            if (i <= 0) continue;
            m.put(URLDecoder.decode(kv.substring(0, i), "UTF-8"), URLDecoder.decode(kv.substring(i + 1), "UTF-8"));
        }
        return m;
    }

    private static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("'", "&#39;").replace("\"", "&quot;");
    }

    private String opt(String value, String label, String current) {
        return "<option value='" + value + "'" + (value.equals(current) ? " selected" : "") + ">" + label + "</option>";
    }

    /**
     * Guarda lo que se ha cambiado en la página. Si mientras estaba abierta se ha tocado algo en la tele (álbumes nuevos,
     * quitados, con otro nombre o en otro orden), se respeta. false: la página es de otro perfil y no se guarda nada.
     */
    private synchronized boolean save(Map<String, String> f) {
        if (f.containsKey("pf") && intOf(f.get("pf"), 0) != Prefs.profile(ctx)) return false;
        if (f.containsKey("n")) saveAlbumList(f);
        android.content.SharedPreferences.Editor e = Prefs.sp(ctx).edit();
        for (String k : new String[]{"albumMode", "albumSort"})     // solo si se ha cambiado en la página
            if (f.containsKey(k) && !f.get(k).equals(f.get(k + "0"))) e.putString(k, f.get(k));
        if (f.containsKey("creditRules")) {
            String cr = f.get("creditRules").replace("\r", "").trim();
            if (cr.length() == 0 || cr.equals(FxLogic.DEFAULT_CREDIT_RULES.trim())) e.remove(Extras.CREDIT_RULES);
            else e.putString(Extras.CREDIT_RULES, cr);
        }
        if (f.containsKey("musicRadio")) {
            String mr = val(f, "musicRadio");
            // vacío = no tocar si hay una emisora de la lista elegida; solo borra si había una propia
            if (mr.length() > 0 || customRadio(ctx).length() > 0) e.putString("musicRadio", mr);
        }
        e.apply();
        return true;
    }

    private void saveAlbumList(Map<String, String> f) {
        final List<String> order = new ArrayList<String>();                       // orden actual en la tele
        Map<String, Prefs.Album> cur = new HashMap<String, Prefs.Album>();
        for (Prefs.Album a : Prefs.albums(ctx)) { order.add(a.url); cur.put(a.url, a); }
        List<Prefs.Album> list = new ArrayList<Prefs.Album>();
        java.util.Set<String> known = new java.util.HashSet<String>(), have = new java.util.HashSet<String>();
        int n = intOf(f.get("n"), 0), last = -1;
        boolean moved = false;
        for (int i = 0; i < n; i++) {
            String url = val(f, "url" + i), name = val(f, "name" + i), old = val(f, "old" + i);
            boolean show = f.containsKey("show" + i);
            int pos = intOf(f.get("pos" + i), i);
            if (pos < last) moved = true;
            last = pos;
            if (old.length() == 0) old = url;
            known.add(old);
            if (url.length() == 0 || f.containsKey("del" + i)) continue;
            Prefs.Album now = cur.get(old);
            if (now == null) continue;                                            // se ha quitado en la tele
            if (f.containsKey("was" + i) && val(f, "was" + i).equals((show ? "1" : "0") + name)) { name = now.name; show = now.show; }
            if (have.add(url)) list.add(new Prefs.Album(url, name, show));
        }
        if (!moved) java.util.Collections.sort(list, new java.util.Comparator<Prefs.Album>() {
            public int compare(Prefs.Album a, Prefs.Album b) { return at(a.url) - at(b.url); }
            private int at(String u) { int i = order.indexOf(u); return i < 0 ? order.size() : i; }
        });
        for (String u : order) if (!known.contains(u) && have.add(u)) list.add(cur.get(u));      // añadidos después de abrir la página
        String nu = val(f, "urlnew");
        if (nu.length() > 0 && have.add(nu)) list.add(new Prefs.Album(nu, val(f, "namenew"), true));
        Prefs.saveAlbums(ctx, list);
        for (Prefs.Album a : list) {
            Prefs.Album o = cur.get(a.url);
            if (o != null && !o.name.equals(a.name)) Prefs.albumRenamed(ctx, a.url, titleOf(o), titleOf(a));
        }
    }

    private String titleOf(Prefs.Album a) {
        if (a.name.length() > 0) return a.name;
        String[] info = Prefs.albumInfo(ctx, a.url);
        return info == null ? "" : info[0];
    }

    /** Icono de la lista (/img/pi/N.png) o el del perfil en uso (/img/pp.png), como PNG blanco sobre transparente o su foto. */
    private byte[] profileIconPng(String path) {
        try {
            android.graphics.Bitmap bm = null;
            int id = Prefs.profile(ctx);
            if (path.startsWith("/img/pp.png")) {
                java.io.File f = Prefs.profileImageFile(ctx, id);
                if (f != null) bm = android.graphics.BitmapFactory.decodeFile(f.getPath());
            }
            if (bm == null) {
                int res;
                if (path.startsWith("/img/pi/")) {
                    int n = Integer.parseInt(path.substring(8).split("\\.")[0]);
                    res = Ui.PROFILE_ICONS[Math.max(0, Math.min(Ui.PROFILE_ICONS.length - 1, n))];
                } else res = Ui.profileIcon(ctx, id);
                android.graphics.drawable.Drawable d = ctx.getResources().getDrawable(res);
                bm = android.graphics.Bitmap.createBitmap(96, 96, android.graphics.Bitmap.Config.ARGB_8888);
                android.graphics.Canvas cv = new android.graphics.Canvas(bm);
                d.setBounds(8, 8, 88, 88);
                d.draw(cv);
            }
            java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
            bm.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, bo);
            return bo.toByteArray();
        } catch (Throwable t) {
            return new byte[0];
        }
    }

    /** Nombre e icono (de la lista o una foto) del perfil en uso, desde la web del móvil. */
    private String saveProfile(Map<String, String> f) {
        try {
            if (f.containsKey("forget")) {       // código olvidado de otro perfil: se quita con el PIN de la tele
                int fid = intOf(f.get("forget"), -1);
                if (fid < 0 || !Prefs.hasCode(ctx, fid)) return "ER\nEse perfil ya no tiene código.";
                Prefs.setCode(ctx, fid, null);
                if (listener != null) listener.onProfile();
                return "OK\n\u2714 Código quitado.";
            }
            int id = Prefs.profile(ctx);
            if (f.containsKey("pf") && intOf(f.get("pf"), id) != id)
                return "ER\nEn la tele se ha cambiado de perfil. Vuelve a cargar esta página.";
            String name = val(f, "name");
            if (id != 0 && name.length() > 0) Prefs.renameProfile(ctx, id, name.length() > 20 ? name.substring(0, 20) : name);
            String img = val(f, "img");
            if (img.length() > 0) {
                int c = img.indexOf(',');
                byte[] b = android.util.Base64.decode(c >= 0 ? img.substring(c + 1) : img, android.util.Base64.DEFAULT);
                android.graphics.Bitmap bm = android.graphics.BitmapFactory.decodeByteArray(b, 0, b.length);
                if (bm == null || !Prefs.setProfileImage(ctx, id, bm)) return "ER\nNo he podido leer esa imagen.";
            } else if (val(f, "icon").length() > 0) {
                int ic = intOf(f.get("icon"), -1);
                if (ic >= 0) Prefs.setProfileIcon(ctx, id, ic);
            }
            String code = val(f, "code").trim();
            String msg = "\u2714 Perfil guardado.";
            if (code.equals("none")) {
                Prefs.setCode(ctx, id, null);
                msg = "\u2714 Código quitado.";
            } else if (code.length() > 0) {
                if (!code.matches("\\d{4}")) return "ER\nEl código son 4 cifras.";
                Prefs.setCode(ctx, id, code);
                msg = "\u2714 Perfil guardado con su código.";
            }
            if (listener != null) listener.onProfile();
            return "OK\n" + msg;
        } catch (Throwable t) {
            return "ER\nNo se pudo guardar: " + esc(String.valueOf(t.getMessage()));
        }
    }

    private static int intOf(String s, int def) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return def; }
    }

    // ---- copia de seguridad (exportar / importar)
    private String exportJson() {
        try {
            org.json.JSONObject o;
            if (Prefs.profilesOn(ctx) || Prefs.profiles(ctx).size() > 1) {
                // con perfiles (aunque estén desactivados, para no perderlos): lo de arriba es «Familia», y los demás perfiles (con su nombre e icono) van en «profiles»
                Prefs.forceProfile(0);
                try { o = coreJson(); } finally { Prefs.forceProfile(null); }
                org.json.JSONObject pr = Prefs.exportProfiles(ctx);
                org.json.JSONObject data = new org.json.JSONObject();
                for (String[] p : Prefs.profiles(ctx)) {
                    int id = Integer.parseInt(p[0]);
                    if (id == 0) continue;
                    Prefs.forceProfile(id);
                    try { data.put(p[0], coreJson()); } finally { Prefs.forceProfile(null); }
                }
                pr.put("data", data);
                o.put("profiles", pr);
            } else o = coreJson();
            o.put("places", GeoIndex.get(ctx).exportPlaces());   // nombres de lugar ya calculados
            o.put("cams", GeoIndex.get(ctx).exportCams());   // cámaras ya leídas (Estadísticas)
            o.put("geo", GeoIndex.get(ctx).exportGeo());     // coordenadas ya leídas: «clave,lat,lon» por foto
            return o.toString();
        } catch (Exception e) {
            return "";
        }
    }

    /** Lo que guarda cada perfil: álbumes, ajustes, ocultas, favoritas y todo lo «extra» (funciones extra, portadas, pies de foto…). */
    private org.json.JSONObject coreJson() throws org.json.JSONException {
        org.json.JSONObject o = new org.json.JSONObject();
        o.put("fotostv", 1);
        org.json.JSONArray al = new org.json.JSONArray();
        for (Prefs.Album a : Prefs.albums(ctx))
            al.put(new org.json.JSONObject().put("url", a.url).put("name", a.name).put("show", a.show));
        o.put("albums", al);
        org.json.JSONObject s = new org.json.JSONObject();
        s.put("interval", Prefs.interval(ctx)).put("fit", Prefs.fit(ctx)).put("order", Prefs.order(ctx))
         .put("albumMode", Prefs.albumMode(ctx)).put("resume", Prefs.resume(ctx))
         .put("video", Prefs.video(ctx)).put("sound", Prefs.sound(ctx)).put("clock", Prefs.clock(ctx))
         .put("showAlbum", Prefs.showAlbum(ctx)).put("showDate", Prefs.showDate(ctx))
         .put("showPlace", Prefs.showPlace(ctx))
         .put("musicMode", Prefs.musicMode(ctx)).put("musicRadio", Prefs.musicRadio(ctx))
         .put("musicFolder", Prefs.musicFolder(ctx)).put("musicVol", Prefs.musicVol(ctx))
         .put("musicDream", Prefs.musicDream(ctx));
        // el límite de espacio depende de cada aparato: solo viaja si se ha elegido a mano
        if (Prefs.sp(ctx).contains("thumbMB")) s.put("thumbMB", Prefs.thumbMB(ctx));
        if (Prefs.sp(ctx).contains("videoMB")) s.put("videoMB", Prefs.videoMB(ctx));
        o.put("settings", s);
        org.json.JSONArray hid = new org.json.JSONArray();
        for (String k : Prefs.hidden(ctx)) hid.put(k);
        o.put("hidden", hid);
        org.json.JSONArray fv = new org.json.JSONArray();
        for (String k : Prefs.favs(ctx)) fv.put(k);
        o.put("favs", fv);
        o.put("extra", exportExtra());                    // portadas, orden de álbumes, columnas, inicio/cierre automático, Projectivy…
        return o;
    }

    private static final String[] EXTRA_KEYS = {"albumSort", "albumCols", "photoCols", "photoShape", "photoFmt", "vq",
        "idleMin", "autoStopMin", "pv_albums", "pv_all", "pv_fit", "pv_vert", "pv_videos"};

    /** Claves que viajan en la copia «extra»: portadas, funciones extra, pies de foto, música por álbum y álbumes virtuales. */
    private static final String[] EXTRA_PREFIXES = {"cover_", "fx_", "cap_", "amusic_"};

    private boolean isExtra(String k) {
        for (String p : EXTRA_PREFIXES) if (k.startsWith(p)) return true;
        if ("valbums".equals(k)) return true;
        for (String x : EXTRA_KEYS) if (x.equals(k)) return true;
        return false;
    }

    /** Ajustes sueltos (con su tipo) y portadas fijadas. */
    private org.json.JSONObject exportExtra() throws org.json.JSONException {
        org.json.JSONObject x = new org.json.JSONObject();
        for (Map.Entry<String, ?> en : Prefs.sp(ctx).getAll().entrySet()) {
            String k = en.getKey();
            Object v = en.getValue();
            if (!isExtra(k) || v == null) continue;
            org.json.JSONObject t = new org.json.JSONObject();
            if (v instanceof Boolean) t.put("t", "b").put("v", v);
            else if (v instanceof Integer) t.put("t", "i").put("v", v);
            else if (v instanceof Long) t.put("t", "l").put("v", v);
            else if (v instanceof String) t.put("t", "s").put("v", v);
            else if (v instanceof java.util.Set) t.put("t", "a").put("v", new org.json.JSONArray((java.util.Set<?>) v));   // álbumes elegidos para Projectivy
            else continue;
            x.put(k, t);
        }
        return x;
    }

    /** Grupo de una clave extra: su prefijo («cap_», «fx_»…) o la propia clave. */
    private static String groupOf(String k) {
        for (String p : EXTRA_PREFIXES) if (k.startsWith(p)) return p;
        return k;
    }

    /** Ajustes sueltos de toda la vida (no se borran si la copia no los trae). */
    private static boolean isFixed(String k) {
        for (String x : EXTRA_KEYS) if (x.equals(k)) return true;
        return false;
    }

    private void importExtra(org.json.JSONObject x) {
        android.content.SharedPreferences sp = Prefs.sp(ctx);
        android.content.SharedPreferences.Editor e = sp.edit();
        // lo de la copia sustituye a lo de ahora, pero solo en lo que la copia trae: una copia antigua (sin funciones
        // extra, pies de foto, música por álbum o álbumes virtuales) no borra nada de eso. Las portadas, como siempre.
        java.util.Set<String> brings = new java.util.HashSet<String>();
        brings.add("cover_");
        java.util.Iterator<String> ks = x.keys();
        while (ks.hasNext()) brings.add(groupOf(ks.next()));
        for (String k : new ArrayList<String>(sp.getAll().keySet()))
            if (!isFixed(k) && isExtra(k) && brings.contains(groupOf(k))) e.remove(k);
        java.util.Iterator<String> it = x.keys();
        while (it.hasNext()) {
            String k = it.next();
            if (!isExtra(k)) continue;
            org.json.JSONObject t = x.optJSONObject(k);
            if (t == null) continue;
            String ty = t.optString("t");
            if ("b".equals(ty)) e.putBoolean(k, t.optBoolean("v"));
            else if ("i".equals(ty)) e.putInt(k, t.optInt("v"));
            else if ("l".equals(ty)) e.putLong(k, t.optLong("v"));
            else if ("s".equals(ty)) e.putString(k, t.optString("v"));
            else if ("a".equals(ty)) {
                org.json.JSONArray a = t.optJSONArray("v");
                java.util.Set<String> set = new java.util.HashSet<String>();
                if (a != null) for (int i = 0; i < a.length(); i++) set.add(a.optString(i));
                e.putStringSet(k, set);
            }
        }
        e.apply();
    }

    String importJson(Map<String, String> f) {
        try {
            org.json.JSONObject o = new org.json.JSONObject(val(f, "data"));
            if (!o.has("fotostv")) return "ER\nEse texto no parece una copia de FotosTV.";
            int n;
            org.json.JSONObject pr = o.optJSONObject("profiles");
            if (pr != null && (pr.optBoolean("on") || pr.has("data"))) {
                // la copia trae perfiles: lo de arriba es «Familia» y cada perfil lleva lo suyo
                int was = Prefs.profile(ctx);
                String code = Prefs.codeMark(ctx, was);
                Prefs.importProfiles(ctx, pr);
                Prefs.leaveIfLocked(ctx, was, code);
                Prefs.forceProfile(0);
                try { n = importCore(o); } finally { Prefs.forceProfile(null); }
                org.json.JSONObject data = pr.optJSONObject("data");
                if (data != null) {
                    java.util.Iterator<String> ids = data.keys();
                    while (ids.hasNext()) {
                        String id = ids.next();
                        org.json.JSONObject core = data.optJSONObject(id);
                        if (core == null) continue;
                        Prefs.forceProfile(Integer.parseInt(id));
                        try { importCore(core); } finally { Prefs.forceProfile(null); }
                    }
                }
            } else n = importCore(o);
            int geo = GeoIndex.get(ctx).importGeo(o.optString("geo", ""));
            GeoIndex.get(ctx).importPlaces(o.optJSONArray("places"));
            int cams = GeoIndex.get(ctx).importCams(o.optJSONObject("cams"));
            if (geo > 0) GeoService.start(ctx);
            if (listener != null) { listener.onSaved(); listener.onProfile(); }
            else SettingsActivity.recheck = true;       // copia de otra tele: se comprueban al volver a la pantalla principal
            return "OK\n\u2714 Importado: " + n + " álbumes" + (geo > 0 ? " y la ubicación de " + geo + " fotos" : "") + (cams > 0 ? (geo > 0 ? ", " : " y ") + "la cámara de " + cams + " fotos" : "") + ". La tele los está comprobando.";
        } catch (Exception e) {
            return "ER\nNo se pudo leer ese texto: " + esc(String.valueOf(e.getMessage()));
        }
    }

    /** Importa álbumes, ajustes, ocultas, favoritas y extras en el perfil que toque (el del hilo o el en uso). Devuelve cuántos álbumes. */
    private int importCore(org.json.JSONObject o) throws Exception {
        List<Prefs.Album> list = new ArrayList<Prefs.Album>();
        org.json.JSONArray al = o.optJSONArray("albums");
        if (al != null) for (int i = 0; i < al.length(); i++) {
            org.json.JSONObject a = al.getJSONObject(i);
            String u = a.optString("url", "").trim();
            if (u.length() > 0) list.add(new Prefs.Album(u, a.optString("name", ""), a.optBoolean("show", true)));
        }
        Prefs.saveAlbums(ctx, list);
        org.json.JSONObject s = o.optJSONObject("settings");
        if (s != null) {
            android.content.SharedPreferences.Editor e = Prefs.sp(ctx).edit();
            String[] ints = {"interval", "thumbMB", "videoMB", "musicVol"};
            String[] strs = {"fit", "order", "albumMode", "musicMode", "musicRadio", "musicFolder"};
            String[] bools = {"resume", "video", "sound", "clock", "showAlbum", "showDate", "showPlace", "musicDream"};
            for (String k : ints) if (s.has(k)) e.putInt(k, s.optInt(k));
            for (String k : strs) if (s.has(k)) e.putString(k, s.optString(k));
            for (String k : bools) if (s.has(k)) e.putBoolean(k, s.optBoolean(k));
            e.apply();
        }
        org.json.JSONArray hid = o.optJSONArray("hidden");
        if (hid != null) {
            java.util.Set<String> hs = new java.util.HashSet<String>();
            for (int i = 0; i < hid.length(); i++) hs.add(hid.getString(i));
            Prefs.sp(ctx).edit().putStringSet("hidden", hs).apply();
        }
        org.json.JSONArray fv = o.optJSONArray("favs");
        if (fv != null) {
            java.util.Set<String> fs = new java.util.HashSet<String>();
            for (int i = 0; i < fv.length(); i++) fs.add(fv.getString(i));
            Prefs.sp(ctx).edit().putStringSet("favs", fs).apply();
        }
        org.json.JSONObject ex = o.optJSONObject("extra");
        if (ex != null) importExtra(ex);
        return list.size();
    }

    private static String val(Map<String, String> f, String k) {
        String v = f.get(k);
        return v == null ? "" : v.trim();
    }

    private String chk(String name, String label, boolean on) {
        return "<label class='chk'><input type='checkbox' name='" + name + "'" + (on ? " checked" : "")
                + "> " + label + "</label>";
    }

    /** Añade un álbum al momento (sin pulsar Guardar) y devuelve la lista actualizada. */
    private String add(Map<String, String> f) {
        String url = val(f, "url"), name = val(f, "name");
        String msg;
        boolean ok = false;
        if (url.length() == 0) {
            msg = "Pega primero el enlace del álbum.";
        } else {
            boolean dup = false;
            for (Prefs.Album al : Prefs.albums(ctx)) if (al.url.equals(url)) dup = true;
            if (dup) {
                msg = "Ese álbum ya estaba añadido.";
            } else {
                try {
                    AlbumFetcher.AlbumData d = AlbumFetcher.fetchAlbum(url);
                    Prefs.saveAlbumCache(ctx, url, d);
                    List<Prefs.Album> l = Prefs.albums(ctx);
                    l.add(new Prefs.Album(url, name, true));
                    Prefs.saveAlbums(ctx, l);
                    String t = name.length() > 0 ? name : (d.title.length() > 0 ? d.title : "Álbum");
                    msg = "✔ «" + esc(t) + "» añadido (" + d.items.size() + " elementos).";
                    ok = true;
                    if (listener != null) listener.onSaved();
                } catch (Exception e) {
                    msg = "✖ No se pudo añadir: " + esc(String.valueOf(e.getMessage()));
                }
            }
        }
        return (ok ? "OK" : "ER") + "\n" + msg + "\n" + albumsHtml();
    }

    // ---- importación en lote (en segundo plano, con progreso)
    // común a todas las instancias: la web se cierra y se abre con la pantalla, y la importación sigue
    private static final StringBuilder batchLog = new StringBuilder();
    private static volatile boolean batchRunning;

    private static void logLine(String l) { synchronized (batchLog) { batchLog.append(l).append("<br>"); } }

    private String addMany(Map<String, String> f) {
        if (batchRunning) return "ER\nYa hay una importación en marcha.\n";
        String raw = val(f, "urls");
        final List<String> urls = new ArrayList<String>();
        for (String tok : raw.split("[\\s,;]+")) {
            String u = tok.trim();
            if (u.startsWith("http") && !urls.contains(u)) urls.add(u);
        }
        if (urls.isEmpty()) return "ER\nNo veo ningún enlace. Pega uno por línea.\n";
        if (urls.size() > 100) return "ER\nMáximo 100 enlaces cada vez (has pegado " + urls.size() + ").\n";
        synchronized (batchLog) { batchLog.setLength(0); }
        batchRunning = true;
        final int prof = Prefs.profile(ctx);         // aunque se cambie de perfil a mitad, todos van al mismo
        new Thread(new Runnable() {
            public void run() {
                int added = 0, dup = 0, bad = 0, i = 0;
                Prefs.forceProfile(prof);
                try {
                    for (String url : urls) {
                        i++;
                        String tag = i + "/" + urls.size() + " ";
                        boolean exists = false;
                        for (Prefs.Album al : Prefs.albums(ctx)) if (al.url.equals(url)) exists = true;
                        if (exists) { dup++; logLine(tag + "\u21BA ya estaba añadido"); continue; }
                        try {
                            AlbumFetcher.AlbumData d = AlbumFetcher.fetchAlbum(url);
                            Prefs.saveAlbumCache(ctx, url, d);
                            synchronized (WebConfigServer.this) {
                                List<Prefs.Album> l = Prefs.albums(ctx);
                                l.add(new Prefs.Album(url, "", true));
                                Prefs.saveAlbums(ctx, l);
                            }
                            added++;
                            logLine(tag + "\u2714 «" + esc(d.title.length() > 0 ? d.title : "Álbum")
                                    + "» (" + d.items.size() + " elementos)");
                        } catch (Exception e) {
                            bad++;
                            logLine(tag + "\u2716 error: " + esc(String.valueOf(e.getMessage())));
                        }
                    }
                } finally {
                    logLine("<b>Terminado: " + added + " añadidos, " + dup + " repetidos, " + bad + " con error.</b>");
                    batchRunning = false;
                    if (listener != null) listener.onSaved();
                }
            }
        }).start();
        return "OK\nImportando " + urls.size() + " enlaces…\n";
    }

    private String progress() {
        String log;
        synchronized (batchLog) { log = batchLog.toString(); }
        return (batchRunning ? "RUN" : "END") + "\n" + log.replace("\n", " ") + "\n" + albumsHtml();
    }

    private String albumsHtml() {
        List<Prefs.Album> albums = Prefs.albums(ctx);
        StringBuilder sb = new StringBuilder();
        sb.append("<input type='hidden' name='n' value='").append(albums.size()).append("'>")
          .append("<input type='hidden' name='pf' value='").append(Prefs.profile(ctx)).append("'>");
        if (albums.isEmpty()) sb.append("<p class='muted'>Todavía no hay álbumes.</p>");
        for (int i = 0; i < albums.size(); i++) {
            Prefs.Album al = albums.get(i);
            String[] info = Prefs.albumInfo(ctx, al.url);
            String title = info != null && info[0].length() > 0 ? info[0] : "Nombre (opcional)";
            int count = info != null ? Integer.parseInt(info[2]) : 0;
            sb.append("<div class='card'>")
              .append("<input name='name").append(i).append("' placeholder='").append(esc(title))
              .append("' value='").append(esc(al.name)).append("'>")
              .append("<input name='url").append(i).append("' type='url' value='").append(esc(al.url)).append("'>")
              .append("<input name='old").append(i).append("' type='hidden' value='").append(esc(al.url)).append("'>")
              .append("<input name='was").append(i).append("' type='hidden' value='").append(al.show ? "1" : "0").append(esc(al.name.trim())).append("'>")
              .append("<input name='pos").append(i).append("' type='hidden' value='").append(i).append("'>")
              .append("<div class='row'>")
              .append(chk("show" + i, "Mostrar", al.show))
              .append("<span class='muted'>").append(count > 0 ? count + " elementos" : "sin cargar")
              .append(!al.show && "selected".equals(Prefs.albumMode(ctx)) ? " \u00B7 oculto" : "").append("</span>")
              .append(chk("del" + i, "Quitar", false))
              .append("</div><div class='row2'>")
              .append("<button type='button' class='sec' onclick='mv(this,-1)'>\u2191 Subir</button>")
              .append("<button type='button' class='sec' onclick='mv(this,1)'>\u2193 Bajar</button>")
              .append("<button type='button' class='sec danger' style='background:#c62839;flex:0 0 58px' title='Borrar álbum' aria-label='Borrar álbum' onclick='delOne(this)'>\uD83D\uDDD1</button>")
              .append("</div></div>");
        }
        return sb.toString();
    }

    private String form() {
        String mode = Prefs.albumMode(ctx);
        StringBuilder sb = new StringBuilder();
        if (Prefs.profilesOn(ctx)) {
            int pid = Prefs.profile(ctx);
            sb.append("<h2>Perfil en uso</h2><div class='card'><div class='row' style='justify-content:flex-start'>")
              .append("<img id='ppv' src='/img/pp.png?t=").append(System.currentTimeMillis()).append("' width='56' height='56' style='border-radius:12px;background:#22364f;padding:6px;box-sizing:border-box'>")
              .append("<input id='pn' maxlength='20' value='").append(esc(Prefs.profileName(ctx, pid))).append("'").append(pid == 0 ? " disabled" : "").append(">")
              .append("</div><button type='button' class='sec' onclick=\"var g=document.getElementById('pig');g.style.display=g.style.display=='flex'?'none':'flex'\">🎨 Elegir icono ▾</button>")
              .append("<div id='pig' style='display:none;flex-wrap:wrap;gap:8px;margin:8px 0'>");
            for (int i = 0; i < Ui.PROFILE_ICONS.length; i++)
                sb.append("<img src='/img/pi/").append(i).append(".png' width='46' height='46' onclick='pickIcon(").append(i)
                  .append(",this)' style='background:#22364f;border-radius:10px;padding:6px;box-sizing:border-box;border:2px solid transparent'>");
            sb.append("</div><button type='button' class='sec' onclick=\"document.getElementById('pif').click()\">📷 Usar una foto</button>")
              .append("<input type='file' id='pif' accept='image/*' style='display:none' onchange='pickImg(this)'>")
              .append("<p class='muted'>Código para entrar a este perfil desde la tele (4 cifras). Déjalo vacío para no cambiarlo.")
              .append(Prefs.hasCode(ctx, pid) ? " Ahora tiene código." : " Ahora no tiene código.").append("</p>")
              .append("<input id='pc' type='tel' inputmode='numeric' maxlength='4' placeholder='Código de 4 cifras' autocomplete='off'>");
            if (Prefs.hasCode(ctx, pid)) sb.append("<button type='button' class='sec' onclick=\"saveProfile('none')\">Quitar el código</button>");
            sb.append("<button type='button' class='sec' onclick='saveProfile()'>Guardar perfil</button>");
            for (String[] p : Prefs.profiles(ctx)) {
                int oid = Integer.parseInt(p[0]);
                if (oid != pid && Prefs.hasCode(ctx, oid))
                    sb.append("<button type='button' class='sec' onclick='forgetCode(").append(oid).append(")'>¿Olvidado? Quitar el código de «").append(esc(p[1])).append("»</button>");
            }
            sb.append("<input type='hidden' id='pfid' value='").append(pid).append("'><p id='pm' class='muted'></p></div>");
        }
        sb.append("<form method='post' action='/save'>")
          .append("<input type='hidden' name='albumMode0' value='").append(esc(mode)).append("'>")
          .append("<input type='hidden' name='albumSort0' value='").append(esc(Prefs.albumSort(ctx))).append("'>");
        sb.append("<h2>Copia de seguridad</h2><p class='muted'>Para pasar álbumes (con su orden, nombres y portadas), ajustes (también los de las funciones extra), perfiles, favoritas y ubicaciones ya revisadas a otro dispositivo: pulsa «Exportar» (se copia solo al portapapeles), y en el otro pégalo aquí y pulsa «Importar» (sustituye lo que haya). También puedes «Exportar a archivo» e «Importar archivo».</p>")
          .append("<textarea id='bk' rows='5' placeholder='Aquí aparece la copia, o pega la que quieras importar'></textarea>")
          .append("<div class='row2'><button type='button' class='sec' onclick='expBk()'>📤 Exportar</button>")
          .append("<button type='button' class='sec' onclick='impBk()'>📥 Importar</button></div>")
          .append("<div class='row2' style='margin-top:10px'><button type='button' class='sec' onclick='expFile()'>💾 Exportar a archivo</button>")
          .append("<button type='button' class='sec' onclick=\"document.getElementById('bkf').click()\">📂 Importar archivo</button></div>")
          .append("<input type='file' id='bkf' accept='.json,.txt,application/json,text/plain' style='display:none' onchange='impFile(this)'>")
          .append("<p id='bkm' class='muted'></p>");
        sb.append("<h2>Emisora propia</h2><p class='muted'>La música (apagada, radio o carpeta, volumen…) se elige en la tele, en Ajustes. Aquí solo hace falta pegar la dirección de una emisora que no esté en la lista.</p>")
          .append("<input name='musicRadio' type='url' placeholder='https://… (dirección de la emisora)' value='")
          .append(esc(customRadio(ctx))).append("'>");
        sb.append("<h2>Autor de las fotos</h2><p class='muted'>Con la opción «Autor» activada en Ajustes, la tele pone «© nombre» abajo a la derecha. Aquí se decide quién es cada foto: una regla por línea, gana la primera que encaje. «cámara:» mira el nombre de la cámara (con «-» delante, lo que no debe llevar); «archivo:» mira con qué empieza el nombre del archivo. Para volver a las reglas de partida, borra todo y guarda.</p>")
          .append("<textarea name='creditRules' rows='12' spellcheck='false'>")
          .append(esc(Extras.str(ctx, Extras.CREDIT_RULES, "").length() > 0 ? Extras.str(ctx, Extras.CREDIT_RULES, "") : FxLogic.DEFAULT_CREDIT_RULES))
          .append("</textarea>");
        sb.append("<button type='submit'>💾 Guardar</button>");
        StringBuilder alb = new StringBuilder();
        alb.append("<h2>Álbumes</h2>");
        alb.append("<div class='card new'><b>Añadir álbum</b>")
          .append("<input id='nu' type='url' placeholder='https://photos.app.goo.gl/…'>")
          .append("<input id='nn' placeholder='Nombre (opcional; si no, el del álbum)'>")
          .append("<button type='button' id='addb' class='sec' onclick='addAlbum()'>➕ Añadir este álbum</button>")
          .append("<p id='msg' class='muted'></p></div>");
        alb.append("<div class='card new'><b>Añadir varios álbumes a la vez</b>")
          .append("<p class='muted'>Pega los enlaces, uno debajo de otro.</p>")
          .append("<textarea id='nm' rows='6' placeholder='https://photos.app.goo.gl/…&#10;https://photos.app.goo.gl/…'></textarea>")
          .append("<button type='button' id='addm' class='sec' onclick='addMany()'>➕ Importar todos</button>")
          .append("<p id='bmsg' class='muted'></p></div>");
        String asort = Prefs.albumSort(ctx);
        alb.append("<label>Orden de los álbumes en el explorador de la tele</label><select name='albumSort'>")
          .append(opt("manual", "Manual (el de esta lista)", asort))
          .append(opt("newest", "Por la última foto: el más reciente primero", asort))
          .append(opt("oldest", "Por la última foto: el más antiguo primero", asort))
          .append("</select><p class='muted'>La fecha es la de captura de la foto más reciente de cada álbum.</p>");
        alb.append("<label>¿Qué álbumes mostrar?</label><select name='albumMode'>")
          .append(opt("all", "Todos", mode)).append(opt("selected", "Solo los marcados con «Mostrar»", mode))
          .append("</select><p class='muted'>Con «Todos» la casilla «Mostrar» no se tiene en cuenta. "
                + "«Quitar» borra el álbum de la lista al guardar.</p>");
        alb.append("<div class='row2'><button type='button' class='sec' onclick='markAll(true)'>✅ Marcar todos</button>")
          .append("<button type='button' class='sec' onclick='markAll(false)'>⬜ Desmarcar todos</button></div>")
          .append("<button type='button' class='sec danger' onclick='delAll()'>🗑 Quitar todos los álbumes…</button>")
          .append("<p class='muted'>Para ordenarlos a mano usa «Subir» y «Bajar» en cada álbum y pulsa «Guardar» abajo.</p>")
          .append("<div id='albums'>").append(albumsHtml()).append("</div>");
        sb.append(alb);
        sb.append("<button type='submit'>💾 Guardar</button></form>");
        return page(sb.toString());
    }

    private static final String SCRIPT = "<script>"
        + "function delOne(b){var c=b;while(c&&!(c.className||'').match(/(^| )card( |$)/))c=c.parentNode;if(!c)return;"
        + "var k=c.querySelector('input[type=checkbox][name^=del]');if(!k)return;"
        + "if(!confirm('¿Borrar este álbum de la lista?\\n\\nLas fotos NO se borran de Google Fotos. Se guardarán también los demás cambios.'))return;"
        + "k.checked=true;document.querySelector('form').submit();}"
        + "function delAll(){var c=document.querySelectorAll('#albums input[type=checkbox][name^=del]');"
        + "if(!c.length){alert('No hay álbumes que quitar.');return;}"
        + "if(!confirm('\u26A0 Se quitarán los '+c.length+' álbumes de la lista.\\n\\n'"
        + "+'Las fotos NO se borran de Google Fotos, pero tendrás que volver a añadir los enlaces uno a uno.\\n\\n'"
        + "+'¿Quitar todos?'))return;"
        + "for(var i=0;i<c.length;i++)c[i].checked=true;document.querySelector('form').submit();}"
        + "function renum(){var cs=document.querySelectorAll('#albums .card');"
        + "for(var i=0;i<cs.length;i++){var ins=cs[i].querySelectorAll('input');"
        + "for(var j=0;j<ins.length;j++){ins[j].name=ins[j].name.replace(/[0-9]+$/,i);}}}"
        + "function mv(b,d){var c=b;while(c&&!(c.className||'').match(/(^| )card( |$)/))c=c.parentNode;if(!c)return;"
        + "var p=c.parentNode;if(d<0){var s=c.previousElementSibling;if(s&&(s.className||'').indexOf('card')>=0)p.insertBefore(c,s);}"
        + "else{var s2=c.nextElementSibling;if(s2&&(s2.className||'').indexOf('card')>=0)p.insertBefore(s2,c);}"
        + "renum();c.scrollIntoView({block:'center'});}"
        + "function markAll(v){var c=document.querySelectorAll('#albums input[type=checkbox][name^=show]');"
        + "for(var i=0;i<c.length;i++)c[i].checked=v;}"
        + "function addAlbum(){var u=document.getElementById('nu'),n=document.getElementById('nn'),"
        + "m=document.getElementById('msg'),b=document.getElementById('addb');"
        + "if(!u.value.trim()){m.textContent='Pega primero el enlace del álbum.';return;}"
        + "b.disabled=true;m.textContent='Recargando álbum…';"
        + "var x=new XMLHttpRequest();x.open('POST','/add');"
        + "x.setRequestHeader('Content-Type','application/x-www-form-urlencoded');"
        + "x.onload=function(){var t=x.responseText,i=t.indexOf('\\n'),j=t.indexOf('\\n',i+1);"
        + "if(x.status!=200){m.textContent=t.substring(i+1);b.disabled=false;return;}"
        + "var ok=t.substring(0,i)=='OK';m.innerHTML=t.substring(i+1,j);"
        + "document.getElementById('albums').innerHTML=t.substring(j+1);"
        + "if(ok){u.value='';n.value='';u.focus();}b.disabled=false;};"
        + "x.onerror=function(){m.textContent='No hay conexión con la Shield.';b.disabled=false;};"
        + "x.send('url='+encodeURIComponent(u.value.trim())+'&name='+encodeURIComponent(n.value.trim()));}"
        + "var pIcon='',pImg='';"
        + "function pickIcon(i,el){pIcon=i;pImg='';document.getElementById('pig').style.display='none';var l=el.parentNode.querySelectorAll('img');for(var j=0;j<l.length;j++)l[j].style.borderColor='transparent';el.style.borderColor='#3d8bfd';document.getElementById('ppv').src=el.src;}"
        + "function pickImg(inp){var f=inp.files[0];if(!f)return;var r=new FileReader();r.onload=function(){var im=new Image();im.onload=function(){"
        + "var c=document.createElement('canvas');c.width=c.height=160;var s=Math.min(im.width,im.height);"
        + "c.getContext('2d').drawImage(im,(im.width-s)/2,(im.height-s)/2,s,s,0,0,160,160);pImg=c.toDataURL('image/png');pIcon='';"
        + "document.getElementById('ppv').src=pImg;};im.src=r.result;};r.readAsDataURL(f);}"
        + "function saveProfile(cd){var m=document.getElementById('pm'),x=new XMLHttpRequest();x.open('POST','/profile');cd=cd||document.getElementById('pc').value;"
        + "x.setRequestHeader('Content-Type','application/x-www-form-urlencoded');"
        + "x.onload=function(){var t=x.responseText,i=t.indexOf('\\n');m.textContent=t.substring(i+1);};"
        + "x.onerror=function(){m.textContent='No hay conexión con la tele.';};"
        + "x.send('pf='+document.getElementById('pfid').value+'&name='+encodeURIComponent(document.getElementById('pn').value)+'&icon='+pIcon+'&img='+encodeURIComponent(pImg)+'&code='+encodeURIComponent(cd));}"
        + "function forgetCode(id){if(!confirm('¿Quitar el código de ese perfil? Cualquiera podrá entrar en él desde la tele.'))return;"
        + "var m=document.getElementById('pm'),x=new XMLHttpRequest();x.open('POST','/profile');"
        + "x.setRequestHeader('Content-Type','application/x-www-form-urlencoded');"
        + "x.onload=function(){var t=x.responseText,i=t.indexOf('\\n');m.textContent=t.substring(i+1);"
        + "if(t.substring(0,i)=='OK')setTimeout(function(){location.reload();},1200);};"
        + "x.onerror=function(){m.textContent='No hay conexión con la tele.';};x.send('forget='+id);}"
        + "function badBk(x){var t=x.responseText;if(x.status==200&&t.charAt(0)=='{')return false;"
        + "document.getElementById('bkm').textContent='\u2716 '+(x.status==403?t.substring(t.indexOf('\\n')+1):'La tele no ha podido preparar la copia. Prueba otra vez.');return true;}"
        + "function expBk(){var x=new XMLHttpRequest();x.open('GET','/export');"
        + "x.onerror=function(){document.getElementById('bkm').textContent='No hay conexión con la tele.';};"
        + "x.onload=function(){if(badBk(x))return;var a=document.getElementById('bk'),m=document.getElementById('bkm');a.value=x.responseText;a.focus();a.select();"
        + "var done=function(ok){m.textContent=ok?'\u2714 Copiado al portapapeles ('+Math.round(x.responseText.length/1024)+' KB). Pégalo en el otro dispositivo con «Importar».':'No he podido copiar solo: el texto está seleccionado, copia con Ctrl+C.';};"
        + "if(navigator.clipboard&&window.isSecureContext){navigator.clipboard.writeText(x.responseText).then(function(){done(true);},function(){done(false);});}"
        + "else{var ok=false;try{ok=document.execCommand('copy');}catch(e){}done(ok);}};x.send();}"
        + "function expFile(){var x=new XMLHttpRequest();x.open('GET','/export');"
        + "x.onerror=function(){document.getElementById('bkm').textContent='No hay conexión con la tele.';};"
        + "x.onload=function(){if(badBk(x))return;var m=document.getElementById('bkm');var d=new Date(),p=function(n){return (n<10?'0':'')+n;};"
        + "var name='FotosTV_copia_'+d.getFullYear()+p(d.getMonth()+1)+p(d.getDate())+'.json';"
        + "var bl=new Blob([x.responseText],{type:'application/json'}),l=document.createElement('a');l.href=URL.createObjectURL(bl);l.download=name;"
        + "document.body.appendChild(l);l.click();document.body.removeChild(l);m.textContent='\u2714 Archivo '+name+' descargado.';};x.send();}"
        + "function impFile(f){if(!f.files||!f.files[0])return;var r=new FileReader();"
        + "r.onload=function(){document.getElementById('bk').value=r.result;f.value='';impBk();};r.readAsText(f.files[0]);}"
        + "function impBk(){var a=document.getElementById('bk'),m=document.getElementById('bkm');"
        + "if(!a.value.trim()){m.textContent='Pega primero el texto de la copia.';return;}"
        + "var ex='';try{var o=JSON.parse(a.value);if(o.profiles)ex=' También los perfiles: los que no estén en la copia se borrarán con sus álbumes y ajustes.';}catch(e){}"
        + "if(!confirm('Se sustituirán los álbumes y ajustes actuales.'+ex+' ¿Importar?'))return;"
        + "var x=new XMLHttpRequest();x.open('POST','/import');"
        + "x.setRequestHeader('Content-Type','application/x-www-form-urlencoded');"
        + "x.onload=function(){var t=x.responseText,i=t.indexOf('\\n');m.textContent=t.substring(i+1);"
        + "if(t.substring(0,i)=='OK')setTimeout(function(){location.reload();},1800);};"
        + "x.onerror=function(){m.textContent='No hay conexión con la Shield.';};"
        + "x.send('data='+encodeURIComponent(a.value));}"
        + "function poll(){var x=new XMLHttpRequest();x.open('GET','/progress');"
        + "x.onload=function(){var t=x.responseText,i=t.indexOf('\\n'),j=t.indexOf('\\n',i+1);"
        + "if(x.status!=200){document.getElementById('bmsg').textContent=t.substring(i+1);document.getElementById('addm').disabled=false;return;}"
        + "document.getElementById('bmsg').innerHTML=t.substring(i+1,j);"
        + "document.getElementById('albums').innerHTML=t.substring(j+1);"
        + "if(t.substring(0,i)=='RUN')setTimeout(poll,1500);else document.getElementById('addm').disabled=false;};"
        + "x.onerror=function(){setTimeout(poll,3000);};x.send();}"
        + "function addMany(){var a=document.getElementById('nm'),m=document.getElementById('bmsg'),b=document.getElementById('addm');"
        + "if(!a.value.trim()){m.textContent='Pega primero los enlaces.';return;}"
        + "b.disabled=true;m.textContent='Empezando…';"
        + "var x=new XMLHttpRequest();x.open('POST','/addmany');"
        + "x.setRequestHeader('Content-Type','application/x-www-form-urlencoded');"
        + "x.onload=function(){var t=x.responseText,i=t.indexOf('\\n'),j=t.indexOf('\\n',i+1);"
        + "if(t.substring(0,i)=='OK'){a.value='';poll();}else{m.textContent=t.substring(i+1,j);b.disabled=false;}};"
        + "x.onerror=function(){m.textContent='No hay conexión con la Shield.';b.disabled=false;};"
        + "x.send('urls='+encodeURIComponent(a.value));}"
        + "document.addEventListener('keydown',function(e){if(e.key=='Enter'&&(e.target.id=='nu'||e.target.id=='nn')){e.preventDefault();addAlbum();}});"
        + "</script>";

    // ---- invitados: álbum temporal
    private String guestForm(String tok) {
        return guestPage("<h2>Enseña tu álbum en esta tele</h2>"
            + "<p class='muted'>Pega el enlace de tu álbum compartido de Google Fotos. Se verá en la tele durante 2 horas y después desaparece solo, sin dejar nada guardado.</p>"
            + "<label>Enlace del álbum</label><input id='u' type='url' placeholder='https://photos.app.goo.gl/…' autocomplete='off'>"
            + "<button id='go'>Mostrar ahora</button><p id='msg' class='ok'></p>"
            + "<script>var go=document.getElementById('go'),u=document.getElementById('u'),m=document.getElementById('msg');"
            + "go.onclick=function(){var v=u.value.trim();if(!v){m.textContent='Pega primero el enlace.';return;}"
            + "go.disabled=true;m.textContent='Preparando tu álbum…';"
            + "var x=new XMLHttpRequest();x.open('POST','/g/" + tok + "/add');"
            + "x.setRequestHeader('Content-Type','application/x-www-form-urlencoded');"
            + "x.onload=function(){go.disabled=false;var t=x.responseText.split('\\n');m.textContent=t.slice(1).join(' ');if(t[0]==='OK')u.value='';};"
            + "x.onerror=function(){go.disabled=false;m.textContent='No se pudo conectar con la tele.';};"
            + "x.send('url='+encodeURIComponent(v));};</script>");
    }

    private String guestAdd(Map<String, String> f) {
        String url = val(f, "url");
        if (url.length() == 0) return "ER\nPega primero el enlace del álbum.";
        if (!url.startsWith("http")) return "ER\nEso no parece un enlace de Google Fotos.";
        try {
            // si ya es un álbum de la casa, no hace falta copiarlo: se enseña igualmente como temporal
            AlbumFetcher.AlbumData d = AlbumFetcher.fetchAlbum(url);
            if (d.items.isEmpty()) return "ER\nEse álbum no tiene fotos o el enlace no es público.";
            Guest.G g = Guest.add(ctx, url, "", d);
            if (listener != null) listener.onGuest(g.id);
            return "OK\n\u2714 Listo: «" + g.title() + "» (" + d.items.size() + " elementos) ya se está viendo en la tele. Desaparecerá en 2 horas.";
        } catch (Exception e) {
            return "ER\n\u2716 No se pudo leer ese álbum: " + String.valueOf(e.getMessage());
        }
    }

    private static String guestPage(String content) {
        return "<!doctype html><html lang='es'><head><meta charset='utf-8'>"
            + "<meta name='viewport' content='width=device-width,initial-scale=1'><title>FotosTV · Invitado</title><style>"
            + "body{font-family:-apple-system,system-ui,sans-serif;background:#0f1d2e;color:#eef;margin:0;padding:24px 16px}"
            + "img.logo{height:72px;max-width:100%;display:block;margin:0 auto 8px}h2{font-size:20px;margin:24px 0 8px;color:#8cf}"
            + ".muted{color:#9ab;font-size:15px;line-height:1.4}label{display:block;margin:22px 0 6px;font-size:15px;color:#bcd}"
            + "input{width:100%;box-sizing:border-box;font-size:17px;padding:12px;border-radius:10px;border:1px solid #456;background:#1b2d44;color:#fff}"
            + "button{margin-top:22px;width:100%;font-size:18px;padding:14px;border:0;border-radius:12px;background:#3d8bfd;color:#fff;font-weight:600}"
            + "button:disabled{opacity:.5}.ok{font-size:17px;line-height:1.4}</style></head><body>"
            + "<img class='logo' src='/img/logo2.png' alt='FotosTV'>" + content + "</body></html>";
    }

    /** Perfil en uso (solo si hay perfiles activados), para la cabecera de la web. */
    private static volatile String profileLine = "";

    private static String page(String content) {
        return "<!doctype html><html lang='es'><head><meta charset='utf-8'>"
            + "<meta name='viewport' content='width=device-width,initial-scale=1'>"
            + "<title>FotosTV</title><style>"
            + "body{font-family:-apple-system,system-ui,sans-serif;background:#0f1d2e;color:#eef;margin:0;padding:24px 16px}"
            + "img.logo{height:72px;max-width:100%;display:block;margin:0 auto 8px}.by{margin:44px 0 8px;text-align:center;font-size:15px}.by a{color:#89a;text-decoration:none}.by img{height:24px;vertical-align:middle;margin-right:8px}h2{font-size:17px;margin:28px 0 4px;color:#8cf}"
            + ".card{background:#162a40;border-radius:12px;padding:10px 12px;margin:10px 0}.card input{margin:4px 0}"
            + ".row{display:flex;justify-content:space-between;align-items:center;gap:8px}.row .chk{margin:6px 0}"
            + ".muted{color:#89a;font-size:14px}.new{border:1px dashed #456}"
            + "label{display:block;margin:18px 0 6px;font-size:15px;color:#bcd}"
            + "input,select,textarea{width:100%;box-sizing:border-box;font-size:17px;padding:12px;border-radius:10px;border:1px solid #456;background:#1b2d44;color:#fff}"
            + ".chk{display:flex;gap:10px;align-items:center;font-size:17px;color:#eef}.chk{margin:12px 0}.chk input{width:22px;height:22px;margin:0}"
            + "button.sec{margin-top:10px;background:#2a4a6e;font-size:16px;padding:12px}button:disabled{opacity:.5}"
            + "button.danger{background:#7a2b36}.row2{display:flex;gap:10px}.row2 button{width:auto;flex:1}"
            + "button{margin-top:26px;width:100%;font-size:18px;padding:14px;border:0;border-radius:12px;background:#3d8bfd;color:#fff;font-weight:600}"
            + ".ok{font-size:19px}a{color:#8cf}</style></head><body><img class='logo' src='/img/logo2.png' alt='FotosTV'>"
            + profileLine + content + "<div class='by'><a href='https://github.com/yuskilabs/fotostv#readme' target='_blank'><img src='/img/yuski.png' alt=''>yuskilabs</a></div>" + SCRIPT + "</body></html>";
    }

    /** Dirección de emisora propia: vacía si la elegida es una de la lista. */
    private static String customRadio(Context ctx) {
        String u = Prefs.musicRadio(ctx);
        for (String[] pr : Music.PRESETS) if (pr[1] != null && pr[1].equals(u)) return "";
        return u;
    }
}
