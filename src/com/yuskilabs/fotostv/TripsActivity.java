package com.yuskilabs.fotostv;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** «Viajes»: las fotos hechas lejos de casa, agrupadas solas por fechas seguidas, con su lugar. */
public class TripsActivity extends SettingsBase {
    static final long GAP_MS = 30L * 60 * 60 * 1000;    // más de 30 horas sin fotos: otra salida
    static final int MIN_PHOTOS = 15;

    private final Handler h = new Handler(Looper.getMainLooper());
    private final List<String[]> shown = new ArrayList<String[]>();
    private final List<FxLogic.Trip> trips = new ArrayList<FxLogic.Trip>();
    private static final int[] KMS = {15, 30, 50, 100};
    private ListView list;
    private TextView info;
    private Button homeBtn, kmBtn;
    private final List<String[]> towns = new ArrayList<String[]>();   // {localidad, número de fotos}, de más a menos
    private int seq;
    private volatile boolean destroyed;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = screen("Viajes", "Fotos hechas lejos de casa, agrupadas solas por fechas, con el sitio donde se hicieron la mayoría.", R.drawable.ic_flight);
        homeBtn = btn("Casa: buscando…", R.drawable.ic_home, new View.OnClickListener() {
            public void onClick(View v) { pickHome(); }
        });
        kmBtn = btn(kmLabel(), R.drawable.ic_map, new View.OnClickListener() {
            public void onClick(View v) {
                int cur = km(), nx = KMS[0];
                for (int i = 0; i < KMS.length; i++) if (KMS[i] > cur) { nx = KMS[i]; break; }
                Prefs.sp(TripsActivity.this).edit().putInt(Extras.TRIP_KM, nx).commit();
                kmBtn.setText(kmLabel());
                load(false);
            }
        });
        root.addView(row(homeBtn, kmBtn));
        info = text("Agrupando tus fotos…", 13, 0xFF9FB3C8);
        info.setPadding(0, 0, 0, dp(8));
        root.addView(info);
        list = rowList(shown);
        root.addView(list, new LinearLayout.LayoutParams(-1, 0, 1f));
        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> p, View v, int pos, long id) {
                if (pos < 0 || pos >= trips.size()) return;
                FxLogic.Trip t = trips.get(pos);
                List<Item> l = new ArrayList<Item>(t.items);
                java.util.Collections.reverse(l);           // las más recientes primero, como en los álbumes
                openMosaic(t.title + " · " + range(t), l, null);
            }
        });
        load(true);
    }

    private int km() { int k = Extras.num(this, Extras.TRIP_KM); return k > 0 ? k : 30; }

    private String kmLabel() { return "A más de: " + km() + " km de casa"; }

    /** Busca la casa y agrupa las fotos en segundo plano. Con «focus», al acabar el mando pasa a la lista. */
    private void load(final boolean focus) {
        final int me = ++seq;
        info.setText("Agrupando tus fotos…");
        new Thread(new Runnable() {
            public void run() {
                final android.content.Context c = TripsActivity.this;
                List<Item> all = Search.allVisible(c);
                Map<String, String> places = Search.places(c);
                Map<String, double[]> pos;
                try { pos = GeoIndex.get(c).posMap(); } catch (Throwable t) { pos = new HashMap<String, double[]>(); }
                final List<String[]> tw = townList(all, places);
                String want = Extras.str(c, Extras.TRIP_HOME, "");
                double[] home = want.length() > 0 ? center(all, places, pos, want) : null;
                final boolean auto = home == null;
                if (auto) home = FxLogic.homeOf(all, pos);
                final String name = home == null ? "" : auto ? nearest(all, places, pos, home) : want;
                final boolean known = home != null;
                final List<FxLogic.Trip> res = known ? FxLogic.awayTrips(all, pos, places, home, km(), GAP_MS, MIN_PHOTOS)
                        : FxLogic.trips(all, places, GAP_MS, MIN_PHOTOS);
                h.post(new Runnable() {
                    public void run() {
                        if (destroyed || me != seq) return;
                        towns.clear();
                        towns.addAll(tw);
                        homeBtn.setText("Casa: " + (known ? (name.length() > 0 ? name : "zona sin nombre") + (auto ? " (automática)" : "") : "elegir"));
                        trips.clear();
                        trips.addAll(res);
                        shown.clear();
                        for (FxLogic.Trip t : trips) shown.add(new String[]{t.title, range(t) + "  \u00B7  " + t.items.size() + " fotos"});
                        ((BaseAdapter) list.getAdapter()).notifyDataSetChanged();
                        String n = trips.isEmpty() ? "No encuentro ningún viaje de al menos " + MIN_PHOTOS + " fotos."
                                : trips.size() + (trips.size() == 1 ? " viaje encontrado." : " viajes encontrados.");
                        info.setText(known ? n + " Las fotos sin ubicación solo entran si están entre otras del mismo viaje."
                                : "Aún no sé dónde está tu casa, así que salen también las fotos de cerca. Elígela en «Casa».");
                        if (focus) { if (trips.isEmpty()) homeBtn.requestFocus(); else list.requestFocus(); }
                    }
                });
            }
        }, "trips").start();
    }

    private static List<String[]> townList(List<Item> all, Map<String, String> places) {
        final HashMap<String, Integer> n = new HashMap<String, Integer>();
        for (Item it : all) {
            String p = places.get(it.key());
            if (p == null || p.length() == 0 || "Sin nombre".equals(p)) continue;
            Integer o = n.get(p);
            n.put(p, o == null ? 1 : o + 1);
        }
        List<String[]> l = new ArrayList<String[]>();
        for (Map.Entry<String, Integer> e : n.entrySet()) l.add(new String[]{e.getKey(), String.valueOf(e.getValue())});
        java.util.Collections.sort(l, new java.util.Comparator<String[]>() {
            public int compare(String[] a, String[] b) { int d = Integer.parseInt(b[1]) - Integer.parseInt(a[1]); return d != 0 ? d : a[0].compareTo(b[0]); }
        });
        return l;
    }

    /** Punto medio de las fotos de esa localidad (null si no hay ninguna con ubicación). */
    private static double[] center(List<Item> all, Map<String, String> places, Map<String, double[]> pos, String town) {
        double a = 0, b = 0;
        int n = 0;
        for (Item it : all) {
            double[] p = town.equals(places.get(it.key())) ? pos.get(it.key()) : null;
            if (p != null) { a += p[0]; b += p[1]; n++; }
        }
        return n == 0 ? null : new double[]{a / n, b / n};
    }

    /** Localidad que más se repite a menos de 5 km de ese punto. */
    private static String nearest(List<Item> all, Map<String, String> places, Map<String, double[]> pos, double[] at) {
        List<Item> near = new ArrayList<Item>();
        for (Item it : all) { double[] p = pos.get(it.key()); if (p != null && FxLogic.km(at, p) < 5) near.add(it); }
        List<String[]> l = townList(near, places);
        return l.isEmpty() ? "" : l.get(0)[0];
    }

    private void pickHome() {
        if (towns.isEmpty()) {
            android.widget.Toast.makeText(this, "Aún no hay lugares: la app los va averiguando en segundo plano.", android.widget.Toast.LENGTH_LONG).show();
            return;
        }
        final List<String[]> l = new ArrayList<String[]>(towns);
        String[] labels = new String[l.size() + 1];
        labels[0] = "Automática (según tus fotos)";
        for (int i = 0; i < l.size(); i++) labels[i + 1] = l.get(i)[0] + "  \u00B7  " + l.get(i)[1] + " fotos";
        Dialogs.edgeKeys(new android.app.AlertDialog.Builder(this, android.app.AlertDialog.THEME_DEVICE_DEFAULT_DARK)
            .setTitle("¿Dónde está tu casa?")
            .setItems(labels, new android.content.DialogInterface.OnClickListener() {
                public void onClick(android.content.DialogInterface d, int w) {
                    Prefs.sp(TripsActivity.this).edit().putString(Extras.TRIP_HOME, w == 0 ? "" : l.get(w - 1)[0]).commit();
                    load(false);
                }
            })
            .setNegativeButton("Cancelar", null)
            .show());
    }

    /** «12–18 ago 2026», «28 dic 2025 – 3 ene 2026» o «5 jun 2026». */
    static String range(FxLogic.Trip t) {
        Calendar a = Calendar.getInstance(), b = Calendar.getInstance();
        a.setTimeInMillis(t.start);
        b.setTimeInMillis(t.end);
        SimpleDateFormat full = new SimpleDateFormat("d MMM yyyy", MetaFetcher.ES);
        if (a.get(Calendar.YEAR) == b.get(Calendar.YEAR) && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR))
            return full.format(new Date(t.start));
        if (a.get(Calendar.YEAR) == b.get(Calendar.YEAR) && a.get(Calendar.MONTH) == b.get(Calendar.MONTH))
            return a.get(Calendar.DAY_OF_MONTH) + "–" + full.format(new Date(t.end));
        if (a.get(Calendar.YEAR) == b.get(Calendar.YEAR))
            return new SimpleDateFormat("d MMM", MetaFetcher.ES).format(new Date(t.start)) + " – " + full.format(new Date(t.end));
        return full.format(new Date(t.start)) + " – " + full.format(new Date(t.end));
    }

    @Override protected void onDestroy() {
        destroyed = true;
        h.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
