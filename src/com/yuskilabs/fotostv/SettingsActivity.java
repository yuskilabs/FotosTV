package com.yuskilabs.fotostv;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.ImageView;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SettingsActivity extends Activity implements WebConfigServer.Listener {
    private TextView qrInfo, verInfo, msgView, eyebrow, title, subtitle;
    private ImageView bgA, bgB;                // dos capas para pasar de un fondo a otro con fundido
    private LinearLayout strip;
    private View qrBar, updBtn, firstTop;
    private Button paseBtn;
    private boolean askedStorage;
    private String webUrl;   // dirección de la web de ajustes (sin PIN), o null si aún no está lista
    private boolean updating;
    private WebConfigServer server;
    private final Handler h = new Handler(Looper.getMainLooper());

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        String extra = getIntent().getStringExtra("url");
        if (extra != null && extra.trim().length() > 0) {
            List<Prefs.Album> l = Prefs.albums(this);
            boolean found = false;
            for (Prefs.Album a : l) if (a.url.equals(extra.trim())) found = true;
            if (!found) { l.add(new Prefs.Album(extra.trim(), "", true)); Prefs.saveAlbums(this, l); }
        }

        // fondo a pantalla completa (recuerdo, paisaje o foto propia), oscurecido a la izquierda, arriba y abajo para leer encima
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Ui.BASE);
        root.setClipChildren(false);
        bgA = bgLayer(root);
        bgB = bgLayer(root);
        shade(root, GradientDrawable.Orientation.LEFT_RIGHT, new int[]{0xE6080A18, 0x99080A18, 0x14080A18, 0x00080A18}, -1, Gravity.TOP);
        shade(root, GradientDrawable.Orientation.BOTTOM_TOP, new int[]{0xF2080A18, 0xD9080A18, 0x66080A18, 0x00080A18}, dp(330), Gravity.BOTTOM);
        shade(root, GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0x80080A18, 0x00080A18}, dp(110), Gravity.TOP);

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(0, dp(26), 0, dp(12));
        col.setClipChildren(false);
        col.setClipToPadding(false);
        root.addView(col, new FrameLayout.LayoutParams(-1, -1));

        // arriba: logo a la izquierda; Buscar, Invitado, Ajustes y perfil a la derecha
        LinearLayout top = rowBox(Gravity.CENTER_VERTICAL);
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.logo_full);
        logo.setAdjustViewBounds(true);
        top.addView(logo, new LinearLayout.LayoutParams(-2, dp(48)));
        top.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1f));
        List<View> tops = new ArrayList<View>();
        if (Extras.on(this, Extras.SEARCH)) tops.add(pill("Buscar", R.drawable.ic_search, true, new View.OnClickListener() {
            public void onClick(View v) { startActivity(new Intent(SettingsActivity.this, SearchActivity.class).putExtra("kbd", true)); }
        }));
        tops.add(pill("Invitado", R.drawable.ic_guest, true, new View.OnClickListener() {
            public void onClick(View v) { guestDialog(); }
        }));
        tops.add(pill("Ajustes", R.drawable.ic_settings, true, new View.OnClickListener() {
            public void onClick(View v) { startActivity(new Intent(SettingsActivity.this, AjustesActivity.class)); }
        }));
        if (Prefs.profilesOn(this)) tops.add(profilePill());
        for (View v : tops) {
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, dp(40));
            p.setMargins(dp(10), 0, 0, 0);
            top.addView(v, p);
        }
        col.addView(top, new LinearLayout.LayoutParams(-1, -2));
        col.addView(new View(this), new LinearLayout.LayoutParams(1, 0, 1f));

        // qué se está viendo de fondo (o el saludo)
        eyebrow = text("", 14, 0xFFFFC7AE);
        eyebrow.setTypeface(Ui.BLACK);
        title = text("", 40, Color.WHITE);
        title.setTypeface(Ui.BLACK);
        title.setLetterSpacing(-0.015f);
        title.setIncludeFontPadding(false);
        subtitle = text("", 16, 0xFFDBE2EF);
        for (TextView t : new TextView[]{eyebrow, title, subtitle}) {
            t.setSingleLine(true);
            t.setEllipsize(android.text.TextUtils.TruncateAt.END);
            t.setPadding(dp(44), dp(2), dp(200), dp(2));
            col.addView(t, new LinearLayout.LayoutParams(-1, -2));
        }

        // botones de uso diario
        LinearLayout acts = rowBox(Gravity.CENTER_VERTICAL);
        List<View> main = new ArrayList<View>();
        paseBtn = pill("Ver pase", R.drawable.ic_play, false, new View.OnClickListener() {
            public void onClick(View v) { startActivity(new Intent(SettingsActivity.this, PreviewActivity.class)); }
        });
        main.add(paseBtn);
        main.add(pill("Álbumes", R.drawable.ic_albums, false, new View.OnClickListener() {
            public void onClick(View v) { startActivity(new Intent(SettingsActivity.this, BrowserActivity.class)); }
        }));
        main.add(pill("Filtrar", R.drawable.ic_tune, false, new View.OnClickListener() {
            public void onClick(View v) { startActivity(new Intent(SettingsActivity.this, FilterActivity.class)); }
        }));
        main.add(pill("Lugares", R.drawable.ic_place, false, new View.OnClickListener() {
            public void onClick(View v) { startActivity(new Intent(SettingsActivity.this, PlacesActivity.class)); }
        }));
        for (View v : main) {
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, dp(46));
            p.setMargins(0, 0, dp(12), 0);
            acts.addView(v, p);
        }
        LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(-1, -2);
        ap.setMargins(0, dp(14), 0, dp(18));
        col.addView(acts, ap);

        // tira de álbumes
        TextView at = text("Tus álbumes", 16, Color.WHITE);
        at.setTypeface(Ui.BLACK);
        at.setPadding(dp(44), 0, dp(44), dp(2));
        col.addView(at);
        HorizontalScrollView hs = new HorizontalScrollView(this) {
            /** Deja el margen de la pantalla a los lados de la portada seleccionada, para que no se corte su borde. */
            protected int computeScrollDeltaToGetChildRectOnScreen(android.graphics.Rect r) {
                android.graphics.Rect m = new android.graphics.Rect(r);
                m.inset(-dp(44), 0);
                return super.computeScrollDeltaToGetChildRectOnScreen(m);
            }
        };
        hs.setHorizontalScrollBarEnabled(false);
        hs.setFocusable(false);
        hs.setClipToPadding(false);
        hs.setClipChildren(false);
        hs.setPadding(0, dp(8), 0, dp(8));
        strip = new LinearLayout(this);
        strip.setOrientation(LinearLayout.HORIZONTAL);
        strip.setClipChildren(false);
        strip.setClipToPadding(false);
        strip.setPadding(dp(44), 0, dp(30), 0);              // 30 + los 14 de separación de la última portada
        hs.addView(strip, new ViewGroup.LayoutParams(-2, -1));
        col.addView(hs, new LinearLayout.LayoutParams(-1, dp(CARD_H + 16)));

        // abajo: dirección y PIN (OK enseña el código QR), aviso en marcha y versión
        LinearLayout foot = rowBox(Gravity.CENTER_VERTICAL);
        foot.setPadding(dp(34), 0, dp(44), 0);
        qrInfo = footPill("Configurar desde el móvil", R.drawable.ic_cast, new View.OnClickListener() {
            public void onClick(View v) { qrDialog(); }
        });
        qrBar = qrInfo;
        foot.addView(qrInfo, new LinearLayout.LayoutParams(-2, dp(30)));
        msgView = text("", 13, Color.WHITE);
        msgView.setSingleLine(true);
        msgView.setEllipsize(android.text.TextUtils.TruncateAt.END);
        msgView.setPadding(dp(14), 0, dp(14), 0);
        msgView.setVisibility(View.INVISIBLE);
        foot.addView(msgView, new LinearLayout.LayoutParams(0, -2, 1f));
        updBtn = footPill("", R.drawable.ic_download, new View.OnClickListener() {
            public void onClick(View v) { updateFlow(); }
        });
        updBtn.setVisibility(View.GONE);
        LinearLayout.LayoutParams up = new LinearLayout.LayoutParams(-2, dp(30));
        up.setMargins(0, 0, dp(12), 0);
        foot.addView(updBtn, up);
        ImageView yl = new ImageView(this);
        yl.setImageResource(R.drawable.yuski_h);
        yl.setAdjustViewBounds(true);
        yl.setAlpha(0.85f);
        foot.addView(yl, new LinearLayout.LayoutParams(-2, dp(16)));
        verInfo = text("Versión " + Updater.installed(this), 12, 0xFF9AA5BD);
        verInfo.setPadding(dp(10), 0, 0, 0);
        foot.addView(verInfo);
        LinearLayout.LayoutParams fp = new LinearLayout.LayoutParams(-1, dp(34));
        fp.setMargins(0, dp(6), 0, 0);
        col.addView(foot, fp);

        // recorrido del mando: arriba ↔ botones ↔ tira de álbumes ↔ móvil (no se deja a la geometría)
        for (View v : tops) v.setId(View.generateViewId());
        for (View v : main) v.setId(View.generateViewId());
        qrBar.setId(View.generateViewId());
        updBtn.setId(View.generateViewId());
        firstTop = tops.get(0);
        for (int i = 0; i < tops.size(); i++) {
            View v = tops.get(i);
            v.setNextFocusDownId(paseBtn.getId());
            v.setNextFocusUpId(v.getId());
            v.setNextFocusLeftId(tops.get(Math.max(0, i - 1)).getId());
            v.setNextFocusRightId(tops.get(Math.min(tops.size() - 1, i + 1)).getId());
        }
        for (int i = 0; i < main.size(); i++) {
            View v = main.get(i);
            v.setNextFocusUpId(firstTop.getId());
            v.setNextFocusDownId(qrBar.getId());                 // cuando haya álbumes, a la tira
            v.setNextFocusLeftId(main.get(Math.max(0, i - 1)).getId());
            v.setNextFocusRightId(main.get(Math.min(main.size() - 1, i + 1)).getId());
        }
        mainBtns = main;
        qrBar.setNextFocusUpId(paseBtn.getId());
        updBtn.setNextFocusUpId(paseBtn.getId());
        qrBar.setNextFocusRightId(updBtn.getId());
        updBtn.setNextFocusLeftId(qrBar.getId());

        extrasSig = extrasSig();
        setContentView(root);
        paseBtn.requestFocus();
        paseBtn.post(new Runnable() { public void run() { if (getCurrentFocus() == null || getCurrentFocus() == firstTop) paseBtn.requestFocus(); } });   // con la pantalla ya colocada
        greet(null);
        showLast();
        if (Prefs.idleMin(this) > 0 && !IdleSetup.serviceOn(this)) IdleSetup.reenable(this);
    }

    // ------------------------------------------------------------ piezas de la pantalla
    private static final int CARD_W = 172, CARD_H = 108;
    private List<View> mainBtns;
    private String extrasSig;

    private ImageView bgLayer(FrameLayout root) {
        ImageView v = new ImageView(this);
        v.setScaleType(ImageView.ScaleType.CENTER_CROP);
        root.addView(v, new FrameLayout.LayoutParams(-1, -1));
        return v;
    }

    private void shade(FrameLayout root, GradientDrawable.Orientation o, int[] colors, int height, int gravity) {
        View v = new View(this);
        v.setBackground(new GradientDrawable(o, colors));
        root.addView(v, new FrameLayout.LayoutParams(-1, height, gravity));
    }

    private LinearLayout rowBox(int gravity) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(gravity);
        r.setPadding(dp(44), 0, dp(44), 0);
        r.setClipChildren(false);
        r.setClipToPadding(false);
        return r;
    }

    private StateListDrawable pillBg(int radius, boolean solid) {
        GradientDrawable off = new GradientDrawable();
        off.setColor(solid ? 0x8A1A1F38 : 0x00000000);
        off.setCornerRadius(dp(radius));
        if (solid) off.setStroke(1, 0x40FFFFFF);
        StateListDrawable bg = new StateListDrawable();
        GradientDrawable on = Ui.focused(this, radius);
        bg.addState(new int[]{android.R.attr.state_focused}, on);
        bg.addState(new int[]{android.R.attr.state_pressed}, on);
        bg.addState(new int[]{}, off);
        return bg;
    }

    /** Botón redondeado sobre la foto. Con «compact», solo el icono, y el nombre aparece al llegar con el mando. */
    private Button pill(final String label, int icon, final boolean compact, View.OnClickListener l) {
        final Button b = new Button(this);
        b.setAllCaps(false);
        b.setTypeface(Ui.BLACK);
        b.setTextSize(TypedValue.COMPLEX_UNIT_SP, compact ? 14 : 16);
        b.setTextColor(Color.WHITE);
        b.setSingleLine(true);
        b.setMinWidth(0); b.setMinimumWidth(0); b.setMinHeight(0); b.setMinimumHeight(0);
        b.setStateListAnimator(null);
        b.setGravity(Gravity.CENTER);
        b.setBackground(pillBg(compact ? 20 : 23, true));
        b.setText(compact ? "" : label);
        b.setContentDescription(label);
        android.graphics.drawable.Drawable d = getResources().getDrawable(icon);
        int sz = dp(compact ? 20 : 21);
        d.setBounds(0, 0, sz, sz);
        b.setCompoundDrawables(d, null, null, null);
        b.setCompoundDrawablePadding(dp(compact ? 0 : 9));
        int side = dp(compact ? 10 : 18);
        b.setPadding(side, 0, side, 0);
        b.setOnClickListener(l);
        b.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            public void onFocusChange(View v, boolean has) {
                if (compact) {
                    b.setText(has ? label : "");
                    b.setCompoundDrawablePadding(has ? dp(8) : 0);
                    b.setPadding(dp(has ? 14 : 10), 0, dp(has ? 16 : 10), 0);
                } else grow(v, has, 1.06f);
            }
        });
        return b;
    }

    private static void grow(View v, boolean has, float k) {
        v.animate().scaleX(has ? k : 1f).scaleY(has ? k : 1f).setDuration(130).start();
    }

    /** Botón pequeño y discreto de la línea de abajo. */
    private TextView footPill(String label, int icon, View.OnClickListener l) {
        TextView t = text(label, 13, 0xFFC3CCDF);
        t.setSingleLine(true);
        t.setGravity(Gravity.CENTER_VERTICAL);
        t.setPadding(dp(10), 0, dp(12), 0);
        t.setBackground(pillBg(15, false));
        t.setFocusable(true);
        t.setClickable(true);
        android.graphics.drawable.Drawable d = getResources().getDrawable(icon);
        d.setBounds(0, 0, dp(15), dp(15));
        t.setCompoundDrawables(d, null, null, null);
        t.setCompoundDrawablePadding(dp(8));
        t.setOnClickListener(l);
        t.setTextColor(new android.content.res.ColorStateList(new int[][]{new int[]{android.R.attr.state_focused}, new int[]{}},
                new int[]{Color.WHITE, 0xFFC3CCDF}));
        return t;
    }

    /** Icono (o foto) y nombre del perfil en uso; al pulsarlo se abre una ventana pequeña para elegir perfil (cambian el PIN, el QR y los álbumes). */
    private View profilePill() {
        final int cur = Prefs.profile(this);
        LinearLayout t = new LinearLayout(this);
        t.setOrientation(LinearLayout.HORIZONTAL);
        t.setGravity(Gravity.CENTER_VERTICAL);
        t.setFocusable(true);
        t.setClickable(true);
        t.setPadding(dp(7), 0, dp(15), 0);
        t.setBackground(pillBg(20, true));
        ImageView ic = new ImageView(this);
        Ui.showProfileIcon(ic, cur);
        if (ic.getPaddingLeft() > 0) ic.setPadding(dp(3), dp(3), dp(3), dp(3));
        Ui.round(ic, 13);
        t.addView(ic, new LinearLayout.LayoutParams(dp(26), dp(26)));
        TextView nm = text(Prefs.profileName(this, cur), 14, Color.WHITE);
        nm.setTypeface(Ui.BLACK);
        nm.setSingleLine(true);
        nm.setMaxWidth(dp(130));
        nm.setEllipsize(android.text.TextUtils.TruncateAt.END);
        nm.setPadding(dp(7), 0, 0, 0);
        t.addView(nm, new LinearLayout.LayoutParams(-2, -2));
        t.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                java.util.List<String[]> l = Prefs.profiles(SettingsActivity.this);
                if (l.size() < 2) {
                    Toast.makeText(SettingsActivity.this, "Solo hay el perfil «Familia». Añade más en Ajustes → Perfiles.", Toast.LENGTH_LONG).show();
                    return;
                }
                profilePicker(l, cur);
            }
        });
        return t;
    }

    // ------------------------------------------------------------ fondo y tira de álbumes
    private final java.util.concurrent.ExecutorService exec = java.util.concurrent.Executors.newSingleThreadExecutor();
    private volatile boolean gone;
    private boolean shown, loading, again, photoOn;
    private String sum = "", stripSig;
    private List<Home.Hero> heroes = new ArrayList<Home.Hero>();
    private int heroAt;
    private String heroKey = "";
    private static final long HERO_MS = 45000;

    /** Lo que se vio la última vez, sin esperar a leer los álbumes: la tira y la foto guardada (o un paisaje). */
    private void showLast() {
        Home.Data d = Home.lastCards(this);
        sum = d.sum;
        fillStrip(d.cards);
        greet(null);
        final Home.Hero last = Home.usesPhoto(this) ? Home.lastHero(this) : null;
        if (last == null) { showArt(); return; }
        exec.submit(new Runnable() {
            public void run() {
                final android.graphics.Bitmap b = Home.lastBitmap(SettingsActivity.this);
                h.post(new Runnable() { public void run() { if (gone) return; if (b == null) showArt(); else showHero(last, b); } });
            }
        });
    }

    private void showArt() {
        photoOn = false;
        heroKey = "";
        final int res = Home.artRes(this);
        exec.submit(new Runnable() {
            public void run() {
                android.graphics.Bitmap x = null;
                try { x = android.graphics.BitmapFactory.decodeResource(getResources(), res); } catch (Throwable ignored) { }
                final android.graphics.Bitmap b = x;
                h.post(new Runnable() { public void run() { if (!gone && !photoOn && b != null) { fadeTo(b); greet(null); } } });
            }
        });
    }

    private void showHero(Home.Hero x, android.graphics.Bitmap b) {
        photoOn = true;
        heroKey = x.key;
        fadeTo(b);
        greet(x);
    }

    /** Pasa al fondo nuevo con un fundido (la capa de abajo se queda libre al acabar). */
    private void fadeTo(android.graphics.Bitmap b) {
        final ImageView below = bgA;
        bgB.animate().cancel();
        if (bgB.getDrawable() != null) below.setImageDrawable(bgB.getDrawable());
        bgB.setAlpha(0f);
        bgB.setImageBitmap(b);
        bgB.animate().alpha(1f).setDuration(below.getDrawable() == null ? 250 : 900).withEndAction(new Runnable() {
            public void run() { below.setImageDrawable(null); }
        }).start();
    }

    /** Texto grande: el de la foto de fondo o, con un paisaje o una foto propia, la fecha y un saludo. */
    private void greet(Home.Hero x) {
        if (Prefs.albumsAll(this).isEmpty()) {
            eyebrow.setText("Bienvenido a FotosTV");
            title.setText("Empieza por un álbum");
            subtitle.setText("Baja a «Configurar desde el móvil», pulsa OK y escanea el código.");
        } else if (x != null && x.title.length() > 0) {
            eyebrow.setText(x.eyebrow);
            title.setText(x.title);
            subtitle.setText(x.sub);
        } else {
            java.util.Calendar k = java.util.Calendar.getInstance();
            String f = new java.text.SimpleDateFormat("EEEE, d 'de' MMMM", MetaFetcher.ES).format(k.getTime());
            eyebrow.setText(Character.toUpperCase(f.charAt(0)) + f.substring(1));
            int p = Prefs.profile(this);
            title.setText(FxLogic.greeting(k.get(java.util.Calendar.HOUR_OF_DAY)) + (Prefs.profilesOn(this) && p != 0 ? ", " + Prefs.profileName(this, p) : ""));
            subtitle.setText(sum);
        }
        subtitle.setVisibility(subtitle.length() > 0 ? View.VISIBLE : View.INVISIBLE);
    }

    /** Lee los álbumes en segundo plano y pone al día la tira y el fondo. */
    private void loadHome() {
        if (loading) { again = true; return; }
        loading = true;
        final android.content.Context c = this;
        final int prof = Prefs.profile(this);
        new Thread(new Runnable() {
            public void run() {
                Home.Data x = null;
                Prefs.forceProfile(prof);
                try { x = Home.load(c); Home.saveCards(c, x); } catch (Throwable t) { Diag.e("pantalla de inicio", t); }
                final Home.Data d = x;
                h.post(new Runnable() {
                    public void run() {
                        loading = false;
                        if (gone) return;
                        if (again) { again = false; loadHome(); return; }
                        if (d == null) return;
                        sum = d.sum;
                        fillStrip(d.cards);
                        heroes = d.heroes;
                        heroAt = 0;
                        if (heroes.isEmpty()) { if (photoOn) showArt(); else greet(null); return; }
                        boolean on = false;
                        for (Home.Hero q : heroes) if (photoOn && q.key.equals(heroKey)) on = true;
                        if (!photoOn) greet(null);
                        h.removeCallbacks(nextHero);
                        if (!on && Prefs.hiddenAll(c).contains(heroKey)) showArt();         // se acaba de ocultar: fuera ya
                        // lo de la última vez se deja un rato; si no hay foto puesta, se busca ya
                        if (!on && !photoOn) nextHero.run(); else if (heroes.size() > 1 || !on) h.postDelayed(nextHero, HERO_MS);
                    }
                });
            }
        }, "inicio").start();
    }

    /** Siguiente foto del fondo: se salta los vídeos y las verticales (salvo la elegida por el usuario). */
    private final Runnable nextHero = new Runnable() {
        public void run() {
            if (gone || !shown || heroes.isEmpty()) return;
            final List<Home.Hero> l = heroes;
            final int from = heroAt;
            final boolean mine = "photo".equals(Home.mode(SettingsActivity.this));
            final int w = getResources().getDisplayMetrics().widthPixels, hh = getResources().getDisplayMetrics().heightPixels;
            exec.submit(new Runnable() {
                public void run() {
                    for (int i = 0; i < l.size() && !gone; i++) {
                        final int at = (from + i) % l.size();
                        final Home.Hero x = l.get(at);
                        if (x.key.equals(heroKey) && l.size() > 1) continue;
                        final android.graphics.Bitmap b = Home.fetch(SettingsActivity.this, x, Math.min(w, 1920), Math.min(hh, 1080), !mine);
                        if (b == null) continue;
                        h.post(new Runnable() {
                            public void run() {
                                if (gone || heroes != l) return;
                                heroAt = at + 1;
                                showHero(x, b);
                                if (l.size() > 1) { h.removeCallbacks(nextHero); h.postDelayed(nextHero, HERO_MS); }
                            }
                        });
                        return;
                    }
                }
            });
        }
    };

    private void fillStrip(final List<Home.Card> cards) {
        StringBuilder sg = new StringBuilder();
        for (Home.Card k : cards) sg.append(k.title).append('|').append(k.sub).append('|').append(k.cover).append('|').append(k.go).append('\n');
        if (sg.toString().equals(stripSig)) return;
        stripSig = sg.toString();
        int foc = -1;
        for (int i = 0; i < strip.getChildCount(); i++) if (strip.getChildAt(i).isFocused()) foc = i;
        if (foc >= 0) paseBtn.requestFocus();                      // que no salte a cualquier sitio mientras se rehace
        strip.removeAllViews();
        if (cards.isEmpty()) {
            Home.Card k = new Home.Card();
            k.title = "Añadir un álbum";
            k.sub = "Con el móvil";
            strip.addView(cardView(k, 0), cardParams());
        }
        for (int i = 0; i < cards.size(); i++) strip.addView(cardView(cards.get(i), i), cardParams());
        int n = strip.getChildCount();
        for (int i = 0; i < n; i++) strip.getChildAt(i).setId(View.generateViewId());
        for (int i = 0; i < n; i++) {
            View v = strip.getChildAt(i);
            v.setNextFocusUpId(paseBtn.getId());
            v.setNextFocusDownId(qrBar.getId());
            v.setNextFocusLeftId(strip.getChildAt(Math.max(0, i - 1)).getId());
            v.setNextFocusRightId(strip.getChildAt(Math.min(n - 1, i + 1)).getId());
        }
        stripFocus(strip.getChildAt(Math.max(0, Math.min(foc, n - 1))));
        if (foc >= 0) strip.getChildAt(Math.min(foc, n - 1)).requestFocus();
    }

    /** Desde los botones y desde abajo se vuelve al álbum donde se estaba. */
    private void stripFocus(View card) {
        for (View b : mainBtns) b.setNextFocusDownId(card.getId());
        qrBar.setNextFocusUpId(card.getId());
        updBtn.setNextFocusUpId(card.getId());
    }

    private LinearLayout.LayoutParams cardParams() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(CARD_W), dp(CARD_H));
        p.setMargins(0, 0, dp(14), 0);
        return p;
    }

    private View cardView(final Home.Card k, int i) {
        FrameLayout f = new FrameLayout(this);
        f.setFocusable(true);
        f.setClickable(true);
        GradientDrawable base = new GradientDrawable();
        base.setColor(Ui.SURFACE);
        base.setCornerRadius(dp(14));
        f.setBackground(base);
        Ui.round(f, 14);
        ImageView im = new ImageView(this);
        im.setScaleType(ImageView.ScaleType.CENTER_CROP);
        f.addView(im, new FrameLayout.LayoutParams(-1, -1));
        if (k.go.length() == 0) {                // todavía no hay álbumes
            im.setImageResource(R.drawable.ic_add);
            im.setScaleType(ImageView.ScaleType.FIT_CENTER);
            im.setPadding(0, dp(16), 0, dp(52));
        }
        if (k.cover.length() > 0) Thumbs.get(this).load(im, k.cover, dp(CARD_W), dp(CARD_H));
        if (k.off) {
            View dim = new View(this);
            dim.setBackgroundColor(0x99080A18);
            f.addView(dim, new FrameLayout.LayoutParams(-1, -1));
        }
        View sh = new View(this);
        sh.setBackground(new GradientDrawable(GradientDrawable.Orientation.BOTTOM_TOP, new int[]{0xE6080A18, 0x99080A18, 0x00080A18}));
        f.addView(sh, new FrameLayout.LayoutParams(-1, dp(72), Gravity.BOTTOM));
        LinearLayout tx = new LinearLayout(this);
        tx.setOrientation(LinearLayout.VERTICAL);
        tx.setPadding(dp(12), 0, dp(10), dp(9));
        TextView a = text(k.title, 14, Color.WHITE), b = text(k.sub, 12, k.guest ? 0xFFFFC08A : 0xFFD5DCEA);
        a.setTypeface(Ui.BLACK);
        for (TextView t : new TextView[]{a, b}) {
            t.setPadding(0, 0, 0, 0);
            t.setSingleLine(true);
            t.setEllipsize(android.text.TextUtils.TruncateAt.END);
            tx.addView(t);
        }
        f.addView(tx, new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM));
        GradientDrawable ring = new GradientDrawable();
        ring.setColor(0x00000000);
        ring.setCornerRadius(dp(14));
        ring.setStroke(dp(3), Color.WHITE);
        StateListDrawable fg = new StateListDrawable();
        fg.addState(new int[]{android.R.attr.state_focused}, ring);
        fg.addState(new int[]{}, new android.graphics.drawable.ColorDrawable(0x00000000));
        f.setForeground(fg);
        f.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            public void onFocusChange(View v, boolean has) { grow(v, has, 1.07f); if (has) stripFocus(v); }
        });
        f.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (k.go.length() == 0) { qrDialog(); return; }
                Session.gotoUrl = k.go;
                Session.gotoKey = null;
                startActivity(new Intent(SettingsActivity.this, BrowserActivity.class).putExtra("home", true));
            }
        });
        return f;
    }

    /** Aviso de versión nueva, abajo a la derecha: solo sale cuando la hay. */
    private void showUpdate(String version) {
        ((TextView) updBtn).setText("Actualizar a la " + version);
        updBtn.setVisibility(View.VISIBLE);
    }

    /** Ventana pequeña con los perfiles (icono y nombre); el foco empieza en el que está en uso. */
    private void profilePicker(final java.util.List<String[]> l, final int cur) {
        final android.app.AlertDialog[] dl = new android.app.AlertDialog[1];
        android.widget.ListAdapter ad = new android.widget.BaseAdapter() {
            public int getCount() { return l.size(); }
            public Object getItem(int i) { return l.get(i); }
            public long getItemId(int i) { return i; }
            public View getView(int i, View cv, android.view.ViewGroup parent) {
                int id = Integer.parseInt(l.get(i)[0]);
                LinearLayout r = new LinearLayout(SettingsActivity.this);
                r.setOrientation(LinearLayout.HORIZONTAL);
                r.setGravity(Gravity.CENTER_VERTICAL);
                r.setPadding(dp(16), dp(8), dp(16), dp(8));
                ImageView ic = new ImageView(SettingsActivity.this);
                Ui.showProfileIcon(ic, id);
                if (ic.getPaddingLeft() > 0) ic.setPadding(dp(5), dp(5), dp(5), dp(5));   // icono de la lista (con foto propia, sin margen)
                GradientDrawable sq = new GradientDrawable();
                sq.setColor(Ui.SURFACE);
                sq.setCornerRadius(dp(6));
                ic.setBackground(sq);
                r.addView(ic, new LinearLayout.LayoutParams(dp(32), dp(32)));
                String extra = id == cur ? "  (en uso)" : Prefs.hasCode(SettingsActivity.this, id) ? "  (con código)" : "";
                TextView nm = text(l.get(i)[1] + extra, 16, Color.WHITE);
                nm.setSingleLine(true);
                nm.setEllipsize(android.text.TextUtils.TruncateAt.END);
                nm.setPadding(dp(14), 0, 0, 0);
                if (id == cur) nm.setTypeface(Ui.BLACK);
                r.addView(nm, new LinearLayout.LayoutParams(0, -2, 1f));
                return r;
            }
        };
        dl[0] = new android.app.AlertDialog.Builder(this, android.app.AlertDialog.THEME_DEVICE_DEFAULT_DARK)
            .setTitle("Perfil")
            .setAdapter(ad, new android.content.DialogInterface.OnClickListener() {
                public void onClick(android.content.DialogInterface dd, int which) {
                    if (l.get(which)[0].equals(String.valueOf(cur))) return;
                    switchProfile(Integer.parseInt(l.get(which)[0]), l.get(which)[1]);
                }
            })
            .create();
        dl[0].show();
        try {
            android.view.WindowManager.LayoutParams wp = new android.view.WindowManager.LayoutParams();
            wp.copyFrom(dl[0].getWindow().getAttributes());
            wp.width = Math.min(dp(340), getResources().getDisplayMetrics().widthPixels - dp(32));
            dl[0].getWindow().setAttributes(wp);
            final int at = Math.max(0, Prefs.profileIndex(this, cur));
            final android.widget.ListView lv = dl[0].getListView();
            lv.post(new Runnable() { public void run() { lv.requestFocus(); lv.setSelection(at); } });
        } catch (Throwable ignored) { }
    }

    /** Pasa a otro perfil; si tiene código, antes se pide. */
    private void switchProfile(final int id, final String name) {
        PinPad.enter(this, id, name, new Runnable() {
            public void run() {
                Prefs.setProfile(SettingsActivity.this, id);
                Toast.makeText(SettingsActivity.this, "Perfil «" + name + "»: sus álbumes, ajustes, PIN y web.", Toast.LENGTH_LONG).show();
                recreate();
            }
        });
    }

    /** Qué botones extra hay que enseñar (si cambia al volver de Ajustes, la pantalla se rehace). */
    private String extrasSig() {
        return Extras.on(this, Extras.SEARCH)
                + "," + Prefs.profilesOn(this) + "," + Prefs.profile(this) + "," + Prefs.profiles(this).size()
                + "," + Home.mode(this) + "," + Extras.str(this, Extras.HOME_PHOTO, "")
                + "," + Prefs.profileName(this, Prefs.profile(this)) + "," + Prefs.profileIconIdx(this, Prefs.profile(this))
                + "," + (Prefs.profileImageFile(this, Prefs.profile(this)) == null ? 0 : Prefs.profileImageFile(this, Prefs.profile(this)).lastModified());
    }

    /** Usar la app rearma el inicio automático y el salvapantallas (si el pase se había cerrado solo). */
    @Override public void onUserInteraction() {
        super.onUserInteraction();
        Session.clearClosed(this);
    }

    @Override protected void onStart() {
        super.onStart();
        if (extrasSig != null && !extrasSig.equals(extrasSig())) { recreate(); return; }
        Guest.purgeExpired(this);
        if ("folder".equals(Prefs.musicMode(this)) && android.os.Build.VERSION.SDK_INT >= 23
                && checkSelfPermission(android.Manifest.permission.READ_EXTERNAL_STORAGE) != android.content.pm.PackageManager.PERMISSION_GRANTED
                && !askedStorage) {
            askedStorage = true;
            try { requestPermissions(new String[]{android.Manifest.permission.READ_EXTERNAL_STORAGE}, 8); } catch (Throwable ignored) { }
        }
        h.removeCallbacks(guestTick);
        h.postDelayed(guestTick, 60000);
        GeoService.start(this);
        silentCheck();
        live = new java.lang.ref.WeakReference<SettingsActivity>(this);
        shown = true;
        if (recheck) checkAlbum(false);
        else if (checking) updateStatus("Recargando álbumes…");
        else if (msgView.getVisibility() != View.VISIBLE || msgView.getText().toString().startsWith("\u2714")
                || msgView.getText().toString().startsWith("Recargando")) updateStatus(null);     // la lista, al día al volver
        if (msgView.getVisibility() == View.VISIBLE && msgView.getText().toString().endsWith("\u2026")) startPulse();
        final WebConfigServer srv = new WebConfigServer(this, this);
        server = srv;
        webUrl = null;
        qrInfo.setText("Configurar desde el móvil");
        new Thread(new Runnable() {
            public void run() {
                final boolean ok = srv.open();
                runOnUiThread(new Runnable() {
                    public void run() {
                        if (server != srv) { srv.close(); return; }   // ya se salió de la pantalla
                        if (ok) {
                            srv.start();
                            String ip = localIp();
                            webUrl = ip == null ? null : "http://" + ip + ":" + srv.port;
                            qrInfo.setText("Configurar desde el móvil:  " + (ip == null ? "sin red" : ip + ":" + srv.port)
                                    + "   \u00B7   PIN " + Prefs.webPin(SettingsActivity.this));
                        } else {
                            qrInfo.setText("No se pudo abrir la web de configuración");
                        }
                    }
                });
            }
        }).start();
    }

    @Override protected void onStop() {
        h.removeCallbacks(nextHero);
        webUrl = null;
        h.removeCallbacks(guestTick);
        stopPulse();
        if (server != null) { server.close(); server = null; }
        shown = false;
        super.onStop();
    }

    @Override public void onGuest(final String id) {
        h.post(new Runnable() {
            public void run() {
                if (guestDlg != null) { try { guestDlg.dismiss(); } catch (Throwable ignored) { } guestDlg = null; }
                Guest.G g = Guest.find(SettingsActivity.this, id);
                AlbumFetcher.AlbumData d = g == null ? null : Guest.data(SettingsActivity.this, g);
                updateStatus(null);
                if (g == null || d == null || d.items.isEmpty()) return;
                for (Item it : d.items) { it.album = g.title(); if (it.akey.length() == 0) it.akey = d.key; }
                Session.items = d.items;
                Session.order = "random";
                Session.manual = false;
                Session.guest = true;
                Session.guestId = g.id;
                Session.startKey = null;
                Session.lastKey = null;
                Session.music = 0;
                Session.musicUrl = null;
                startActivity(new Intent(SettingsActivity.this, PlayerActivity.class));
            }
        });
    }

    private android.app.AlertDialog guestDlg;

    private android.graphics.Bitmap qrBitmap(String url) {
        io.nayuki.qrcodegen.QrCode qr = io.nayuki.qrcodegen.QrCode.encodeText(url, io.nayuki.qrcodegen.QrCode.Ecc.MEDIUM);
        int n = qr.size, q = 3, px = 8, dim = (n + 2 * q) * px;
        int[] pix = new int[dim * dim];
        java.util.Arrays.fill(pix, Color.WHITE);
        for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) {
            if (!qr.getModule(x, y)) continue;
            for (int dy = 0; dy < px; dy++) for (int dx = 0; dx < px; dx++)
                pix[((y + q) * px + dy) * dim + (x + q) * px + dx] = 0xFF0A1424;
        }
        return android.graphics.Bitmap.createBitmap(pix, dim, dim, android.graphics.Bitmap.Config.ARGB_8888);
    }

    /** Zona del QR: lo enseña en grande, con la dirección y los pasos, para escanearlo desde el sofá. */
    private void qrDialog() {
        if (webUrl == null) {
            updateStatus("La web todavía no está lista. Prueba en unos segundos.");
            return;
        }
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.setPadding(dp(24), dp(8), dp(24), dp(8));
        ImageView qv = new ImageView(this);
        try { qv.setImageBitmap(qrBitmap(webUrl + "/?pin=" + Prefs.webPin(this))); } catch (Throwable ignored) { }
        box.addView(qv, new LinearLayout.LayoutParams(dp(210), dp(210)));
        TextView addr = text(webUrl, 20, Ui.LINK);
        addr.setTypeface(Ui.BLACK);
        addr.setPadding(0, dp(8), 0, dp(2));
        box.addView(addr);
        TextView pinv = text("PIN  " + Prefs.webPin(this), 20, Color.WHITE);
        pinv.setTypeface(Ui.BLACK);
        pinv.setPadding(0, 0, 0, dp(6));
        box.addView(pinv);
        TextView steps = text("1. En Google Fotos: álbum → Compartir → Crear enlace → copiar.\n"
                + "2. Con el móvil en la misma wifi, escanea el código (entra solo) o abre la dirección y escribe el PIN.\n"
                + "3. Pega los enlaces y elige «FotosTV» como salvapantallas.", 13, 0xFFD0DBE8);
        box.addView(steps);
        ScrollView sc = new ScrollView(this);
        sc.addView(box);
        new android.app.AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle("Configúralo desde el móvil")
            .setView(sc)
            .setPositiveButton("Cerrar", null)
            .show();
    }

    /** Botón «Invitado»: código QR de corta duración para que alguien enseñe su álbum en la tele. */
    private void guestDialog() {
        String ip = localIp();
        if (server == null || server.port == 0 || ip == null) {
            updateStatus("La web todavía no está lista. Prueba en unos segundos.");
            return;
        }
        String tok = Guest.newToken(this);
        String url = "http://" + ip + ":" + server.port + "/g/" + tok;
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.setPadding(dp(24), dp(8), dp(24), dp(8));
        TextView t1 = text("Escanea el código con el móvil y pega el enlace de tu álbum compartido de Google Fotos. "
                + "Se verá aquí 2 horas y luego desaparece solo, sin dejar rastro.", 14, 0xFFD0DBE8);
        t1.setPadding(0, 0, 0, dp(10));
        box.addView(t1);
        ImageView qv = new ImageView(this);
        try { qv.setImageBitmap(qrBitmap(url)); } catch (Throwable ignored) { }
        box.addView(qv, new LinearLayout.LayoutParams(dp(190), dp(190)));
        TextView t2 = text("El código vale 15 minutos.", 12, 0xFF9FB3C8);
        t2.setPadding(0, dp(8), 0, 0);
        box.addView(t2);
        android.app.AlertDialog.Builder b = new android.app.AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle("Invitado")
            .setView(box)
            .setPositiveButton("Cerrar", null);
        if (Guest.any(this)) {
            b.setNeutralButton("Quitar todos ahora", new android.content.DialogInterface.OnClickListener() {
                public void onClick(android.content.DialogInterface d, int w) {
                    for (Guest.G g : Guest.list(SettingsActivity.this)) Guest.remove(SettingsActivity.this, g.id);
                    Guest.revokeToken(SettingsActivity.this);
                    updateStatus(null);
                }
            });
        }
        guestDlg = b.create();
        guestDlg.setOnDismissListener(new android.content.DialogInterface.OnDismissListener() {
            public void onDismiss(android.content.DialogInterface d) { guestDlg = null; }
        });
        guestDlg.show();
    }

    private boolean guestSeen;

    private final Runnable guestTick = new Runnable() {
        public void run() {
            Guest.purgeExpired(SettingsActivity.this);
            if (guestSeen || Guest.any(SettingsActivity.this)) { guestSeen = Guest.any(SettingsActivity.this); loadHome(); }
            h.postDelayed(this, 60000);
        }
    };

    /** Desde la web del móvil se ha cambiado el nombre o el icono del perfil (o se ha importado una copia): se rehace la pantalla. */
    @Override public void onProfile() {
        h.post(new Runnable() {
            public void run() { if (extrasSig != null && !extrasSig.equals(extrasSig())) recreate(); }
        });
    }

    @Override public void onSaved() {
        h.post(new Runnable() {
            public void run() {
                updateStatus("Ajustes recibidos del móvil.");
                checkAlbum(false);
            }
        });
    }

    @Override protected void onDestroy() {
        gone = true;
        h.removeCallbacksAndMessages(null);
        exec.shutdownNow();
        super.onDestroy();
    }

    private int statusSeq;

    private void updateStatus(final String msg) {
        ++statusSeq;
        if (msg == null) {
            stopPulse();
            msgView.setVisibility(View.INVISIBLE);
            loadHome();
        } else {
            msgView.setText(msg);
            msgView.setVisibility(View.VISIBLE);
            if (msg.endsWith("\u2026")) startPulse();
            else { stopPulse(); msgView.setTextColor(Color.WHITE); }
        }
    }

    // texto "Comprobando…" con colores de la paleta del logo y parpadeo suave
    private android.animation.ValueAnimator pulse;
    private static final int[] PAL = {0xFFFFAA46, 0xFFF43F7A, 0xFF8250F5};

    private void startPulse() {
        stopPulse();
        final android.animation.ArgbEvaluator ev = new android.animation.ArgbEvaluator();
        pulse = android.animation.ValueAnimator.ofFloat(0f, 1f);
        pulse.setDuration(3000);
        pulse.setRepeatCount(android.animation.ValueAnimator.INFINITE);
        pulse.setInterpolator(new android.view.animation.LinearInterpolator());
        pulse.addUpdateListener(new android.animation.ValueAnimator.AnimatorUpdateListener() {
            public void onAnimationUpdate(android.animation.ValueAnimator a) {
                float t = (Float) a.getAnimatedValue();
                float pos = t * PAL.length;
                int i = Math.min((int) pos, PAL.length - 1);
                int c = (Integer) ev.evaluate(pos - i, PAL[i], PAL[(i + 1) % PAL.length]);
                float k = 0.5f - 0.5f * (float) Math.cos(t * Math.PI * 2 * 3);
                int alpha = (int) (255 * (0.45f + 0.55f * k));
                msgView.setTextColor((alpha << 24) | (c & 0xFFFFFF));
            }
        });
        pulse.start();
    }

    private void stopPulse() {
        if (pulse != null) { pulse.cancel(); pulse = null; }
    }

    static volatile boolean recheck;                    // se ha copiado de otra tele: comprobar los álbumes al volver aquí
    private static volatile boolean checking;           // hay una comprobación en marcha (sigue aunque la pantalla se rehaga)
    private static volatile java.lang.ref.WeakReference<SettingsActivity> live;

    /** Vuelve a leer todos los álbumes; con gps, además se busca otra vez la ubicación de las fotos que no la tenían. */
    private void checkAlbum(final boolean gps) {
        updateStatus("Recargando álbumes…");
        reload(this, gps);
    }

    static void reload(android.content.Context ctx, final boolean gps) {
        recheck = false;
        if (checking) return;
        final android.content.Context c = ctx.getApplicationContext();
        final int prof = Prefs.profile(c);
        final List<Prefs.Album> albums = Prefs.albumsAll(c);
        checking = true;
        new Thread(new Runnable() {
            public void run() {
                int ok = 0;
                String err = null;
                Prefs.forceProfile(prof);
                final int regps = gps ? MetaFetcher.forgetMissingGps(c) : 0;
                for (Prefs.Album al : albums) {
                    try {
                        Prefs.saveAlbumCache(c, al.url, AlbumFetcher.fetchAlbum(al.url));
                        ok++;
                    } catch (Exception e) {
                        err = (al.name.length() > 0 ? al.name : al.url) + ": " + e.getMessage();
                    }
                }
                final boolean good = err == null;
                final String m = albums.isEmpty() ? null
                        : good ? "\u2714 Álbumes recargados (" + ok + ")."
                            + (regps > 0 ? " Se vuelve a buscar la ubicación de " + regps + " fotos." : "")
                        : "\u2716 " + err;
                GeoService.start(c);
                new Handler(android.os.Looper.getMainLooper()).post(new Runnable() {
                    public void run() {
                        checking = false;
                        SettingsActivity a = live == null ? null : live.get();
                        if (a != null && a.shown) a.checked(m, good);
                        else if (m != null && gps) Toast.makeText(c, m, Toast.LENGTH_LONG).show();   // pedido desde Ajustes
                    }
                });
            }
        }).start();
    }

    /** Resultado de la comprobación; si ha ido bien, el aviso se quita solo a los pocos segundos. */
    private void checked(String m, boolean good) {
        updateStatus(m);
        loadHome();
        if (m == null || !good) return;
        final int seq = statusSeq;
        h.postDelayed(new Runnable() { public void run() { if (seq == statusSeq) updateStatus(null); } }, 8000);
    }

    // ------------------------------------------------------------ actualizaciones (GitHub Releases)
    private void updateFlow() {
        if (updating) return;
        updating = true;
        verInfo.setText("Buscando actualización…");
        new Thread(new Runnable() {
            public void run() {
                Updater.Info i = null;
                String err = null;
                try { i = Updater.latest(); } catch (Exception e) { err = String.valueOf(e.getMessage()); }
                final Updater.Info info = i;
                final String error = err;
                h.post(new Runnable() {
                    public void run() {
                        updating = false;
                        String cur = Updater.installed(SettingsActivity.this);
                        if (error != null) {
                            verInfo.setText("Versión " + cur + "  ·  no se pudo comprobar (" + error + ")");
                        } else if (info == null || !Updater.newer(info.version, cur)) {
                            verInfo.setText("Versión " + cur + "  ·  \u2714 es la última");
                        } else {
                            verInfo.setText("Versión " + cur + "  ·  nueva versión " + info.version + " disponible");
                            showUpdate(info.version);
                            askUpdate(info);
                        }
                    }
                });
            }
        }).start();
    }

    private void askUpdate(final Updater.Info info) {
        if (isFinishing() || isDestroyed()) return;        // se salió mientras se buscaba
        String notes = info.notes.length() > 700 ? info.notes.substring(0, 700) + "…" : info.notes;
        new android.app.AlertDialog.Builder(this)
            .setTitle("Nueva versión " + info.version)
            .setMessage(notes.length() > 0 ? notes : "Hay una versión nueva disponible.")
            .setPositiveButton("Actualizar", new android.content.DialogInterface.OnClickListener() {
                public void onClick(android.content.DialogInterface d, int w) { downloadUpdate(info); }
            })
            .setNegativeButton("Ahora no", null)
            .show();
    }

    private void downloadUpdate(final Updater.Info info) {
        if (updating) return;
        updating = true;
        verInfo.setText("Descargando la versión " + info.version + "…");
        new Thread(new Runnable() {
            public void run() {
                java.io.File f = null;
                String err = null;
                try {
                    f = Updater.download(SettingsActivity.this, info, new Updater.Progress() {
                        public void onPercent(final int p) {
                            h.post(new Runnable() {
                                public void run() { verInfo.setText("Descargando la versión " + info.version + "…  " + p + " %"); }
                            });
                        }
                    });
                } catch (Exception e) { err = String.valueOf(e.getMessage()); }
                final java.io.File apk = f;
                final String error = err;
                h.post(new Runnable() {
                    public void run() {
                        updating = false;
                        if (apk == null) {
                            verInfo.setText("No se pudo descargar (" + error + ")");
                        } else {
                            try {
                                Updater.install(SettingsActivity.this, apk);
                                verInfo.setText("Descargada. Confirma la instalación en la pantalla que se abre.");
                            } catch (Exception e) {
                                verInfo.setText("No se pudo iniciar la instalación (" + e.getMessage() + ")");
                            }
                        }
                    }
                });
            }
        }).start();
    }

    private void silentCheck() {
        new Thread(new Runnable() {
            public void run() {
                Updater.Info i = null;
                try { i = Updater.latest(); } catch (Exception ignored) { }
                final Updater.Info info = i;
                h.post(new Runnable() {
                    public void run() {
                        if (updating || info == null) return;
                        String cur = Updater.installed(SettingsActivity.this);
                        if (Updater.newer(info.version, cur))
                            showUpdate(info.version);
                    }
                });
            }
        }).start();
    }

    /** IP de la tele en la red de casa: la del cable si está conectado; si no, la de la wifi. */
    static String localIp() {
        java.util.List<String[]> cands = new java.util.ArrayList<String[]>();
        try {
            for (NetworkInterface ni : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!ni.isUp() || ni.isLoopback() || ni.isVirtual() || ni.isPointToPoint()) continue;
                for (InetAddress a : Collections.list(ni.getInetAddresses()))
                    if (a instanceof Inet4Address && a.isSiteLocalAddress()) cands.add(new String[]{ni.getName(), a.getHostAddress()});
            }
        } catch (Exception ignored) { }
        return FxLogic.bestIp(cands);
    }

    private TextView text(String s, int sp, int color) {
        TextView t = new TextView(this);
        t.setTypeface(Ui.REG);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        t.setPadding(0, dp(10), 0, dp(4));
        return t;
    }

    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
}
