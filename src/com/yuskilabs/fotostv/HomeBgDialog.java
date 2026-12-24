package com.yuskilabs.fotostv;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;

/** «Fondo de inicio»: ventana con las miniaturas de los fondos para elegir uno con la cruceta. */
final class HomeBgDialog {
    private HomeBgDialog() { }

    static void show(final Activity a, final Runnable done) {
        final List<String> keys = new ArrayList<String>(), names = new ArrayList<String>();
        keys.add("memory"); names.add("Un recuerdo");
        keys.add("photo"); names.add("Una foto tuya");
        keys.add("day"); names.add("Paisaje del día");
        for (int i = 0; i < Home.ART.length; i++) { keys.add(Home.ART[i]); names.add(Home.ART_NAMES[i]); }
        final Bitmap[] thumbs = new Bitmap[Home.ART.length];
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inSampleSize = 4;
        for (int i = 0; i < thumbs.length; i++) thumbs[i] = BitmapFactory.decodeResource(a.getResources(), Home.artRes(i), o);
        final String cur = Home.mode(a);

        final GridView g = new GridView(a);
        g.setNumColumns(4);
        g.setHorizontalSpacing(Ui.dp(a, 10));
        g.setVerticalSpacing(Ui.dp(a, 10));
        g.setPadding(Ui.dp(a, 16), Ui.dp(a, 12), Ui.dp(a, 16), Ui.dp(a, 12));
        g.setClipToPadding(false);
        g.setDrawSelectorOnTop(true);
        GradientDrawable sel = new GradientDrawable();
        sel.setColor(0x00000000);
        sel.setCornerRadius(Ui.dp(a, 12));
        sel.setStroke(Ui.dp(a, 3), Color.WHITE);
        g.setSelector(sel);
        g.setAdapter(new BaseAdapter() {
            public int getCount() { return keys.size(); }
            public Object getItem(int i) { return keys.get(i); }
            public long getItemId(int i) { return i; }
            public View getView(int i, View cv, ViewGroup parent) {
                FrameLayout f = new FrameLayout(a);
                f.setLayoutParams(new android.widget.AbsListView.LayoutParams(-1, Ui.dp(a, 92)));
                Ui.round(f, 12);
                ImageView im = new ImageView(a);
                im.setScaleType(ImageView.ScaleType.CENTER_CROP);
                f.addView(im, new FrameLayout.LayoutParams(-1, -1));
                if (i >= 3) im.setImageBitmap(thumbs[i - 3]);
                else {
                    f.setBackground(Ui.brand(a, 0));
                    im.setImageResource(i == 0 ? R.drawable.ic_heart : i == 1 ? R.drawable.ic_photo : R.drawable.ic_date_range);
                    im.setScaleType(ImageView.ScaleType.FIT_CENTER);
                    im.setPadding(0, Ui.dp(a, 18), 0, Ui.dp(a, 36));
                }
                TextView t = new TextView(a);
                t.setTypeface(Ui.BLACK);
                t.setTextColor(Color.WHITE);
                t.setTextSize(13);
                t.setSingleLine(true);
                t.setGravity(Gravity.CENTER_VERTICAL);
                t.setPadding(Ui.dp(a, 10), 0, Ui.dp(a, 6), 0);
                t.setText((keys.get(i).equals(cur) ? "\u2714 " : "") + names.get(i));
                t.setBackgroundColor(0x99080A18);
                f.addView(t, new FrameLayout.LayoutParams(-1, Ui.dp(a, 28), Gravity.BOTTOM));
                return f;
            }
        });
        final AlertDialog d = new AlertDialog.Builder(a, AlertDialog.THEME_DEVICE_DEFAULT_DARK)
            .setTitle("Fondo de inicio").setView(g).create();
        g.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            public void onItemClick(AdapterView<?> p, View v, int i, long id) {
                String k = keys.get(i);
                if ("photo".equals(k)) {
                    if (Extras.str(a, Extras.HOME_PHOTO, "").length() == 0) {
                        Toast.makeText(a, "Elige antes la foto: entra en un álbum, mantén OK sobre ella y pulsa «Fondo de inicio».", Toast.LENGTH_LONG).show();
                        return;
                    }
                    Toast.makeText(a, "Para cambiar de foto: mantén OK sobre otra en un álbum y pulsa «Fondo de inicio».", Toast.LENGTH_LONG).show();
                }
                Prefs.sp(a).edit().putString(Extras.HOME_BG, k).commit();
                d.dismiss();
                done.run();
            }
        });
        d.show();
        try {
            android.view.WindowManager.LayoutParams wp = new android.view.WindowManager.LayoutParams();
            wp.copyFrom(d.getWindow().getAttributes());
            wp.width = Math.min(Ui.dp(a, 720), a.getResources().getDisplayMetrics().widthPixels - Ui.dp(a, 32));
            d.getWindow().setAttributes(wp);
        } catch (Throwable ignored) { }
        g.requestFocus();
        g.setSelection(Math.max(0, keys.indexOf(cur)));
    }
}
