package com.yuskilabs.fotostv;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.SurfaceTexture;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.Surface;
import android.view.TextureView;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Pase de fotos y vídeos; lo usan el salvapantallas y la vista previa. */
class Slideshow {
    private static final long REFRESH_MS = 60L * 60L * 1000L;

    static class Slide {
        Item item;
        Bitmap bmp;
        boolean video;
        String album, date, place;
        java.io.File videoFile;
        java.util.concurrent.Future<java.io.File> hdFut;   // descarga a la caché mientras se ve en directo
        VideoProxy.Prog prog;
        String streamUrl;     // vídeo en directo (versión ligera) mientras baja la buena
        int startMs;          // empezar el vídeo por aquí (al pasar de baja a alta calidad)
        int state;            // 0 preparando, 1 descargando vídeo, 2 lista, 3 fallida
        long born = System.currentTimeMillis();   // cuándo se empezó a preparar (para detectar las que se quedan colgadas)
        Item item2;           // «dos verticales»: la segunda foto que va al lado
        java.util.List<Item> others;   // «tres/cuatro juntas»: la tercera y la cuarta
        String credit = "";           // marca de agua: quién la hizo
        boolean creditPending;         // falta mirar el autor de alguna foto
        int bgColor = Color.BLACK;          // fondo de las fotos que no llenan la pantalla
        Bitmap bgSmall;       // fondo difuminado (la foto en miniatura, estirada)
    }

    private final Context ctx;
    private final VideoCache vcache;
    private final Mosaic mosaic;
    private final FrameLayout root;
    private final Handler h = new Handler(Looper.getMainLooper());
    private ExecutorService ex, vex, bex, hdEx;
    private java.util.concurrent.Future<?> browseLoad, upLoad;
    private volatile String browseKey;
    private volatile boolean detecting;
    private int session;

    /** Vídeos que no se pueden borrar de la caché: el de ahora, los de la cola y el que se está cargando. */
    private java.util.Set<String> keepVideos() {
        java.util.Set<String> keep = new java.util.HashSet<String>();
        if (cur != null && cur.item != null) keep.add(cur.item.key());
        for (Slide q : new ArrayList<Slide>(queue)) keep.add(q.item.key());
        if (loadingKey != null) keep.add(loadingKey);
        return keep;
    }
    private String loadingKey;
    private final List<Slide> queue = new ArrayList<Slide>();
    private static final int AHEAD = 3;
    private ImageView a, b;
    private View bgA, bgB;       // relleno de cada foto, aparte: así solo la foto se mueve (y la mueve la tarjeta gráfica)
    private TextureView videoView;
    private FrameLayout videoHolder;
    private boolean revealed, frameRendered;
    private int greenTries;
    private long videoStart;
    private int vidW, vidH;
    private Surface surface;
    private MediaPlayer player;
    private Slide videoWaitingSurface;
    private View shade;
    private LinearLayout info;
    private TextView clock, status, tvAlbum, tvDate, tvPlace;
    private LinearLayout clockBox;     // hora (y, con las funciones extra, la fecha y el tiempo debajo)
    private TextView clockSub, tvCaption;
    private View nightView;            // velo del modo noche
    private TextView creditView;       // marca de agua con quién hizo la foto (esquina inferior derecha)
    private boolean nightOn;
    private volatile boolean todayMode;
    private volatile java.util.Set<String> todayKeys;      // recuerdos de hoy «mezclados»: claves de las fotos de hoy
    private long nightSnooze;
    private int todayDay = -1;         // día en que se eligieron los «recuerdos de hoy»          // tras tocar el mando de noche, el modo noche espera un rato
    /** Movimiento suave de cada una de las dos imágenes (la que sale sigue moviéndose mientras se funde). */
    private final java.util.Map<View, Kb> kb = new java.util.HashMap<View, Kb>();
    private final java.util.Map<View, android.animation.Animator> fades = new java.util.HashMap<View, android.animation.Animator>();
    private volatile String weatherTxt = "";
    /** Pase en marcha (para el mando desde el móvil). */
    private boolean showingA = true, running, waiting, playingVideo, paused;
    private InfoPanel panel;
    private boolean resumeAfterInfo;
    private boolean infoHeld;          // visor: la ficha paró el vídeo que se estaba viendo (al cerrarla, sigue)
    private boolean vidReady;          // el vídeo de ahora ya está preparado
    private long vidShown, vidSince;   // tiempo que lleva viéndose (sin contar las pausas) y desde cuándo corre (0 = parado)
    private String resumeKey;          // «Al despertar: seguir» con orden al azar: la foto en la que se quedó, que sale primero
    /** Descargas de vídeo del pase en marcha: al volver atrás a uno a medio bajar se ve en directo, sin bajarlo dos veces. */
    private final java.util.Map<String, VidJob> vidJobs = new java.util.concurrent.ConcurrentHashMap<String, VidJob>();

    private static class VidJob {
        final java.util.concurrent.Future<java.io.File> fut;
        final VideoProxy.Prog prog;
        VidJob(java.util.concurrent.Future<java.io.File> f, VideoProxy.Prog p) { fut = f; prog = p; }
    }
    private Slide cur;
    private final List<Item> hist = new ArrayList<Item>();
    private int histPos = -1, gen;
    private TextView pauseBadge, toast, tvPos, tvRem;
    private LinearLayout progRow;
    private TextView vidCaption;   // álbum, fecha y lugar, pequeños y translúcidos, sobre la barra de un vídeo
    private FrameLayout progTrack;
    private View progFill;
    private GradientDrawable progFillBg;
    private boolean ctlMode;
    private List<Item> items = new ArrayList<Item>();
    private int idx = -1, w, hgt, fails;
    private String lastKey;
    private List<Item> all = new ArrayList<Item>();
    private java.util.Set<String> seen;

    private final boolean showHint;
    private final Config cfg;

    /** Reproducción de una lista concreta (explorador de álbumes) en vez de los ajustes generales. */
    static class Config {
        List<Item> items;
        String order = "random";   // random | asc | desc | keep (tal cual está la lista)
        boolean manual;            // visor: empieza parado y las flechas no lo ponen en marcha
        String startKey;           // foto por la que empezar
        String hint;               // texto de ayuda al empezar
        boolean guest;             // álbum temporal de invitado: no se puede ocultar nada
    }

    private static boolean hintShown;
    private static final String DEFAULT_HINT =
            "\u25C0 \u25B6 cambiar foto    OK pausa    \u25B2 ocultar foto    \u25BC información";

    Slideshow(Context ctx, FrameLayout root, boolean showHint) {
        this(ctx, root, showHint, null);
    }

    Slideshow(Context ctx, FrameLayout root, boolean showHint, Config cfg) {
        this.ctx = ctx;
        this.vcache = new VideoCache(ctx);
        this.mosaic = new Mosaic(ctx, new Mosaic.Host() {
            public List<Item> items() { return items; }
            public int width() { return w; }
            public int height() { return hgt; }
            public boolean manual() { return Slideshow.this.manual(); }
            public byte[] photoBytes(Item it) throws Exception { return Slideshow.this.photoBytes(it); }
        });
        this.root = root;
        this.showHint = showHint;
        this.cfg = cfg;
    }

    /** Visor del explorador sin pase automático: se comporta como un álbum normal. */
    private boolean browse() { return manual() && paused; }

    private boolean manual() { return cfg != null && cfg.manual; }

    private String order() { return cfg != null ? cfg.order : Prefs.order(ctx); }

    /** Clave de la foto que se está viendo (o por la que se empezó). */
    String currentKey() {
        if (cur != null && cur.item != null) return cur.item.key();
        return cfg != null ? cfg.startKey : null;
    }

    // ------------------------------------------------------------ ciclo de vida
    void start() {
        if (running) return;
        running = true;
        h.removeCallbacks(watchdog);
        h.postDelayed(watchdog, 20000);
        MetaFetcher.fullDate = Extras.on(ctx, Extras.DATE_FULL);
        MetaFetcher.shortDate = "short".equals(Extras.str(ctx, Extras.DATE_FMT, "long"));
        // estado limpio en cada arranque: una carga a medias de la vez anterior no debe bloquear el pase
        session++;
        queue.clear();
        loadingKey = null;
        cur = null;
        playingVideo = false;
        revealed = false;
        fails = 0;
        gen++;
        hist.clear();
        histPos = -1;
        vidJobs.clear();
        resumeAfterInfo = false;
        infoHeld = false;
        ex = Executors.newFixedThreadPool(2);
        vex = Executors.newSingleThreadExecutor();
        bex = Executors.newSingleThreadExecutor();
        hdEx = Executors.newSingleThreadExecutor();
        crx = Executors.newSingleThreadExecutor();
        pex = Executors.newFixedThreadPool(4, new java.util.concurrent.ThreadFactory() {
            public Thread newThread(final Runnable r) {
                return new Thread(new Runnable() {
                    public void run() {
                        try { android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND); } catch (Throwable ignored) { }
                        r.run();
                    }
                });
            }
        });
        browseLoad = null;
        browseKey = null;
        DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
        w = Math.max(dm.widthPixels, dm.heightPixels);
        hgt = Math.min(dm.widthPixels, dm.heightPixels);
        buildViews();
        h.post(clockTick);
        if (cfg == null) h.post(nightTick);
        if (Extras.on(ctx, Extras.WEATHER)) h.post(weatherTick);
        vcache.clean(keepVideos());

        paused = cfg != null && cfg.manual;
        if (cfg != null) rebuild(cfg.items);
        else {                       // leer los álbumes guardados puede tardar: en segundo plano, sin parar la pantalla
            all = new ArrayList<Item>();
            items = new ArrayList<Item>();
            idx = -1;
        }
        waiting = !browse();
        if (all.isEmpty()) status.setText(cfg != null ? "No hay fotos para mostrar." : "Cargando fotos…");
        else if (browse()) {
            if (idx + 1 >= 0 && idx + 1 < items.size()) browseTo(items.get(idx + 1));
        } else prefetch();
        if (cfg == null) reloadFromCache(new Runnable() {
            public void run() {
                if (!all.isEmpty()) prefetch();
                refresh();
            }
        });
        if (!hintShown && (showHint || (cfg != null && cfg.hint != null))) {
            hintShown = true;   // el letrero de arriba solo sale la primera vez
            flash(cfg != null && cfg.hint != null ? cfg.hint : DEFAULT_HINT, 5000);
        }
    }

    void stop() {
        running = false;
        kbStopAll();
        if (nightOn) { nightOn = false; Music.night(false); }
        if (panel != null) { panel.detach(); panel = null; }
        h.removeCallbacksAndMessages(null);
        session++;
        if (ex != null) ex.shutdownNow();
        if (vex != null) vex.shutdownNow();
        if (bex != null) bex.shutdownNow();
        if (hdEx != null) hdEx.shutdownNow();
        if (pex != null) pex.shutdownNow();
        if (crx != null) crx.shutdownNow();
        synchronized (bcache) { bcache.clear(); }
        synchronized (bytesCache) { bytesCache.clear(); bytesTotal = 0; }
        releasePlayer();
        queue.clear();
        cur = null;
        vcache.clean(keepVideos());
        if (a != null) a.setImageDrawable(null);
        if (b != null) b.setImageDrawable(null);
    }

    // ------------------------------------------------------------ vistas
    private void buildViews() {
        root.removeAllViews();
        root.setBackgroundColor(Color.BLACK);
        a = newImage();
        b = newImage();
        bgA = newBg();
        bgB = newBg();
        root.addView(bgA);
        root.addView(a);
        root.addView(bgB);
        root.addView(b);
        b.setAlpha(0f);
        bgB.setAlpha(0f);

        videoHolder = new FrameLayout(ctx);
        videoHolder.setBackgroundColor(Color.BLACK);
        videoHolder.setAlpha(0f);
        videoHolder.setVisibility(View.INVISIBLE);
        videoView = new TextureView(ctx);
        videoView.setSurfaceTextureListener(new TextureView.SurfaceTextureListener() {
            public void onSurfaceTextureAvailable(SurfaceTexture st, int width, int height) {
                surface = new Surface(st);
                if (videoWaitingSurface != null) {
                    Slide s = videoWaitingSurface;
                    videoWaitingSurface = null;
                    playVideo(s);
                }
            }
            public void onSurfaceTextureSizeChanged(SurfaceTexture st, int width, int height) { }
            public boolean onSurfaceTextureDestroyed(SurfaceTexture st) {
                releasePlayer();
                if (surface != null) surface.release();
                surface = null;
                return true;
            }
            public void onSurfaceTextureUpdated(SurfaceTexture st) { }
        });
        videoHolder.addView(videoView, new FrameLayout.LayoutParams(-1, -1));
        root.addView(videoHolder, new FrameLayout.LayoutParams(-1, -1));

        final boolean top = Extras.infoTop(ctx);          // información y hora arriba en vez de abajo
        final float ts = Extras.textScale(ctx);           // tamaño del texto
        shade = new View(ctx);
        shade.setBackground(new GradientDrawable(top ? GradientDrawable.Orientation.TOP_BOTTOM : GradientDrawable.Orientation.BOTTOM_TOP,
                new int[]{0x99000000, 0x00000000}));
        root.addView(shade, new FrameLayout.LayoutParams(-1, (int) (hgt * 0.32f * Math.max(1f, ts)), top ? Gravity.TOP : Gravity.BOTTOM));

        info = new LinearLayout(ctx);
        info.setOrientation(LinearLayout.VERTICAL);
        tvAlbum = text(Math.round(28 * ts), Gravity.START);
        tvAlbum.setTypeface(Ui.BLACK);
        tvAlbum.setAlpha(0.8f);
        tvDate = text(Math.round(19 * ts), Gravity.START);
        tvPlace = text(Math.round(27 * ts), Gravity.START);
        tvPlace.setTypeface(Ui.HAND);
        // una sola línea cada una: así una fecha larga nunca se parte ni se corta («18 de diciembre de»)
        TextView[] lines = {tvAlbum, tvDate, tvPlace};
        for (TextView t : lines) {
            t.setSingleLine(true);
            t.setEllipsize(t == tvDate ? null : android.text.TextUtils.TruncateAt.END);   // la fecha nunca se corta con «…»
            t.setHorizontallyScrolling(false);
        }
        info.addView(tvAlbum);
        info.addView(tvDate);
        info.addView(tvPlace);
        tvCaption = text(Math.round(24 * ts), Gravity.START);   // pie de foto (función extra)
        tvCaption.setTypeface(Ui.HAND);
        tvCaption.setMaxLines(2);
        tvCaption.setEllipsize(android.text.TextUtils.TruncateAt.END);
        tvCaption.setVisibility(View.GONE);
        info.addView(tvCaption);
        boolean big = false;
        FrameLayout.LayoutParams ip = new FrameLayout.LayoutParams(-1, -2, (top ? Gravity.TOP : Gravity.BOTTOM) | Gravity.START);
        ip.setMargins(dp(48), top ? dp(32) : 0, dp(Math.round((big ? 380 : 220) * ts)), top ? 0 : dp(32));   // ancho fijo (hasta la hora): el texto no se recorta
        root.addView(info, ip);

        clockBox = new LinearLayout(ctx);
        clockBox.setOrientation(LinearLayout.VERTICAL);
        clockBox.setGravity(Gravity.END);
        clock = text(Math.round((big ? 92 : 46) * ts), Gravity.END);
        clock.setTypeface(Ui.BLACK);
        if (big) clock.setIncludeFontPadding(false);
        clockBox.addView(clock);
        clockSub = text(Math.round((big ? 22 : 20) * ts), Gravity.END);
        clockSub.setVisibility(View.GONE);
        clockBox.addView(clockSub);
        FrameLayout.LayoutParams cp = new FrameLayout.LayoutParams(-2, -2, (top ? Gravity.TOP : Gravity.BOTTOM) | Gravity.END);
        cp.setMargins(0, top ? dp(28) : 0, dp(48), top ? 0 : dp(28));
        root.addView(clockBox, cp);
        clockBox.setVisibility(Prefs.clock(ctx) ? View.VISIBLE : View.GONE);

        status = text(22, Gravity.CENTER);
        root.addView(status, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));

        pauseBadge = text(22, Gravity.CENTER);
        pauseBadge.setTypeface(Ui.BLACK);
        pauseBadge.setText("\u275A\u275A  En pausa");
        pauseBadge.setPadding(dp(18), dp(8), dp(18), dp(8));
        pauseBadge.setBackground(pill());
        pauseBadge.setVisibility(View.GONE);
        FrameLayout.LayoutParams pp = new FrameLayout.LayoutParams(-2, -2, (top ? Gravity.BOTTOM : Gravity.TOP) | Gravity.END);
        pp.setMargins(0, top ? 0 : dp(28), dp(40), top ? dp(120) : 0);
        root.addView(pauseBadge, pp);

        toast = text(20, Gravity.CENTER);
        toast.setPadding(dp(22), dp(10), dp(22), dp(10));
        toast.setBackground(pill());
        toast.setVisibility(View.GONE);
        FrameLayout.LayoutParams tp = new FrameLayout.LayoutParams(-2, -2, (top ? Gravity.BOTTOM : Gravity.TOP) | Gravity.CENTER_HORIZONTAL);
        tp.setMargins(0, top ? 0 : dp(28), 0, top ? dp(120) : 0);
        root.addView(toast, tp);

        progRow = new LinearLayout(ctx);
        progRow.setOrientation(LinearLayout.HORIZONTAL);
        progRow.setGravity(Gravity.CENTER_VERTICAL);
        progRow.setVisibility(View.GONE);
        tvPos = text(16, Gravity.CENTER);
        tvRem = text(16, Gravity.CENTER);
        tvPos.setText("0:00");
        tvRem.setText("-0:00");
        progTrack = new FrameLayout(ctx);
        GradientDrawable tr = new GradientDrawable();
        tr.setColor(0x33FFFFFF);
        tr.setCornerRadius(dp(3));
        progTrack.setBackground(tr);
        progFill = new View(ctx);
        GradientDrawable fl = new GradientDrawable();
        fl.setColor(Color.WHITE);
        progFillBg = fl;
        fl.setCornerRadius(dp(3));
        progFill.setBackground(fl);
        progTrack.addView(progFill, new FrameLayout.LayoutParams(0, -1));
        LinearLayout.LayoutParams tkp = new LinearLayout.LayoutParams(0, dp(6), 1f);
        tkp.setMargins(dp(12), 0, dp(12), 0);
        progRow.addView(tvPos);
        progRow.addView(progTrack, tkp);
        progRow.addView(tvRem);
        FrameLayout.LayoutParams prp = new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM);
        prp.setMargins(dp(48), 0, dp(48), dp(12));
        root.addView(progRow, prp);

        vidCaption = text(13, Gravity.START);
        vidCaption.setAlpha(0.7f);
        vidCaption.setLineSpacing(0f, 1.05f);
        vidCaption.setMaxLines(3);
        vidCaption.setEllipsize(android.text.TextUtils.TruncateAt.END);
        vidCaption.setVisibility(View.GONE);
        FrameLayout.LayoutParams vcp = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.START);
        vcp.setMargins(dp(48), 0, dp(48), dp(44));   // justo encima de la barra, a la izquierda
        root.addView(vidCaption, vcp);

        nightView = new View(ctx);
        nightView.setBackgroundColor(Color.BLACK);
        nightView.setVisibility(View.GONE);
        root.addView(nightView, new FrameLayout.LayoutParams(-1, -1));
        creditView = new TextView(ctx);
        creditView.setTypeface(Ui.HAND);
        creditView.setTextColor(0x99B4B4B4);
        creditView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        creditView.setIncludeFontPadding(false);
        creditView.setVisibility(View.GONE);
        FrameLayout.LayoutParams clp = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.END);
        clp.setMargins(0, 0, Ui.dp(ctx, 5), Ui.dp(ctx, 1));
        root.addView(creditView, clp);

        shade.setVisibility(anyText() ? View.VISIBLE : View.GONE);
        info.setVisibility(View.INVISIBLE);
    }

    private void overlaysToFront() {
        shade.bringToFront();
        info.bringToFront();
        clockBox.bringToFront();
        status.bringToFront();
        pauseBadge.bringToFront();
        toast.bringToFront();
        progRow.bringToFront();
        vidCaption.bringToFront();
        if (creditView != null) creditView.bringToFront();
        if (panel != null) panel.bringToFront();     // la ficha abierta nunca queda tapada por la foto o el vídeo que llega
        nightView.bringToFront();
    }

    private static String mmss(int ms) {
        int t = Math.max(0, ms / 1000);
        return (t / 60) + ":" + (t % 60 < 10 ? "0" : "") + (t % 60);
    }

    private final Runnable progTick = new Runnable() {
        public void run() {
            if (!running || !playingVideo || player == null) { progRow.setVisibility(View.GONE); vidCaption.setVisibility(View.GONE); return; }
            try {
                int d = player.getDuration(), c = player.getCurrentPosition();
                if (d > 0) {
                    progRow.setVisibility(View.VISIBLE);
                    vidCaption.setVisibility(vidCaption.getText().length() > 0 ? View.VISIBLE : View.GONE);
                    tvPos.setText(mmss(c));
                    tvRem.setText("-" + mmss(d - c));
                    FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) progFill.getLayoutParams();
                    lp.width = (int) (progTrack.getWidth() * Math.min(1f, c / (float) d));
                    progFill.setLayoutParams(lp);
                }
            } catch (Exception ignored) { }
            h.postDelayed(this, 500);
        }
    };

    private GradientDrawable pill() {
        GradientDrawable g = new GradientDrawable();
        g.setColor(0x99000000);
        g.setCornerRadius(dp(14));
        return g;
    }

    private final Runnable hideToast = new Runnable() {
        public void run() {
            toast.animate().alpha(0f).setDuration(400).withEndAction(new Runnable() {
                public void run() { toast.setVisibility(View.GONE); }
            }).start();
        }
    };

    private void flash(String msg, long ms) {
        h.removeCallbacks(hideToast);
        toast.animate().cancel();
        toast.setText(msg);
        toast.setAlpha(1f);
        toast.setVisibility(View.VISIBLE);
        toast.bringToFront();
        h.postDelayed(hideToast, ms);
    }

    private ImageView newImage() {
        ImageView v = new ImageView(ctx);
        v.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        return v;
    }

    private View newBg() {
        View v = new View(ctx);
        v.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        v.setBackgroundColor(Color.BLACK);   // sin franjas transparentes en fotos verticales
        return v;
    }

    private View bgOf(View v) { return v == a ? bgA : bgB; }

    private void slideAlpha(View v, float al) {
        v.setAlpha(al);
        bgOf(v).setAlpha(al);
        v.setClipBounds(null);                 // por si venía de una cortinilla a medias
        bgOf(v).setClipBounds(null);
    }

    private void slideToFront(View v) {
        bgOf(v).bringToFront();
        v.bringToFront();
    }

    private void fadeCancel(View v) {
        android.animation.Animator f = fades.remove(v);
        if (f != null) f.cancel();
    }

    private TextView text(int sp, int gravity) {
        TextView t = new TextView(ctx);
        t.setTypeface(Ui.REG);
        t.setTextColor(Color.WHITE);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setGravity(gravity);
        t.setShadowLayer(8f, 0f, 2f, 0xCC000000);
        return t;
    }

    private int dp(int v) {
        return (int) (v * ctx.getResources().getDisplayMetrics().density);
    }

    /** Marca de agua «© Lola» abajo a la derecha (función extra «Autor»). */
    private void setCredit(Slide s) {
        creditView.animate().cancel();
        String c = s == null ? "" : s.credit;
        if (!Extras.on(ctx, Extras.CREDIT) || c == null || c.length() == 0 || nightOn) { creditView.setVisibility(View.GONE); return; }
        creditView.setText("\u00A9 " + c);
        creditView.setAlpha(0f);
        creditView.setVisibility(View.VISIBLE);
        creditView.animate().alpha(1f).setStartDelay(600).setDuration(1200).start();
    }

    private ExecutorService crx;       // autor de las fotos, en segundo plano

    /** Lo que falta por saber del autor se mira en segundo plano y, si esa foto sigue en pantalla, aparece al terminar. */
    private void creditLater(final Slide t) {
        if (t == null || !t.creditPending || !Extras.on(ctx, Extras.CREDIT)) return;
        t.creditPending = false;
        if (crx == null || crx.isShutdown()) return;
        crx.execute(new Runnable() {
            public void run() {
                try { Credit.fill(ctx, t, true); } catch (Throwable ignored) { }
                t.creditPending = false;
                h.post(new Runnable() {
                    public void run() { if (running && cur == t) setCredit(t); }
                });
            }
        });
    }

    private void setInfo(final Slide s) {
        setCredit(s);
        info.animate().cancel();
        final Runnable apply = new Runnable() {
            public void run() {
                set(tvAlbum, Prefs.showAlbum(ctx) ? Ui.albumName(s.album) : null);
                set(tvDate, Prefs.showDate(ctx) ? s.date : null);
                setPlace(Prefs.showPlace(ctx) ? s.place : null);
                setCaption(s);
                info.setVisibility(nightOn ? View.INVISIBLE : View.VISIBLE);
                info.requestLayout();
                info.setAlpha(0f);
                info.animate().alpha(1f).setDuration(600).start();
                h.removeCallbacks(infoHide);
                if (Extras.num(ctx, Extras.INFO_SHOW) > 0) h.postDelayed(infoHide, Extras.num(ctx, Extras.INFO_SHOW) * 1000L);
            }
        };
        if (info.getVisibility() == View.VISIBLE && info.getAlpha() > 0.05f)
            info.animate().alpha(0f).setDuration(300).withEndAction(apply).start();
        else apply.run();
    }

    /** «Cuánto se ve»: pasados unos segundos, el texto de la foto se esconde (la hora se queda). */
    private final Runnable infoHide = new Runnable() {
        public void run() { if (running && info != null) info.animate().alpha(0f).setDuration(800).start(); }
    };

    /** Lugar con un pin blanco delante (dibujo propio, no depende de la fuente del dispositivo). */
    private void setPlace(String place) {
        if (place == null || place.length() == 0) { tvPlace.setVisibility(View.GONE); return; }
        tvPlace.setText(place);
        try {
            android.graphics.drawable.Drawable d = ctx.getResources().getDrawable(R.drawable.pin_white);
            int hh = Math.round(tvPlace.getTextSize() * 1.05f);
            int ww = Math.round(hh * d.getIntrinsicWidth() / (float) d.getIntrinsicHeight());
            d.setBounds(0, 0, ww, hh);
            tvPlace.setCompoundDrawables(d, null, null, null);
            tvPlace.setCompoundDrawablePadding(Math.round(hh * 0.35f));
        } catch (Throwable ignored) { }
        tvPlace.setVisibility(View.VISIBLE);
    }

    /** Pie de foto (función extra) y, con «Recuerdos de hoy», cuántos años hace. */
    private void setCaption(Slide s) {
        String c = s.item != null ? Extras.caption(ctx, s.item.key()) : "";
        if (s.item2 != null && c.length() == 0) c = Extras.caption(ctx, s.item2.key());
        set(tvCaption, c);
    }

    private static void set(TextView t, String s) {
        if (s == null || s.length() == 0) t.setVisibility(View.GONE);
        else { t.setText(s); t.setVisibility(View.VISIBLE); }
    }

    // ------------------------------------------------------------ lista de reproducción
    private List<Item> loadFromCache() {
        List<Item> all = new ArrayList<Item>();
        for (Prefs.Album al : Prefs.activeAlbums(ctx)) {
            AlbumFetcher.AlbumData d = Prefs.albumCache(ctx, al.url);
            if (d == null) continue;
            String name = al.name.length() > 0 ? al.name : d.title;
            for (Item it : d.items) { it.album = name; if (it.akey.length() == 0) it.akey = d.key; all.add(it); }
        }
        return all;
    }

    /**
     * Aleatorio sin repeticiones: cada foto sale una sola vez por vuelta. Las ya vistas se
     * recuerdan aunque se apague el salvapantallas; al acabar la vuelta se baraja de nuevo.
     * Por fecha: continúa desde la última foto mostrada.
     */
    private synchronized void rebuild(List<Item> list) {
        boolean keep = "keep".equals(order());
        java.util.Set<String> hidden = keep ? new java.util.HashSet<String>() : Prefs.hiddenAll(ctx);
        all = new ArrayList<Item>();
        java.util.Set<String> keys = new java.util.HashSet<String>();
        for (Item it : list) if (!hidden.contains(it.key()) && keys.add(it.key())) all.add(it);
        if (seen == null) seen = cfg != null ? new java.util.HashSet<String>() : Prefs.seen(ctx);
        if (keep) {
            items = new ArrayList<Item>(all);
            idx = -1;
            if (cfg != null && cfg.startKey != null)
                for (int i = 0; i < items.size(); i++)
                    if (items.get(i).key().equals(cfg.startKey)) { idx = i - 1; break; }
            return;
        }
        if (isRandom()) {
            items = new ArrayList<Item>();
            if (smart()) {
                items = smartList();
                idx = -1;
                resumeFirst();
                return;
            }
            if (noRepeat()) {
                for (Item it : all) if (!seen.contains(it.key())) items.add(it);
            } else {
                items.addAll(all);
            }
            if (items.isEmpty()) newRound();
            else { Collections.shuffle(items); items = FxLogic.mixToday(items, todayKeys); }
            idx = -1;
            resumeFirst();
            return;
        }
        final boolean asc = "asc".equals(order());
        items = new ArrayList<Item>(all);
        Collections.sort(items, new Comparator<Item>() {
            public int compare(Item x, Item y) {
                if (x.ts == 0 && y.ts == 0) return 0;
                if (x.ts == 0) return 1;
                if (y.ts == 0) return -1;
                return asc ? Long.compare(x.ts, y.ts) : Long.compare(y.ts, x.ts);
            }
        });
        idx = -1;
        String last = lastKey != null ? lastKey : (cfg == null && Prefs.resume(ctx) ? Prefs.lastShown(ctx) : null);
        if (last != null) for (int i = 0; i < items.size(); i++)
            if (items.get(i).key().equals(last)) { idx = i; break; }
    }

    /** Lee los álbumes guardados y les aplica los filtros en segundo plano; luego, en el hilo de pantalla, rehace la lista. */
    private void reloadFromCache(final Runnable then) {
        final int sess = session;
        new Thread(new Runnable() {
            public void run() {
                List<Item> l = new ArrayList<Item>();
                try { l = filterForScreensaver(loadFromCache()); } catch (Throwable e) { Diag.e("leer álbumes guardados", e); }
                final List<Item> fl = l;
                h.post(new Runnable() {
                    public void run() {
                        if (!running || sess != session) return;
                        rebuild(fl);
                        then.run();
                    }
                });
            }
        }, "pase-lista").start();
    }

    /** Salvapantallas y vista previa: «solo un lugar» y «recuerdos de hoy» (funciones extra). Si no queda nada, todo. */
    private List<Item> filterForScreensaver(List<Item> list) {
        todayMode = false;
        if (cfg != null) return list;
        List<Item> l = list;
        String place = Extras.str(ctx, Extras.PLACE, "");
        if (place.length() > 0) {
            try {
                java.util.Set<String> ks = GeoIndex.get(ctx).keysAt(place, Extras.on(ctx, Extras.PLACE_REGION));
                List<Item> f = new ArrayList<Item>();
                for (Item it : l) if (ks.contains(it.key())) f.add(it);
                if (!f.isEmpty()) l = f;
            } catch (Throwable ignored) { }
        }
        if (Extras.on(ctx, Extras.ONLY_FAV)) {
            java.util.Set<String> fs = Prefs.favs(ctx);
            List<Item> f = new ArrayList<Item>();
            for (Item it : l) if (fs.contains(it.key())) f.add(it);
            if (!f.isEmpty()) l = f;
        }
        String pf = Extras.str(ctx, Extras.PASE_FILTER, "");
        if (pf.length() > 0 && pf.charAt(0) == FilterData.PREFIX) {
            try {
                List<Item> f = FilterData.run(ctx, l, Search.places(ctx), pf);
                if (!f.isEmpty()) l = f;
            } catch (Throwable ignored) { }
        }
        todayDay = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR);
        todayKeys = null;
        if (Extras.on(ctx, Extras.TODAY)) {
            List<Item> t = Extras.on(ctx, Extras.TODAY_WEEK)
                    ? FxLogic.onThisWeek(l, System.currentTimeMillis(), java.util.TimeZone.getDefault())
                    : FxLogic.onThisDay(l, System.currentTimeMillis(), java.util.TimeZone.getDefault());
            if (Extras.on(ctx, Extras.TODAY_MIX)) {
                // mezclados: se ven todas las fotos, y las de hoy salen más pronto (una sí y una no, mientras haya)
                if (!t.isEmpty()) { todayKeys = new java.util.HashSet<String>(); for (Item it : t) todayKeys.add(it.key()); }
            } else if (t.size() >= 5) { l = t; todayMode = true; }
        }
        return l;
    }

    /** «Al despertar: seguir» con un orden al azar: se empieza por la última foto que se vio. */
    private void resumeFirst() {
        if (cfg != null || lastKey != null || !Prefs.resume(ctx)) return;
        String k = Prefs.lastShown(ctx);
        if (k.length() == 0) return;
        for (Item it : all) {
            if (!it.key().equals(k)) continue;
            List<Item> l = new ArrayList<Item>(items);
            l.remove(it);
            l.add(0, it);
            items = l;
            resumeKey = k;
            return;
        }
    }

    private boolean isRandom() {
        String o = order();
        return "random".equals(o) || "norepeat".equals(o) || "smart".equals(o);
    }

    private boolean noRepeat() { return "norepeat".equals(order()); }

    private boolean smart() { return "smart".equals(order()); }

    /** Orden inteligente: al azar, pero las que ya han salido tienen pocas probabilidades de salir antes que las que no. Cuando han salido todas, se empieza de cero. */
    private List<Item> smartList() {
        if (seen == null) seen = Prefs.seen(ctx);
        boolean unseen = false;
        for (Item it : all) if (!seen.contains(it.key())) { unseen = true; break; }
        if (!unseen) forgetSeen();
        boolean boost = Extras.on(ctx, Extras.FAV_BOOST);
        List<Item> l = FxLogic.weightedOrder(all, seen, boost ? Prefs.favs(ctx) : null, boost, new java.util.Random());
        l = FxLogic.mixToday(l, todayKeys);
        if (l.size() > 1 && cur != null && l.get(0).key().equals(cur.item.key())) Collections.swap(l, 0, l.size() - 1);
        return l;
    }

    /** Fin de la vuelta: se olvidan como «ya vistas» solo las de esta lista (con un filtro puesto, las demás siguen apuntadas). */
    private void forgetSeen() {
        for (Item it : all) seen.remove(it.key());
        Prefs.saveSeen(ctx, seen);
    }

    /** Empieza una vuelta nueva con todas las fotos barajadas. */
    private void newRound() {
        if (smart()) { items = smartList(); return; }
        if (noRepeat()) forgetSeen();
        items = new ArrayList<Item>(all);
        Collections.shuffle(items);
        items = FxLogic.mixToday(items, todayKeys);
        // que la primera de la vuelta nueva no sea la que se acaba de ver
        if (items.size() > 1 && cur != null && items.get(0).key().equals(cur.item.key()))
            Collections.swap(items, 0, items.size() - 1);
    }

    private synchronized Item nextItem() {
        if (all.isEmpty()) return null;
        boolean wrapped = false;
        while (true) {
            idx++;
            if (idx >= items.size()) {
                if (wrapped) { idx = 0; break; }        // todas están ya en cola (álbum muy pequeño): se repite
                wrapped = true;
                if (isRandom()) newRound();
                idx = 0;
            }
            if (items.isEmpty()) return null;
            if (!isRandom() || !already(items.get(idx))) break;
        }
        if (items.isEmpty()) return null;
        Item it = items.get(idx);
        lastKey = it.key();
        return it;
    }

    /** ¿Esta foto ya está preparada en la cola o, con «sin repetir», ya ha salido en esta vuelta (sola o en un mosaico)? */
    private boolean already(Item it) {
        String k = it.key();
        for (Slide q : queue) if (q.item != null && q.item.key().equals(k)) return true;
        if (k.equals(resumeKey)) { resumeKey = null; return false; }
        return cfg == null && noRepeat() && seen != null && seen.contains(k);
    }

    private void markShown(Item it) {
        if (cfg != null) {                       // explorador: no toca lo guardado del salvapantallas
            if (cfg.manual) cfg.startKey = it.key();
            return;
        }
        if (seen == null) seen = Prefs.seen(ctx);
        final boolean save = (noRepeat() || smart()) && seen.add(it.key());
        final java.util.Set<String> snap = save ? new java.util.HashSet<String>(seen) : null;
        final String lk = it.key();
        io.execute(new Runnable() {           // escribir los ajustes en disco no debe parar la pantalla
            public void run() {
                if (snap != null) Prefs.saveSeen(ctx, snap);
                Prefs.setLastShown(ctx, lk);
            }
        });
    }

    private void refresh() {
        final List<Prefs.Album> albums = Prefs.activeAlbums(ctx);
        final int sess = session;
        ex.submit(new Runnable() {
            public void run() {
                final List<Item> all = new ArrayList<Item>();
                String error = albums.isEmpty() ? "No hay álbumes seleccionados." : null;
                for (Prefs.Album al : albums) {
                    AlbumFetcher.AlbumData d;
                    try {
                        d = AlbumFetcher.fetchAlbum(al.url);
                        Prefs.saveAlbumCache(ctx, al.url, d);
                        if (d.partial) {          // Google solo ha dado las primeras: mejor la lista completa que ya se tenía
                            AlbumFetcher.AlbumData full = Prefs.albumCache(ctx, al.url);
                            if (full != null && full.items.size() > d.items.size()) d = full;
                        }
                    } catch (Exception e) {
                        error = e.getMessage();
                        d = Prefs.albumCache(ctx, al.url);
                    }
                    if (d == null) continue;
                    String name = al.name.length() > 0 ? al.name : d.title;
                    for (Item it : d.items) { it.album = name; if (it.akey.length() == 0) it.akey = d.key; all.add(it); }
                }
                final String err = error;
                if (sess != session) return;
                final List<Item> fl = filterForScreensaver(all);
                h.post(new Runnable() {
                    public void run() {
                        if (!running || sess != session) return;
                        if (all.isEmpty()) {
                            status.setText(err + "\nAbre la app «FotosTV» para configurarlo.");
                            return;
                        }
                        rebuild(fl);
                        if (Slideshow.this.all.isEmpty()) {
                            status.setText("Todas las fotos están ocultas.\nPuedes recuperarlas en Ajustes › Explorador.");
                            return;
                        }
                        prefetch();
                    }
                });
                h.postDelayed(new Runnable() {
                    public void run() { if (running && sess == session) refresh(); }
                }, REFRESH_MS);
            }
        });
    }

    // ------------------------------------------------------------ carga de una diapositiva
    /** Versión síncrona (navegación hacia atrás): vídeo o foto. */
    private Slide buildSlide(Item it) {
        try {
            if (Prefs.video(ctx) && MetaFetcher.isVideo(ctx, it)) {
                loadingKey = it.key();
                VidJob job = vidJobs.get(it.key());
                if (job != null && !job.fut.isDone() && !VideoCache.ready(vcache.hdFile(it))) {   // aún se está bajando: en directo
                    Slide t = new Slide();
                    t.item = it;
                    t.album = it.album;
                    t.video = true;
                    t.prog = job.prog;
                    t.streamUrl = vcache.streamFor(it, job.prog);
                    t.hdFut = job.fut;
                    t.date = MetaFetcher.formatDate(it.ts, MetaFetcher.tzFor(ctx, it));
                    return t;
                }
                java.io.File f = vcache.loadVideo(it);
                if (f != null) {
                    Slide t = new Slide();
                    t.item = it;
                    t.album = it.album;
                    t.video = true;
                    t.videoFile = f;
                    t.date = MetaFetcher.formatDate(it.ts, MetaFetcher.tzFor(ctx, it));
                    return t;
                }
            }
            return buildPhoto(it);
        } catch (Throwable e) {     // también la falta de memoria: se da por fallida y el pase sigue
            Diag.e("cargar vídeo o foto", e);
            return null;
        }
    }

    // fotos ya descargadas (comprimidas) para el visor: se guardan muchas porque ocupan poco
    private final java.util.LinkedHashMap<String, byte[]> bytesCache = new java.util.LinkedHashMap<String, byte[]>();
    private long bytesTotal;
    // un cuarto de la memoria de la app, entre 40 y 100 MB
    private static final long BYTES_MAX = Math.max(40L << 20, Math.min(100L << 20, Runtime.getRuntime().maxMemory() / 4));

    private byte[] photoBytes(Item it) throws Exception {
        String k = it.key();
        synchronized (bytesCache) {
            byte[] d = bytesCache.remove(k);
            if (d != null) { bytesCache.put(k, d); return d; }
        }
        byte[] d = AlbumFetcher.get(it.url + "=w" + w + "-h" + hgt);
        synchronized (bytesCache) {
            byte[] old = bytesCache.put(k, d);
            if (old != null) bytesTotal -= old.length;
            bytesTotal += d.length;
            java.util.Iterator<java.util.Map.Entry<String, byte[]>> e = bytesCache.entrySet().iterator();
            while (bytesTotal > BYTES_MAX && e.hasNext()) {
                java.util.Map.Entry<String, byte[]> x = e.next();
                if (x.getKey().equals(k)) continue;
                bytesTotal -= x.getValue().length;
                e.remove();
            }
        }
        return d;
    }

    private boolean hasBytes(String k) {
        synchronized (bytesCache) { return bytesCache.containsKey(k); }
    }

    private Slide buildPhoto(Item it) {
        try {
            Slide t = new Slide();
            t.item = it;
            t.album = it.album;
            long date = it.ts;
            byte[] data = photoBytes(it);
            t.bmp = BitmapFactory.decodeByteArray(data, 0, data.length);
            if (t.bmp == null) return null;
            boolean wantPlace = Prefs.showPlace(ctx);
            if (wantPlace || Prefs.showDate(ctx)) {
                double[] e = MetaFetcher.exif(ctx, it);
                if (e[2] > 0) date = (long) e[2];
                if (wantPlace) t.place = MetaFetcher.place(ctx, e[0], e[1]);
            }
            t.date = MetaFetcher.formatDate(date, date == it.ts ? MetaFetcher.tzFor(ctx, it) : Item.NO_TZ);
            if ((todayMode || (todayKeys != null && todayKeys.contains(it.key()))) && date > 0) {
                int n = FxLogic.yearsAgo(date, System.currentTimeMillis(), java.util.TimeZone.getDefault());
                if (n > 0) t.date += "  \u00B7  hace " + n + (n == 1 ? " año" : " años");
            }
            fillBackground(t);
            return t;
        } catch (Throwable e) {     // también la falta de memoria: se da por fallida y el pase sigue
            Diag.e("preparar foto", e);
            return null;
        }
    }

    // ------------------------------------------------------------ utilidades de la diapositiva
    private static final long FADE_MS = 2000;     // fundido entre fotos: largo, para que el final del movimiento no se note
    private final java.util.concurrent.Executor io = Executors.newSingleThreadExecutor();

    /** Sube la foto a la tarjeta gráfica con antelación, para que el cambio de foto no provoque un tirón en el movimiento. */
    private static void warm(Slide t) {
        try { if (t.bmp != null) t.bmp.prepareToDraw(); } catch (Throwable ignored) { }
        try { if (t.bgSmall != null) t.bgSmall.prepareToDraw(); } catch (Throwable ignored) { }
    }

    // ------------------------------------------------------------ fondo de las verticales (función extra)
    /** Color medio (oscurecido) o miniatura para difuminar, según el ajuste. Fuera del hilo de pantalla. */
    private void fillBackground(Slide t) {
        String mode = Extras.background(ctx);
        if ("black".equals(mode) || t.bmp == null) return;
        try {
            if ("color".equals(mode)) {
                Bitmap one = Bitmap.createScaledBitmap(t.bmp, 1, 1, true);
                int c = one.getPixel(0, 0);
                if (one != t.bmp) one.recycle();
                t.bgColor = Color.rgb(Color.red(c) * 45 / 100, Color.green(c) * 45 / 100, Color.blue(c) * 45 / 100);
            } else {
                // el centro de la foto con la forma de la pantalla, reducido a 32×18: al estirarlo queda difuminado
                int bw = t.bmp.getWidth(), bh = t.bmp.getHeight();
                int cw = bw, ch = Math.round(bw * hgt / (float) w);
                if (ch > bh) { ch = bh; cw = Math.max(1, Math.round(bh * w / (float) hgt)); }
                Bitmap crop = Bitmap.createBitmap(t.bmp, (bw - cw) / 2, (bh - ch) / 2, cw, ch);
                Bitmap small = Bitmap.createScaledBitmap(crop, 96, 54, true);
                if (crop != t.bmp && crop != small) crop.recycle();
                // difuminado de calidad: tres pasadas de desenfoque (casi gaussiano) sobre la miniatura; al estirarla queda un degradado suave
                int[] px = new int[96 * 54];
                small.getPixels(px, 0, 96, 0, 0, 96, 54);
                FxLogic.blur(px, 96, 54, 7, 3);
                Bitmap out = small.isMutable() ? small : Bitmap.createBitmap(96, 54, Bitmap.Config.ARGB_8888);
                out.setPixels(px, 0, 96, 0, 0, 96, 54);
                if (out != small) small.recycle();
                t.bgSmall = out;
            }
        } catch (Throwable ignored) { }
    }

    private void applyBackground(ImageView img, Slide s) {
        View v = bgOf(img);
        if (s.bgSmall != null) {
            android.graphics.drawable.BitmapDrawable d = new android.graphics.drawable.BitmapDrawable(ctx.getResources(), s.bgSmall);
            d.setFilterBitmap(true);
            d.setColorFilter(0xFF8C8C8C, android.graphics.PorterDuff.Mode.MULTIPLY);   // algo más oscuro: la foto destaca
            v.setBackground(d);
        } else v.setBackgroundColor(s.bgColor);
    }

    // ------------------------------------------------------------ movimiento suave (función extra)
    /** Movimiento de una foto: lo hace la tarjeta gráfica (ViewPropertyAnimator), no el hilo de pantalla, y así no se para si éste se atasca. */
    private static class Kb {
        float[] m;            // escala, desplazamientos (fracción de la pantalla) inicial y final
        long dur;
        long t0;              // cuándo empezó (ms de reloj)
        long elapsed;         // lo que llevaba al pausar
        boolean paused;
    }

    private static final android.view.animation.LinearInterpolator LINEAR = new android.view.animation.LinearInterpolator();

    private void resetTransform(View v) {
        v.animate().cancel();
        v.setScaleX(1f);
        v.setScaleY(1f);
        v.setTranslationX(0f);
        v.setTranslationY(0f);
    }

    private void kbStop(View v) {
        kb.remove(v);
        resetTransform(v);
    }

    private void kbStopAll() {
        kb.clear();
        if (a != null) resetTransform(a);
        if (b != null) resetTransform(b);
    }

    private void kbPauseAll(boolean p) {
        for (Map.Entry<View, Kb> e : kb.entrySet()) {
            View v = e.getKey();
            Kb k = e.getValue();
            if (p && !k.paused) {
                k.elapsed = Math.min(k.dur, System.currentTimeMillis() - k.t0);
                v.animate().cancel();
                kbApply(v, k, k.elapsed / (float) k.dur);
                k.paused = true;
            } else if (!p && k.paused) {
                k.paused = false;
                kbRun(v, k, k.elapsed);
            }
        }
    }

    private void kbApply(View v, Kb k, float f) {
        float[] m = k.m;
        v.setScaleX(m[0] + (m[1] - m[0]) * f);
        v.setScaleY(m[0] + (m[1] - m[0]) * f);
        v.setTranslationX((m[2] + (m[3] - m[2]) * f) * w);
        v.setTranslationY((m[4] + (m[5] - m[4]) * f) * hgt);
    }

    private void kbRun(View v, Kb k, long from) {
        kbApply(v, k, from / (float) k.dur);
        k.t0 = System.currentTimeMillis() - from;
        float[] m = k.m;
        v.animate().setListener(null).setUpdateListener(null).setStartDelay(0)
            .scaleX(m[1]).scaleY(m[1]).translationX(m[3] * w).translationY(m[5] * hgt)
            .setDuration(Math.max(1, k.dur - from)).setInterpolator(LINEAR).start();
    }

    /**
     * Movimiento suave (Ken Burns): acercar, alejar, de lado, arriba/abajo o en diagonal, según el ajuste. Dura bastante
     * más que la foto en pantalla: nunca se para a la vista. El relleno va en otra vista y no se mueve (bordes a la vista).
     */
    private void startKenBurns(ImageView v) {
        kbStop(v);
        if (!Extras.on(ctx, Extras.KEN_BURNS) || browse()) return;
        final boolean edges = "show".equals(Extras.str(ctx, Extras.KB_EDGE, "hide"));
        final float[] m = FxLogic.kenBurnsPath(Extras.str(ctx, Extras.KB_STYLE, "mix"), new java.util.Random(), edges);
        // el movimiento dura lo que la foto está en pantalla (su tiempo más el fundido) y un 60 % más, a la misma velocidad.
        // La velocidad (lenta/normal) cambia cuánto recorre en ese tiempo; el alejar con los bordes a la vista siempre acaba entero.
        long dur = Prefs.interval(ctx) * 1000L + FADE_MS;
        float part = "normal".equals(Extras.str(ctx, Extras.KB_SPEED, "slow")) ? 0.65f : 0.4f;
        if (edges && m[1] < m[0]) part = 1f;
        if (part < 1f) {
            float more = Math.min(1f, part * 1.6f);
            dur = (long) (dur * (more / part));
            part = more;
        } else {
            // alejar con los bordes a la vista: también dura un 60 % más (a la misma velocidad) para que no se pare al final
            dur = (long) (dur * 1.6f);
            for (int q = 1; q < 6; q += 2) m[q] = m[q - 1] + (m[q] - m[q - 1]) * 1.6f;
        }
        for (int q = 1; q < 6; q += 2) m[q] = m[q - 1] + (m[q] - m[q - 1]) * part;
        if (edges) {
            // con los bordes a la vista la foto se ve entera (nunca recortada) y la escala va referida a esa
            Drawable dr = v.getDrawable();
            if (dr instanceof android.graphics.drawable.BitmapDrawable) {
                Bitmap bm = ((android.graphics.drawable.BitmapDrawable) dr).getBitmap();
                if (bm != null && bm.getWidth() > 0 && bm.getHeight() > 0 && w > 0 && hgt > 0) {
                    float fit = Math.min(w / (float) bm.getWidth(), hgt / (float) bm.getHeight());
                    float fill = Math.max(w / (float) bm.getWidth(), hgt / (float) bm.getHeight());
                    float base = v.getScaleType() == ImageView.ScaleType.CENTER_CROP ? fill : fit;
                    v.setScaleType(ImageView.ScaleType.FIT_CENTER);
                    m[0] *= base / fit;
                    m[1] *= base / fit;
                }
            }
        }
        Kb k = new Kb();
        k.m = m;
        k.dur = dur;
        kb.put(v, k);
        kbRun(v, k, 0);
        if (paused) kbPauseAll(true);
    }

    // ------------------------------------------------------------ precarga de la siguiente
    private int count(int state) {
        int n = 0;
        for (Slide q : queue) if (q.state == state) n++;
        return n;
    }

    /** Mantiene varias diapositivas preparadas por delante. Los vídeos largos se bajan aparte y no frenan las fotos. */
    private static final long STUCK_MS = 90000;

    /**
     * Una foto que lleva más de minuto y medio «preparándose» está colgada (un fallo al montarla o la red sin responder):
     * se quita de la cola para que el pase siga; si no, no dejaba preparar más y el pase se quedaba parado para siempre.
     */
    private void dropStuck() {
        long now = System.currentTimeMillis();
        boolean dropped = false;
        for (int i = queue.size() - 1; i >= 0; i--) {
            Slide q = queue.get(i);
            if (q.state == 0 && now - q.born > STUCK_MS) { queue.remove(i); dropped = true; }
            else if (q.state == 1 && now - q.born > 300000) queue.remove(i);      // un vídeo que no termina de llegar
        }
        if (dropped) {
            Diag.i("pase", "foto colgada: descartada tras " + (STUCK_MS / 1000) + " s");
            // los hilos que las preparaban pueden seguir bloqueados: se sustituyen por otros nuevos
            try { ex.shutdownNow(); } catch (Throwable ignored) { }
            ex = Executors.newFixedThreadPool(2);
        }
    }

    /** Vigilante: cada 20 s comprueba que el pase no se ha quedado esperando a una foto colgada. */
    private final Runnable watchdog = new Runnable() {
        public void run() {
            if (!running) return;
            h.postDelayed(this, 20000);
            if (browse()) return;
            prefetch();
            if (waiting && (!paused || cur == null) && !asleep() && count(2) > 0) { waiting = false; goNext(); }
        }
    };

    private void prefetch() {
        if (!running || browse()) return;
        dropStuck();
        int guard = 0, jumped = 0;
        final boolean skip = skipVideos();
        while (running && guard++ < 50 && count(2) < AHEAD && count(0) < 2 && count(1) < 2 && queue.size() < 8) {
            Item it = nextItem();
            if (it == null) break;
            if (isHidden(it)) continue;
            if (skip && knownVideo(it) && !canPlay(it)) {       // sin vídeos nuevos por hoy: uno de los guardados o, si no, otra foto
                Item s = savedVideo();
                if (s == null) {
                    guard--;
                    if (++jumped > all.size()) break;
                    continue;
                }
                it = s;
            }
            startBuild(it);
        }
    }

    private boolean knownVideo(Item it) {
        Boolean v = MetaFetcher.cachedVideo(ctx, it);
        return v != null && v.booleanValue();
    }

    /** ¿Puede salir este vídeo en el pase? Si ya está guardado en la tele o si queda alguno nuevo por descargar hoy. */
    private boolean canPlay(Item it) {
        String m = paseVid();
        return !"none".equals(m) && (vcache.saved(it) || ("all".equals(m) ? VideoGate.paseOpen() : VideoGate.paseRoom()));
    }

    /** Igual, y apunta la descarga para el tope del día. */
    private boolean takeVideo(Item it) {
        return canPlay(it) && (vcache.saved(it) || "all".equals(paseVid()) || VideoGate.takePase());
    }

    /** Vídeos en el pase: none | few | all. */
    private String paseVid() { return Prefs.video(ctx) ? Extras.str(ctx, Extras.PASE_VID, "few") : "none"; }

    /** Con orden al azar, un vídeo ya guardado que no haya salido hace poco, para ponerlo en lugar de otro que no se puede bajar hoy. */
    private Item savedVideo() {
        if (!isRandom() || "none".equals(paseVid())) return null;
        java.util.Set<String> ks = vcache.savedKeys();
        if (ks.isEmpty()) return null;
        for (Slide q : queue) if (q.item != null) ks.remove(q.item.key());
        if (cur != null && cur.item != null) ks.remove(cur.item.key());
        for (int i = Math.max(0, hist.size() - 40); i < hist.size(); i++) ks.remove(hist.get(i).key());
        List<Item> l = new ArrayList<Item>();
        for (Item x : all) if (ks.contains(x.key())) l.add(x);
        return l.isEmpty() ? null : l.get(new java.util.Random().nextInt(l.size()));
    }

    /** ¿Se salta el pase los vídeos que no pueden salir? Sí, salvo que no haya ninguna foto (entonces sale su imagen fija). */
    private boolean skipVideos() {
        for (Item x : all) if (!knownVideo(x)) return true;
        return false;
    }

    /** ¿Está oculta? En el álbum «Ocultas» (lista tal cual) no se mira: ahí se ven justo esas. */
    private boolean isHidden(Item it) {
        return !"keep".equals(order()) && Prefs.hiddenAll(ctx).contains(it.key());
    }

    /** ¿El mosaico lleva alguna foto oculta después de prepararlo? */
    private boolean mosaicHidden(Slide t) {
        if (t.item2 == null) return false;
        java.util.Set<String> hid = Prefs.hiddenAll(ctx);
        if (hid.contains(t.item2.key())) return true;
        if (t.others != null) for (Item o : t.others) if (hid.contains(o.key())) return true;
        return false;
    }

    private void startBuild(final Item it) {
        final Slide t = new Slide();
        t.item = it;
        t.album = it.album;
        queue.add(t);
        final int sess = session;
        ex.submit(new Runnable() {
            public void run() {
                boolean isVid = false, skip = false;
                try {
                    if (MetaFetcher.isVideo(ctx, it)) {
                        isVid = takeVideo(it);
                        skip = !isVid && skipVideos();
                    }
                } catch (Throwable ignored) { }
                if (skip) {
                    h.post(new Runnable() {
                        public void run() {
                            if (sess != session || !running) return;
                            queue.remove(t);
                            prefetch();
                        }
                    });
                    return;
                }
                if (isVid) {
                    h.post(new Runnable() {
                        public void run() {
                            if (sess != session || !running) return;
                            t.video = true;
                            t.state = 1;
                            startVideo(t, sess);
                            prefetch();             // la foto siguiente no espera al vídeo
                        }
                    });
                    return;
                }
                // pase lo que pase (falta de memoria incluida) la foto termina como «lista» o «fallida»: nunca se queda a medias
                Slide p0 = null;
                try { p0 = buildPhoto(it); } catch (Throwable e) { Diag.e("preparar foto", e); p0 = null; }
                if (p0 != null) {
                    try { mosaic.groupUp(it, p0); } catch (Throwable ignored) { }
                    try { Credit.fill(ctx, p0, false); } catch (Throwable ignored) { }
                    try { warm(p0); } catch (Throwable ignored) { }   // la subida a la tarjeta gráfica, aquí y no en el hilo de pantalla
                }
                final Slide p = p0;
                h.post(new Runnable() {
                    public void run() {
                        if (sess != session || !running) return;
                        if (p == null) { t.state = 3; } else {
                            t.bmp = p.bmp; t.date = p.date; t.place = p.place; t.state = 2;
                            t.item2 = p.item2; t.others = p.others; t.credit = p.credit; t.creditPending = p.creditPending;
                            t.bgColor = p.bgColor; t.bgSmall = p.bgSmall;
                        }
                        onBuilt(t);
                        creditLater(t);
                    }
                });
            }
        });
    }

    private void startVideo(final Slide t, final int sess) {
        vex.submit(new Runnable() {
            public void run() {
                java.io.File f = null;
                java.util.concurrent.Future<java.io.File> fut = null;
                final VideoProxy.Prog pr = new VideoProxy.Prog();
                t.prog = pr;
                try {   // fecha y lugar del vídeo (de sus metadatos) para mostrarlos sobre la barra
                    if (Prefs.showPlace(ctx) || Prefs.showDate(ctx)) {
                        double[] e = MetaFetcher.exif(ctx, t.item);
                        t.date = MetaFetcher.formatDate(t.item.ts, MetaFetcher.tzFor(ctx, t.item));
                        if (Prefs.showPlace(ctx)) t.place = MetaFetcher.place(ctx, e[0], e[1]);
                    }
                } catch (Throwable ignored) { }
                try {
                    if (VideoCache.ready(vcache.hdFile(t.item))) f = vcache.hdFile(t.item);
                    else {
                        fut = hdEx.submit(new java.util.concurrent.Callable<java.io.File>() {
                            public java.io.File call() { return vcache.loadVideo(t.item, pr); }
                        });
                        for (Map.Entry<String, VidJob> e : vidJobs.entrySet()) if (e.getValue().fut.isDone()) vidJobs.remove(e.getKey());
                        vidJobs.put(t.item.key(), new VidJob(fut, pr));
                    }
                } catch (Exception ignored) { }
                // el vídeo solo entra en el pase cuando ya hay unos segundos descargados: mientras, siguen las fotos
                if (f == null && fut != null) {
                    long t0 = System.currentTimeMillis();
                    while (!fut.isDone() && sess == session && running && System.currentTimeMillis() - t0 < 180000) {
                        if (pr.len > 0 && pr.written >= Math.min(pr.len, 6L * 1024 * 1024)) break;
                        try { Thread.sleep(100); } catch (InterruptedException ie) { return; }
                    }
                    if (fut.isDone()) {
                        try { f = fut.get(); } catch (Exception ignored) { f = null; }
                        fut = null;
                    }
                }
                final java.io.File got = f;
                final java.util.concurrent.Future<java.io.File> hf = fut;
                h.post(new Runnable() {
                    public void run() {
                        if (sess != session || !running) return;
                        t.date = MetaFetcher.formatDate(t.item.ts, MetaFetcher.tzFor(ctx, t.item));
                        if (got != null) t.videoFile = got;
                        else if (hf != null) { t.streamUrl = vcache.streamFor(t.item, t.prog); t.hdFut = hf; }
                        else { t.video = false; t.state = 3; onBuilt(t); return; }
                        t.state = 2;
                        onBuilt(t);
                    }
                });
            }
        });
    }

    private void onBuilt(Slide t) {
        if (!queue.contains(t)) return;
        if (t.state == 3) {
            queue.remove(t);
            fails++;
            if (cur == null && count(2) == 0 && count(0) == 0 && count(1) == 0)
                status.setText("Sin conexión con Google Fotos. Reintentando…");
            h.postDelayed(new Runnable() {
                public void run() { prefetch(); }
            }, fails <= 3 ? 500L * fails : Math.min(fails, 10) * 15000L);
            return;
        }
        fails = 0;
        if (isHidden(t.item)) {
            queue.remove(t);
            prefetch();
            return;
        }
        if (t.state == 2 && mosaicHidden(t)) {      // se ocultó una de sus fotos mientras se montaba: se prepara otra vez sin ella
            queue.remove(t);
            startBuild(t.item);
            return;
        }
        if (waiting && (!paused || cur == null)) { waiting = false; goNext(); }
        else prefetch();
    }

    /** Primera diapositiva lista de la cola (si el vídeo de turno aún se baja, pasa la siguiente y él entra cuando esté). */
    private Slide takeReady() {
        for (int i = 0; i < queue.size(); i++) {
            if (queue.get(i).state == 2) return queue.remove(i);
        }
        return null;
    }

    private final Runnable tick = new Runnable() {
        public void run() { if (!paused && !asleep()) goNext(); }
    };

    // ------------------------------------------------------------ navegación
    // ------------------------------------------------------------ visor tipo álbum
    private int indexOfKey(String k) {
        if (k == null) return -1;
        for (int i = 0; i < items.size(); i++) if (items.get(i).key().equals(k)) return i;
        return -1;
    }

    private void syncAuto() {
        queue.clear();
        int i = indexOfKey(browseKey != null ? browseKey : (cur != null ? cur.item.key() : null));
        if (i >= 0) idx = i;
        waiting = false;
        prefetch();
    }

    // caché pequeña de fotos ya preparadas para pasar al instante con ◀ ▶ en el visor
    private final java.util.LinkedHashMap<String, Slide> bcache = new java.util.LinkedHashMap<String, Slide>();
    private java.util.concurrent.ExecutorService pex;
    private static final int BCACHE_MAX = 6;

    private Slide bcacheGet(String k) {
        synchronized (bcache) {
            Slide v = bcache.remove(k);
            if (v != null) bcache.put(k, v);
            return v;
        }
    }

    private void bcachePut(String k, Slide v) {
        synchronized (bcache) {
            bcache.remove(k);
            bcache.put(k, v);
            while (bcache.size() > BCACHE_MAX) {
                java.util.Iterator<String> it = bcache.keySet().iterator();
                it.next();
                it.remove();
            }
        }
    }

    /** En el visor, baja por detrás varias fotos por delante y alguna por detrás; las más cercanas ya decodificadas. */
    private void browseAhead(Item from) {
        if (pex == null) return;
        final int ci = indexOfKey(from.key());
        if (ci < 0) return;
        final int sess = session;
        final String centre = from.key();
        int[] offs = new int[30];
        offs[0] = 1; offs[1] = -1; offs[2] = 2;
        for (int n = 3; n < 30; n++) offs[n] = n <= 5 ? n : (n == 6 ? -2 : (n == 7 ? -3 : n - 2));
        // 1) averiguar de golpe cuáles de las próximas son vídeos (si no, cada una pide su dato al pasar)
        final java.util.List<Item> unknown = new java.util.ArrayList<Item>();
        for (int o : offs) {
            int i = ci + o;
            if (i < 0 || i >= items.size()) continue;
            Item it = items.get(i);
            if (MetaFetcher.cachedVideo(ctx, it) == null) unknown.add(it);
        }
        if (!unknown.isEmpty() && !detecting) {
            detecting = true;
            pex.submit(new Runnable() {
                public void run() {
                    try {
                        for (int a = 0; a < unknown.size(); a += 20)
                            MetaFetcher.detectVideos(ctx, unknown.subList(a, Math.min(unknown.size(), a + 20)));
                    } catch (Throwable ignored) { }
                    detecting = false;
                }
            });
        }
        for (final int o : offs) {
            int i = ci + o;
            if (i < 0 || i >= items.size()) continue;
            final Item it = items.get(i);
            final boolean decode = o == 1 || o == -1 || o == 2;
            if (decode ? bcacheGet(it.key()) != null : hasBytes(it.key())) continue;
            pex.submit(new Runnable() {
                public void run() {
                    if (sess != session || !running) return;
                    // si ya te has movido lejos, esta tarea no sirve
                    String now = browseKey;
                    if (now != null && !now.equals(centre)) {
                        int ni = indexOfKey(now);
                        if (ni < 0 || Math.abs(ni - ci) > 2) return;
                    }
                    try {
                        if (decode) {
                            if (bcacheGet(it.key()) != null) return;
                            Slide t = buildPhoto(it);
                            if (t != null && sess == session) {
                                try { t.bmp.prepareToDraw(); } catch (Throwable ignored) { }   // sube la imagen a la GPU ya
                                try { Credit.fill(ctx, t, false); } catch (Throwable ignored) { }   // autor (lo que ya se sabe)
                                bcachePut(it.key(), t);
                            }
                        } else if (!hasBytes(it.key())) {
                            photoBytes(it);
                        }
                    } catch (Throwable ignored) { }
                }
            });
        }
    }

    private void browseStep(int dir) {
        if (items.isEmpty()) return;
        String k = browseKey != null ? browseKey : (cur != null ? cur.item.key() : cfg.startKey);
        int ci = indexOfKey(k);
        int ni = ci < 0 ? 0 : ci + dir;
        if (ni < 0) { flash("Es la primera", 1500); return; }
        if (ni >= items.size()) { flash("Es la última", 1500); return; }
        browseTo(items.get(ni));
    }

    /** Va a una foto o vídeo concreto: responde al momento (miniatura + «Cargando vídeo…»). */
    private void browseTo(final Item it) {
        final int myGen = ++gen;
        final int sess = session;
        browseKey = it.key();
        h.removeCallbacks(tick);
        if (cur != null && cur.hdFut != null && !cur.item.key().equals(it.key())) {   // el vídeo que se deja no sigue bajando: el siguiente no espera
            cur.hdFut.cancel(true);
            cur.hdFut = null;
        }
        if (browseLoad != null) { browseLoad.cancel(true); browseLoad = null; }
        if (upLoad != null) { upLoad.cancel(true); upLoad = null; }
        if (loadingKey != null) {   // se salta un vídeo que aún estaba cargando: fuera el letrero
            loadingKey = null;
            h.removeCallbacks(hideToast);
            hideToast.run();
        }
        ex.submit(new Runnable() {
            public void run() {
                boolean vid = false;
                try { vid = Prefs.video(ctx) && MetaFetcher.isVideo(ctx, it); } catch (Throwable ignored) { }
                final boolean isVid = vid;
                Slide cached = bcacheGet(it.key());
                if (cached == null) {
                    cached = buildPhoto(it);   // la foto, o la imagen fija del vídeo
                    if (cached != null) {
                        try { Credit.fill(ctx, cached, false); } catch (Throwable ignored) { }   // autor (lo que ya se sabe)
                        bcachePut(it.key(), cached);
                    }
                }
                final Slide p = cached;
                h.post(new Runnable() {
                    public void run() {
                        if (!running || sess != session || myGen != gen) return;
                        if (p != null) { display(p, !isVid); creditLater(p); }
                        browseAhead(it);
                        if (!isVid) {
                            if (p == null) flash("No se pudo cargar esta foto", 2500);
                            return;
                        }
                        if (VideoGate.blocked() && !vcache.hdFile(it).exists()) { flash(VideoGate.MSG, 5000); return; }
                        loadingKey = it.key();
                        flash("Cargando vídeo…", 600000);
                        browseLoad = bex.submit(new Runnable() {
                            public void run() {
                                java.io.File f = null;
                                boolean low = false;
                                java.util.concurrent.Future<java.io.File> hdF = null;
                                final VideoProxy.Prog pr = new VideoProxy.Prog();
                                try {
                                    f = VideoCache.ready(vcache.hdFile(it)) ? vcache.hdFile(it) : null;
                                    if (f == null) {
                                        // la alta calidad se baja aparte; si no llega enseguida, se empieza con la baja
                                        hdF = hdEx.submit(new java.util.concurrent.Callable<java.io.File>() {
                                            public java.io.File call() {
                                                // al pasar deprisa por varios vídeos no se empieza a bajar ninguno
                                                try { Thread.sleep(600); } catch (InterruptedException ie) { pr.failed = true; return null; }
                                                return vcache.loadHd(it, 120000, pr);
                                            }
                                        });
                                        // se empieza ya en directo con la versión ligera y la buena baja aparte
                                        low = true;
                                    }
                                } catch (RuntimeException ie) {
                                    return;
                                }
                                final java.io.File got = f;
                                final boolean isLow = low;
                                final java.util.concurrent.Future<java.io.File> hdFut = hdF;
                                h.post(new Runnable() {
                                    public void run() {
                                        if (!running || sess != session || myGen != gen) {
                                            if (hdFut != null) hdFut.cancel(true);
                                            return;
                                        }
                                        h.removeCallbacks(hideToast);
                                        hideToast.run();
                                        if (got == null && !isLow) { flash("No se pudo cargar el vídeo", 3000); return; }
                                        Slide v = new Slide();
                                        v.item = it;
                                        v.album = it.album;
                                        v.video = true;
                                        v.videoFile = got;
                                        if (got == null && isLow) { v.prog = pr; v.streamUrl = vcache.streamFor(it, pr); }
                                        v.state = 2;
                                        v.date = p != null && p.date != null ? p.date : MetaFetcher.formatDate(it.ts, MetaFetcher.tzFor(ctx, it));
                                        v.place = p != null ? p.place : null;
                                        display(v, true);
                                        if (isLow && hdFut != null) {
                                            // se ve en directo (con búfer) y a la vez se guarda en la caché; si el directo falla, se usa el guardado
                                            v.hdFut = hdFut;
                                        }
                                    }
                                });
                            }
                        });
                    }
                });
            }
        });
    }

    /** Espera a la alta calidad y, cuando llega, sigue el vídeo por donde iba. */
    private void upgradeVideo(final Item it, final java.util.concurrent.Future<java.io.File> hdF,
                              final int sess, final int myGen, final Slide meta) {
        upLoad = vex.submit(new Runnable() {
            public void run() {
                java.io.File f = null;
                try { f = hdF.get(); }
                catch (InterruptedException ie) { hdF.cancel(true); return; }
                catch (Exception ignored) { }
                final java.io.File hd = f;
                h.post(new Runnable() {
                    public void run() {
                        if (!running || sess != session || myGen != gen) return;
                        if (cur == null || cur.item == null || !cur.item.key().equals(it.key())) return;
                        h.removeCallbacks(hideToast);
                        hideToast.run();
                        if (hd == null) { flash(VideoGate.blocked() ? VideoGate.MSG : "No se pudo cargar el vídeo", 4000); if (!manual()) endVideo(); return; }
                        int pos = 0;
                        try { if (player != null) pos = player.getCurrentPosition(); } catch (Exception ignored) { }
                        Slide v = new Slide();
                        v.item = it;
                        v.album = it.album;
                        v.video = true;
                        v.videoFile = hd;
                        v.state = 2;
                        v.startMs = pos;
                        v.date = meta != null && meta.date != null ? meta.date : MetaFetcher.formatDate(it.ts, MetaFetcher.tzFor(ctx, it));
                        v.place = meta != null ? meta.place : null;
                        display(v, false);
                    }
                });
            }
        });
    }

    private void goNext() {
        if (!running || asleep()) return;      // de noche con pantalla negra, el pase espera
        if (browse()) { browseStep(1); return; }
        if (histPos < hist.size() - 1) {
            navigateTo(hist.get(histPos + 1), histPos + 1);
        } else {
            Slide s = takeReady();
            if (s != null) {
                gen++;
                display(s, true);
                prefetch();
            } else {
                waiting = true;
                prefetch();
            }
        }
    }

    private void goPrev() {
        if (browse()) { browseStep(-1); return; }
        if (histPos > 0) {
            navigateTo(hist.get(histPos - 1), histPos - 1);
        } else if (manual() && cur != null) {
            // visor: la anterior en la lista, aunque todavía no haya pasado por ella
            int ci = -1;
            for (int i = 0; i < items.size(); i++)
                if (items.get(i).key().equals(cur.item.key())) { ci = i; break; }
            if (ci > 0) {
                Item prev = items.get(ci - 1);
                hist.add(0, prev);
                histPos++;
                navigateTo(prev, 0);
            } else {
                flash("Es la primera", 1500);
            }
        } else {
            flash("No hay fotos anteriores", 1500);
            if (!paused && cur != null && !playingVideo) {        // si estaba en pausa, el pase sigue
                h.removeCallbacks(tick);
                h.postDelayed(tick, Prefs.interval(ctx) * 1000L);
            }
        }
    }

    private void navigateTo(final Item it, final int pos) {
        final int myGen = ++gen;
        h.removeCallbacks(tick);
        final int sess = session;
        Boolean vid = Prefs.video(ctx) ? MetaFetcher.cachedVideo(ctx, it) : null;
        if (vid != null && vid && !vcache.hdFile(it).exists() && !vcache.lqFile(it).exists()) flash("Cargando vídeo…", 5000);
        ex.submit(new Runnable() {
            public void run() {
                final Slide s = buildSlide(it);
                if (s != null && !s.video && s.bmp != null) { try { mosaic.regroup(it, s); Credit.fill(ctx, s, false); warm(s); } catch (Throwable ignored) { } }
                h.post(new Runnable() {
                    public void run() {
                        if (!running || sess != session || myGen != gen) return;
                        int p = hist.indexOf(it);
                        if (p < 0) { goNext(); return; }
                        if (s == null) {          // no se pudo cargar: se salta
                            hist.remove(p);
                            if (p <= histPos) histPos--;
                            goNext();
                            return;
                        }
                        histPos = p;
                        display(s, false);
                        creditLater(s);
                    }
                });
            }
        });
    }

    private void display(Slide s, boolean append) {
        markShown(s.item);
        if (s.item2 != null) markShown(s.item2);
        if (s.others != null) for (Item o : s.others) markShown(o);
        if (append) {
            hist.add(s.item);
            while (hist.size() > 200) hist.remove(0);
            histPos = hist.size() - 1;
        }
        h.removeCallbacks(tick);
        h.removeCallbacks(videoTimeout);
        status.setText("");
        cur = s;
        loadingKey = null;
        vcache.clean(keepVideos());
        if (s.video) {
            playVideo(s);
        } else {
            boolean wasVideo = playingVideo;
            playingVideo = false;
            showImage(s, wasVideo);
            if (!paused) h.postDelayed(tick, Prefs.interval(ctx) * 1000L);
        }
    }

    // ------------------------------------------------------------ mando
    /** Devuelve true si la tecla es de navegación (se consume); false = salir. */
    boolean onKey(int keyCode) {
        if (nightOn) {                                   // de noche, el mando despierta el pase durante 15 minutos
            nightSnooze = System.currentTimeMillis() + 15 * 60 * 1000L;
            setNight(false);
            return true;
        }
        boolean vid = playingVideo && player != null && revealed && cur != null && cur.video && panel == null;
        if (keyCode == android.view.KeyEvent.KEYCODE_MEDIA_PLAY) {          // Play siempre pone en marcha
            if (paused && !manual()) setPaused(false, true);
            else if (vid && vidPaused) toggleVideoPause();
            else if (paused) setPaused(false, true);
            return true;
        }
        if (keyCode == android.view.KeyEvent.KEYCODE_MEDIA_PAUSE) {         // Pausa siempre para
            if (!paused) { if (!(vid && ctlMode)) setPaused(true, true); else if (!vidPaused) toggleVideoPause(); }
            else if (vid && manual() && !vidPaused) { setCtl(true); toggleVideoPause(); }
            return true;
        }
        if (vid) {
            if (ctlMode) {
                switch (keyCode) {
                    case android.view.KeyEvent.KEYCODE_DPAD_CENTER:
                    case android.view.KeyEvent.KEYCODE_ENTER:
                    case android.view.KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE: toggleVideoPause(); return true;
                    case android.view.KeyEvent.KEYCODE_DPAD_RIGHT: seekBy(5000); return true;
                    case android.view.KeyEvent.KEYCODE_DPAD_LEFT: seekBy(-5000); return true;
                    case android.view.KeyEvent.KEYCODE_DPAD_UP: setCtl(false); return true;
                    case android.view.KeyEvent.KEYCODE_DPAD_DOWN: openInfo(); return true;
                    default: break;
                }
            } else if (keyCode == android.view.KeyEvent.KEYCODE_DPAD_DOWN) {
                setCtl(true);
                return true;
            }
        }
        switch (keyCode) {
            case android.view.KeyEvent.KEYCODE_DPAD_RIGHT:
                if (!manual()) setPaused(false, false);
                goNext();
                return true;
            case android.view.KeyEvent.KEYCODE_DPAD_LEFT:
                if (!manual()) setPaused(false, false);
                goPrev();
                return true;
            case android.view.KeyEvent.KEYCODE_DPAD_CENTER:
            case android.view.KeyEvent.KEYCODE_ENTER:
            case android.view.KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE:
                setPaused(!paused, true);       // OK: pausa / continúa
                return true;
            case android.view.KeyEvent.KEYCODE_DPAD_UP:
                hideCurrent();                  // ▲ oculta la foto
                return true;
            case android.view.KeyEvent.KEYCODE_DPAD_DOWN:
                openInfo();                     // ▼ pausa y muestra la información
                return true;
            default:
                return false;
        }
    }

    boolean infoOpen() { return panel != null; }

    /** Atrás dentro de la ficha: si el foco está en el mapa, lo saca del mapa (y no cierra la ficha). */
    boolean infoBack() { return panel != null && panel.handleBack(); }

    private void openInfo() {
        if (cur == null || cur.item == null || panel != null) return;
        resumeAfterInfo = !paused;
        setPaused(true, false);
        infoHeld = false;
        try {
            if (playingVideo && player != null && vidReady && player.isPlaying()) {     // en el visor el pase ya está parado, pero el vídeo no
                player.pause();
                videoHold();
                infoHeld = true;
            }
        } catch (Exception ignored) { }
        final Item shown = cur.item;               // «Ocultar» actúa sobre la foto de la ficha, aunque por detrás ya haya llegado otra
        panel = new InfoPanel(ctx, cur.item, cur.album != null && cur.album.length() > 0 ? cur.album : cur.item.album,
                new Runnable() { public void run() { closeInfo(); } },
                new Runnable() { public void run() { closeInfo(); hide(shown); } });
        root.addView(panel, new FrameLayout.LayoutParams(-1, -1));
        panel.bringToFront();
    }

    /** Cierra la información y sigue por donde estaba (si estaba en marcha). */
    void closeInfo() {
        if (panel == null) return;
        panel.detach();
        panel = null;
        if (resumeAfterInfo) setPaused(false, !vidPaused);     // si el vídeo estaba parado a mano, sigue parado
        else if (infoHeld && browse() && playingVideo && player != null) {
            try { player.start(); videoRun(); } catch (Exception ignored) { }
        }
        resumeAfterInfo = false;
        infoHeld = false;
    }

    static boolean isNavKey(int keyCode) {
        return keyCode == android.view.KeyEvent.KEYCODE_DPAD_RIGHT
                || keyCode == android.view.KeyEvent.KEYCODE_DPAD_LEFT
                || keyCode == android.view.KeyEvent.KEYCODE_DPAD_UP
                || keyCode == android.view.KeyEvent.KEYCODE_DPAD_DOWN
                || keyCode == android.view.KeyEvent.KEYCODE_DPAD_CENTER
                || keyCode == android.view.KeyEvent.KEYCODE_ENTER
                || keyCode == android.view.KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE
                || keyCode == android.view.KeyEvent.KEYCODE_MEDIA_PLAY
                || keyCode == android.view.KeyEvent.KEYCODE_MEDIA_PAUSE;
    }

    private void setPaused(boolean p, boolean announce) {
        if (p == paused) return;
        boolean wasBrowse = browse();
        paused = p;
        if (p && manual()) {
            queue.clear();
            browseKey = cur != null && cur.item != null ? cur.item.key() : browseKey;
        } else if (wasBrowse) {
            syncAuto();
        }
        pauseBadge.setVisibility(p && !manual() ? View.VISIBLE : View.GONE);
        kbPauseAll(p);
        if (p) {
            if (announce && manual()) flash("\u275A\u275A  Pase en pausa", 1500);
            h.removeCallbacks(tick);
            if (playingVideo && player != null && vidReady) { try { player.pause(); } catch (Exception ignored) { } videoHold(); }
        } else {
            if (playingVideo && player != null) {
                if (!vidReady) { h.removeCallbacks(videoTimeout); h.postDelayed(videoTimeout, 60000); }   // aún cargando: se le da otro minuto
                else if (announce || !vidPaused) {
                    vidPaused = false;
                    try { player.start(); } catch (Exception ignored) { }
                    videoRun();
                }
            } else if (announce && waiting && count(2) > 0) {      // la siguiente llegó durante la pausa
                waiting = false;
                goNext();
            } else if (announce && cur != null) {
                h.removeCallbacks(tick);
                h.postDelayed(tick, Prefs.interval(ctx) * 1000L);
            }
            if (announce) flash(manual() ? "\u25B6  Pase automático" : "\u25B6  Continúa el pase", 1500);
        }
    }

    private void hideCurrent() {
        if (cur != null) hide(cur.item);
    }

    private void hide(Item it) {
        if (it == null) return;
        if (cfg != null && cfg.guest) { flash("Las fotos temporales no se pueden ocultar", 2000); return; }
        boolean isCur = cur != null && cur.item != null && cur.item.key().equals(it.key());
        int hideAt = manual() ? indexOfKey(it.key()) : -1;
        Prefs.hide(ctx, it.key());
        synchronized (this) {
            for (int i = all.size() - 1; i >= 0; i--)
                if (all.get(i).key().equals(it.key())) all.remove(i);
            for (int i = items.size() - 1; i >= 0; i--) {
                if (items.get(i).key().equals(it.key())) {
                    items.remove(i);
                    if (i <= idx) idx--;
                }
            }
        }
        for (int i = hist.size() - 1; i >= 0; i--) {
            if (hist.get(i).key().equals(it.key())) {
                hist.remove(i);
                if (i <= histPos) histPos--;
            }
        }
        List<Item> again = new ArrayList<Item>();
        for (int i = queue.size() - 1; i >= 0; i--) {
            Slide q = queue.get(i);
            if (q.item.key().equals(it.key())) queue.remove(i);
            else if (q.state == 2 && mosaicHidden(q)) { queue.remove(i); again.add(q.item); }   // mosaico ya listo que la llevaba: se rehace sin ella
        }
        if (cfg != null && cfg.items != null) {           // que no vuelva al salir con Inicio y volver
            List<Item> left = new ArrayList<Item>();
            for (Item x : cfg.items) if (!x.key().equals(it.key())) left.add(x);
            cfg.items = left;
        }
        for (Item x : again) startBuild(x);
        flash(Extras.on(ctx, Extras.HIDE_OCULTAS) ? "Foto ocultada. Se recupera en Ajustes › Explorador."
                : "Foto ocultada. La encuentras en el álbum «Ocultas».", 2500);
        if (!isCur) return;                               // la que se ve es otra: el pase o el visor siguen igual
        if (manual()) {
            // visor: se queda como estaba (parado o en pase) y pasa a la siguiente
            if (items.isEmpty()) {
                h.removeCallbacks(tick);
                releasePlayer();
                playingVideo = false;
                cur = null;
                status.setText("Ya no quedan fotos que ver.\nAtrás para volver al mosaico.");
                return;
            }
            if (browse()) {
                browseTo(items.get(Math.max(0, Math.min(hideAt, items.size() - 1))));
            } else {
                cur = null;
                goNext();
            }
            return;
        }
        setPaused(false, false);
        cur = null;
        if (all.isEmpty()) {
            h.removeCallbacks(tick);
            releasePlayer();
            playingVideo = false;
            status.setText("Todas las fotos están ocultas.\nPuedes recuperarlas en Ajustes › Explorador.");
            return;
        }
        goNext();
    }

    private void showImage(Slide s, final boolean hideVideo) {
        final ImageView front = showingA ? a : b;
        final ImageView back = showingA ? b : a;
        h.removeCallbacks(revealLater);
        fadeCancel(front);
        fadeCancel(back);
        videoHolder.animate().cancel();
        slideAlpha(front, 1f);                  // si se salta rápido, lo que estaba entrando queda completo
        back.setScaleType(scaleFor(s.bmp));
        back.setImageBitmap(s.bmp);
        applyBackground(back, s);
        slideAlpha(back, 0f);
        slideToFront(back);
        overlaysToFront();
        if (browse()) {
            // paso manual por el álbum: cambio inmediato, sin fundido
            setCredit(s);
            slideAlpha(back, 1f);
            front.setImageDrawable(null);
            slideAlpha(front, 0f);
            kbStop(back);
            kbStop(front);
            if (hideVideo) {
                releasePlayer();
                videoHolder.setAlpha(0f);
                videoHolder.setVisibility(View.INVISIBLE);
            }
            info.animate().cancel();
            set(tvAlbum, Prefs.showAlbum(ctx) ? Ui.albumName(s.album) : null);
            set(tvDate, Prefs.showDate(ctx) ? s.date : null);
            setPlace(Prefs.showPlace(ctx) ? s.place : null);
            setCaption(s);
            info.setVisibility(View.VISIBLE);
            info.requestLayout();
            info.setAlpha(1f);
            showingA = !showingA;
            return;
        }
        setInfo(s);
        if (hideVideo) releasePlayer();
        startKenBurns(back);
        final String tr = Extras.str(ctx, Extras.TRANSITION, "fade");
        final android.animation.AnimatorSet fade = new android.animation.AnimatorSet();
        if ("wipe".equals(tr) && back.getWidth() > 0) {
            // cortinilla: la foto nueva aparece desde la derecha, como si se corriera una cortina
            slideAlpha(back, 1f);
            final int w = back.getWidth(), hh = back.getHeight();
            android.animation.ValueAnimator va = android.animation.ValueAnimator.ofFloat(0f, 1f);
            va.addUpdateListener(new android.animation.ValueAnimator.AnimatorUpdateListener() {
                public void onAnimationUpdate(android.animation.ValueAnimator an) {
                    float f = (Float) an.getAnimatedValue();
                    android.graphics.Rect r = new android.graphics.Rect((int) (w * (1f - f)), 0, w, hh);
                    back.setClipBounds(r);
                    bgOf(back).setClipBounds(new android.graphics.Rect(r));
                }
            });
            fade.play(va);
            fade.setDuration(900);
        } else {
            android.animation.ObjectAnimator fa = android.animation.ObjectAnimator.ofFloat(back, View.ALPHA, 1f);
            android.animation.ObjectAnimator fb = android.animation.ObjectAnimator.ofFloat(bgOf(back), View.ALPHA, 1f);
            fade.playTogether(fa, fb);
            fade.setDuration("cut".equals(tr) ? 1 : hideVideo ? 800 : FADE_MS);
        }
        fade.setInterpolator(new AccelerateDecelerateInterpolator());
        fade.addListener(new android.animation.AnimatorListenerAdapter() {
            boolean cancelled;
            public void onAnimationCancel(android.animation.Animator an) { cancelled = true; }
            public void onAnimationEnd(android.animation.Animator an) {
                if (cancelled) return;
                fades.remove(back);
                back.setClipBounds(null);
                bgOf(back).setClipBounds(null);
                front.setImageDrawable(null);
                slideAlpha(front, 0f);
                kbStop(front);
                if (hideVideo) {
                    videoHolder.setAlpha(0f);
                    videoHolder.setVisibility(View.INVISIBLE);
                }
            }
        });
        fades.put(back, fade);
        fade.start();
        showingA = !showingA;
    }

    // ------------------------------------------------------------ vídeo
    private final Runnable videoTimeout = new Runnable() {
        public void run() {
            if (player != null && !player.isPlaying() && !paused) flash("El vídeo no termina de cargar", 4000);
            endVideo();
        }
    };

    private final Runnable revealLater = new Runnable() {
        public void run() { revealVideo(); }
    };

    /** Congela el último fotograma del vídeo en una imagen para poder fundir desde él. */
    private void freezeVideoFrame() {
        try {
            Bitmap bm = videoView.getBitmap();
            if (bm == null) return;
            ImageView old = showingA ? a : b;
            ImageView snap = showingA ? b : a;
            fadeCancel(old);
            fadeCancel(snap);
            snap.setScaleType(ImageView.ScaleType.FIT_CENTER);
            snap.setImageBitmap(bm);
            bgOf(snap).setBackgroundColor(Color.BLACK);
            kbStop(snap);
            kbStop(old);
            slideAlpha(snap, 1f);
            slideToFront(snap);
            overlaysToFront();
            old.setImageDrawable(null);
            slideAlpha(old, 0f);
            showingA = !showingA;
        } catch (Throwable ignored) { }
    }

    /** Muestra el vídeo con fundido, solo cuando ya se ha pintado su primer fotograma. */
    /** true si la vista de vídeo enseña un fotograma verde uniforme (el decodificador aún no ha pintado nada real). */
    private boolean looksGreen() {
        try {
            Bitmap b = videoView.getBitmap(32, 18);
            if (b == null) return false;
            int green = 0, n = 0;
            for (int y = 0; y < b.getHeight(); y++) {
                for (int x = 0; x < b.getWidth(); x++) {
                    int c = b.getPixel(x, y);
                    int r = Color.red(c), g = Color.green(c), bl = Color.blue(c);
                    n++;
                    if (g > r + 40 && g > bl + 40) green++;
                }
            }
            b.recycle();
            return n > 0 && green * 100 / n >= 90;
        } catch (Throwable t) {
            return false;
        }
    }

    private void revealVideo() {
        if (revealed || !running || !playingVideo || cur == null || !cur.video) return;
        long waited = System.currentTimeMillis() - videoStart;
        // no se enseña hasta que el reproductor ha pintado un fotograma real (y no el verde inicial)
        if (!frameRendered && waited < 6000) { h.postDelayed(revealLater, 250); return; }
        if (looksGreen() && greenTries++ < 25) { h.postDelayed(revealLater, 150); return; }
        revealed = true;
        fitVideo(vidW, vidH);
        videoHolder.bringToFront();
        overlaysToFront();
        videoUi(true);
        videoHolder.animate().alpha(1f).setDuration(1000)
            .setInterpolator(new AccelerateDecelerateInterpolator())
            .withEndAction(new Runnable() { public void run() { if (revealed && playingVideo) kbStopAll(); } }).start();
    }

    /** Álbum, fecha y lugar del vídeo (la hora no), según lo que se tenga activado en los ajustes. */
    private void setVidCaption(Slide s) {
        StringBuilder b = new StringBuilder();
        String al = Prefs.showAlbum(ctx) ? Ui.albumName(s.album) : null;
        if (al != null && al.length() > 0) b.append(al);
        if (Prefs.showDate(ctx) && s.date != null && s.date.length() > 0) { if (b.length() > 0) b.append('\n'); b.append(s.date); }
        if (Prefs.showPlace(ctx) && s.place != null && s.place.length() > 0) { if (b.length() > 0) b.append('\n'); b.append(s.place); }
        String cap = s.item != null ? Extras.caption(ctx, s.item.key()) : "";
        if (cap.length() > 0) { if (b.length() > 0) b.append('\n'); b.append(cap); }
        vidCaption.setText(b.toString());
    }

    /** El vídeo corre: cuenta el tiempo visto y pone el tope para pasar a lo siguiente (lo que queda y un margen, o «Duración máxima»). */
    private void videoRun() {
        vidSince = System.currentTimeMillis();
        int pos = 0;
        try { if (player != null) pos = player.getCurrentPosition(); } catch (Exception ignored) { }
        armVideoTimeout(pos);
    }

    private void armVideoTimeout(int pos) {
        h.removeCallbacks(videoTimeout);
        if (paused || player == null || !vidReady) return;
        int dur = 0;
        try { dur = player.getDuration(); } catch (Exception ignored) { }
        long seen = vidShown + (vidSince > 0 ? System.currentTimeMillis() - vidSince : 0);
        h.postDelayed(videoTimeout, FxLogic.videoLeft(dur, pos, seen, manual() ? 0 : Extras.num(ctx, Extras.VIDEO_MAX) * 1000L));
    }

    /** El vídeo se para (pausa o ficha): el tope no corre mientras tanto. */
    private void videoHold() {
        if (vidSince > 0) vidShown += System.currentTimeMillis() - vidSince;
        vidSince = 0;
        h.removeCallbacks(videoTimeout);
    }

    private void playVideo(final Slide s) {
        setVidCaption(s);
        playingVideo = true;
        revealed = false;
        frameRendered = false;
        greenTries = 0;
        videoStart = System.currentTimeMillis();
        h.removeCallbacks(revealLater);
        videoHolder.animate().cancel();
        if (videoHolder.getVisibility() == View.VISIBLE && videoHolder.getAlpha() > 0.5f) freezeVideoFrame();
        releasePlayer();
        if (s.startMs <= 0) vidShown = 0;
        videoHolder.setVisibility(View.VISIBLE);
        videoHolder.setAlpha(0.01f);   // casi invisible, pero la vista sigue pintándose por detrás
        if (surface == null) { videoWaitingSurface = s; h.postDelayed(videoTimeout, 30000); return; }
        try {
            final MediaPlayer mp = new MediaPlayer();
            player = mp;
            if (s.videoFile != null) mp.setDataSource(s.videoFile.getAbsolutePath());
            else {
                java.util.Map<String, String> hd = new java.util.HashMap<String, String>();
                hd.put("User-Agent", AlbumFetcher.UA);
                mp.setDataSource(ctx, android.net.Uri.parse(s.streamUrl), hd);
            }
            mp.setSurface(surface);
            mp.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                public void onPrepared(MediaPlayer p) {
                    if (p != player) return;
                    vidReady = true;
                    if (!Prefs.sound(ctx) || nightOn) p.setVolume(0f, 0f); else Music.duck(true);   // con el sonido del vídeo, la música se calla
                    if (s.startMs > 0) { try { p.seekTo(s.startMs); } catch (Exception ignored) { } }
                    h.removeCallbacks(progTick);
                    h.post(progTick);
                    p.start();   // también en pausa: hace falta para pintar el primer fotograma
                    vidSince = paused && !manual() ? 0 : System.currentTimeMillis();
                    armVideoTimeout(s.startMs);
                    h.postDelayed(revealLater, 2500);   // por si el reproductor no avisa del primer fotograma
                }
            });
            mp.setOnInfoListener(new MediaPlayer.OnInfoListener() {
                public boolean onInfo(MediaPlayer p, int what, int extra) {
                    if (p == player && what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START) {
                        if (paused && (!manual() || panel != null)) {
                            try { p.pause(); } catch (Exception ignored) { }
                            videoHold();
                            if (panel != null) infoHeld = true;
                        }
                        frameRendered = true;
                        h.removeCallbacks(revealLater);
                        h.postDelayed(revealLater, 250);   // da tiempo a que la vista pinte ese fotograma
                    }
                    return false;
                }
            });
            mp.setOnVideoSizeChangedListener(new MediaPlayer.OnVideoSizeChangedListener() {
                public void onVideoSizeChanged(MediaPlayer p, int vw, int vh) {
                    vidW = vw;
                    vidH = vh;
                    fitVideo(vw, vh);
                }
            });
            mp.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                public void onCompletion(MediaPlayer p) { if (p == player) endVideo(); }
            });
            mp.setOnErrorListener(new MediaPlayer.OnErrorListener() {
                public boolean onError(MediaPlayer p, int what, int extra) {
                    if (p == player && s.streamUrl != null) {
                        if (s.hdFut != null) {
                            java.util.concurrent.Future<java.io.File> f0 = s.hdFut;
                            s.hdFut = null;
                            upgradeVideo(s.item, f0, session, gen, s);
                        } else endVideo();
                        return true;
                    }
                    if (p == player) {
                        flash("No se pudo reproducir este vídeo (error " + what + "/" + extra + ")", 4000);
                        endVideo();
                    }
                    return true;
                }
            });
            h.postDelayed(videoTimeout, s.streamUrl != null ? 90000 : 30000);
            mp.prepareAsync();
        } catch (Exception e) {
            endVideo();
        }
    }

    private void fitVideo(int vw, int vh) {
        if (player != null) {
            try {
                int pw = player.getVideoWidth(), ph = player.getVideoHeight();
                if (pw > 0 && ph > 0) { vw = pw; vh = ph; }
            } catch (Throwable ignored) {}
        }
        if (vw <= 0 || vh <= 0) return;
        float holderW = videoHolder.getWidth(), holderH = videoHolder.getHeight();
        if (holderW <= 0 || holderH <= 0) return;
        float scale = Math.min(holderW / vw, holderH / vh);
        int w = Math.max(1, Math.round(vw * scale)), hh = Math.max(1, Math.round(vh * scale));
        // se ajusta el tamaño de la propia vista (centrada) en vez de usar una matriz: el resto queda negro
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(w, hh, Gravity.CENTER);
        videoView.setTransform(null);
        videoView.setLayoutParams(lp);
    }

    private void endVideo() {
        h.removeCallbacks(videoTimeout);
        videoWaitingSurface = null;
        if (!playingVideo) return;
        if (paused) return;   // en pausa se queda en el vídeo
        goNext();
    }

    /** Con un vídeo en marcha desaparecen hora, fecha, álbum, etc. */
    private void videoUi(boolean on) {
        if (on) {
            info.animate().cancel();
            info.setVisibility(View.INVISIBLE);
            clockBox.setVisibility(View.INVISIBLE);
            shade.setVisibility(View.INVISIBLE);
        } else {
            if (nightOn) return;                     // de noche, sin textos
            clockBox.setVisibility(Prefs.clock(ctx) ? View.VISIBLE : View.GONE);
            shade.setVisibility(anyText() ? View.VISIBLE : View.GONE);
        }
    }

    /** ¿Hay algún texto sobre la foto? (entonces se oscurece un poco la parte de abajo para que se lea) */
    private boolean anyText() {
        return Prefs.clock(ctx) || Prefs.showAlbum(ctx) || Prefs.showDate(ctx) || Prefs.showPlace(ctx) || Extras.on(ctx, Extras.CAPTIONS);
    }

    private void setCtl(boolean on) {
        ctlMode = on;
        if (progFillBg != null) progFillBg.setColor(on ? Ui.ACCENT : Color.WHITE);
        if (progFill != null) progFill.invalidate();
    }

    private boolean vidPaused;

    /** Pausa o reanuda solo el vídeo (el pase no se toca). */
    private void toggleVideoPause() {
        if (player == null) return;
        try {
            if (vidPaused) {
                vidPaused = false;
                player.start();
                videoRun();
            } else {
                vidPaused = true;
                player.pause();
                videoHold();
            }
        } catch (Exception ignored) { }
    }

    private void seekBy(int ms) {
        try {
            int d = player.getDuration();
            int c = player.getCurrentPosition();
            int max = d > 0 ? d - 500 : Integer.MAX_VALUE;
            VideoProxy.Prog pg = cur != null ? cur.prog : null;
            if (pg != null && !pg.done && pg.len > 0 && d > 0)   // solo hasta donde ya está bajado
                max = Math.min(max, (int) (d * (pg.written / (double) pg.len)) - 4000);
            int target = Math.max(0, Math.min(max, c + ms));
            if (ms > 0 && target <= c) return;
            player.seekTo(target);
            if (!vidPaused) armVideoTimeout(target);        // al retroceder queda más vídeo por ver
        } catch (Exception ignored) { }
        h.removeCallbacks(progTick);
        h.postDelayed(progTick, 150);
    }

    private void releasePlayer() {
        vidPaused = false;
        vidReady = false;
        if (vidSince > 0) vidShown += System.currentTimeMillis() - vidSince;
        vidSince = 0;
        if (ctlMode) setCtl(false);
        if (revealed) videoUi(false);
        h.removeCallbacks(progTick);
        if (progRow != null) progRow.setVisibility(View.GONE);
        if (vidCaption != null) vidCaption.setVisibility(View.GONE);
        Music.duck(false);
        if (player != null) {
            MediaPlayer p = player;
            player = null;
            try { p.stop(); } catch (Exception ignored) { }
            p.release();
        }
    }

    // ------------------------------------------------------------ utilidades
    private ImageView.ScaleType scaleFor(Bitmap bm) {
        String fit = Prefs.fit(ctx);
        if ("crop".equals(fit)) return ImageView.ScaleType.CENTER_CROP;
        if ("fit".equals(fit)) return ImageView.ScaleType.FIT_CENTER;
        float img = bm.getWidth() / (float) bm.getHeight();
        float scr = w / (float) hgt;
        return Math.abs(img - scr) / scr < 0.25f
                ? ImageView.ScaleType.CENTER_CROP : ImageView.ScaleType.FIT_CENTER;
    }

    private final Runnable clockTick = new Runnable() {
        public void run() {
            clock.setText(new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date()));
            updateClockSub();
            h.postDelayed(this, 10000);
        }
    };

    /** Debajo de la hora: la fecha (reloj grande) y el tiempo (si están activados). */
    private void updateClockSub() {
        StringBuilder b = new StringBuilder();
        if (Extras.on(ctx, Extras.WEATHER) && weatherTxt.length() > 0) {
            if (b.length() > 0) b.append("   ");
            b.append(weatherTxt);
        }
        clockSub.setText(b.toString());
        clockSub.setVisibility(b.length() > 0 ? View.VISIBLE : View.GONE);
    }

    /** Pide el tiempo cada 10 minutos (la clase Weather solo va a internet cada media hora). */
    private final Runnable weatherTick = new Runnable() {
        public void run() {
            if (!running) return;
            final int sess = session;
            new Thread(new Runnable() {
                public void run() {
                    final String w = Weather.now(ctx);
                    h.post(new Runnable() {
                        public void run() {
                            if (!running || sess != session) return;
                            weatherTxt = w;
                            updateClockSub();
                        }
                    });
                }
            }, "weather").start();
            h.postDelayed(this, 10 * 60 * 1000L);
        }
    };

    // ------------------------------------------------------------ modo noche (solo salvapantallas y vista previa)
    private final Runnable nightTick = new Runnable() {
        public void run() {
            if (!running) return;
            boolean want = Extras.isNight(ctx) && System.currentTimeMillis() > nightSnooze;
            if (Extras.on(ctx, Extras.TODAY) && todayDay != java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR)) {
                todayDay = java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_YEAR);
                reloadFromCache(new Runnable() {          // pasada la medianoche, los recuerdos del día nuevo
                    public void run() { queue.clear(); prefetch(); }
                });
            }
            if (want != nightOn) setNight(want);
            h.postDelayed(this, 60 * 1000L);
        }
    };

    private void setNight(boolean on) {
        nightOn = on;
        Music.night(on);
        setCredit(cur);                                 // la marca de autor se oculta de noche y vuelve de día
        if (player != null) {                           // de noche, los vídeos sin sonido
            try {
                if (on) { player.setVolume(0f, 0f); Music.duck(false); }
                else if (Prefs.sound(ctx)) { player.setVolume(1f, 1f); Music.duck(true); }
            } catch (Exception ignored) { }
        }
        boolean black = Extras.nightBlack(ctx);
        if (on) {
            nightView.setAlpha(black ? 1f : Extras.nightDimAlpha(ctx));
            nightView.setVisibility(View.VISIBLE);
            nightView.bringToFront();
            info.setVisibility(View.INVISIBLE);
            clockBox.setVisibility(View.INVISIBLE);
            shade.setVisibility(View.INVISIBLE);
            if (black) {                                // pantalla negra: el pase se detiene hasta que acabe la noche
                h.removeCallbacks(tick);
                h.removeCallbacks(videoTimeout);
                h.removeCallbacks(revealLater);
                releasePlayer();
                playingVideo = false;
                videoHolder.animate().cancel();
                videoHolder.setAlpha(0f);
                videoHolder.setVisibility(View.INVISIBLE);
                kbPauseAll(true);
            }
        } else {
            nightView.setVisibility(View.GONE);
            boolean videoOn = playingVideo && revealed;   // con un vídeo en pantalla, los textos siguen ocultos
            if (!videoOn) {
                clockBox.setVisibility(Prefs.clock(ctx) ? View.VISIBLE : View.GONE);
                shade.setVisibility(anyText() ? View.VISIBLE : View.GONE);
                if (cur != null && !cur.video) info.setVisibility(View.VISIBLE);
            }
            if (black && !paused) kbPauseAll(false);
            if (black && !paused) goNext();            // vuelve el pase
        }
    }

    /** De noche con pantalla negra no se pasa de foto. */
    private boolean asleep() { return nightOn && Extras.nightBlack(ctx); }
}
