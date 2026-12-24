package com.yuskilabs.fotostv;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.provider.Settings;

/** «Inicio automático»: tiempos, permiso del servicio y ayuda para darlo. */
final class IdleSetup {
    private IdleSetup() { }

    private static final int[] OPTS = {0, 1, 2, 5, 10, 15, 30};

    static String label(Context c) {
        int m = Prefs.idleMin(c);
        return "Inicio automático: " + (m == 0 ? "no" : m + " min");
    }

    static boolean serviceOn(Context c) {
        try {
            String s = Settings.Secure.getString(c.getContentResolver(), "enabled_accessibility_services");
            return s != null && s.contains(c.getPackageName() + "/");
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * Android desactiva el servicio al actualizar la app. Si se concedió una vez el permiso por ADB
     * (WRITE_SECURE_SETTINGS), la propia app lo vuelve a activar.
     */
    static boolean reenable(Context c) {
        try {
            if (c.checkCallingOrSelfPermission("android.permission.WRITE_SECURE_SETTINGS")
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) return false;
            String me = c.getPackageName() + "/" + c.getPackageName() + ".IdleService";
            String cur = Settings.Secure.getString(c.getContentResolver(), "enabled_accessibility_services");
            if (cur != null && cur.contains(me)) return true;
            String now = cur == null || cur.length() == 0 ? me : cur + ":" + me;
            Settings.Secure.putString(c.getContentResolver(), "enabled_accessibility_services", now);
            Settings.Secure.putInt(c.getContentResolver(), "accessibility_enabled", 1);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    /** Pasa al tiempo siguiente; si falta el permiso, explica cómo darlo. */
    static void cycle(Activity a) {
        int cur = Prefs.idleMin(a), next = OPTS[0];
        for (int i = 0; i < OPTS.length; i++) if (OPTS[i] == cur) next = OPTS[(i + 1) % OPTS.length];
        Prefs.sp(a).edit().putInt("idleMin", next).commit();
        if (next > 0 && !serviceOn(a) && !reenable(a)) help(a);
    }

    /** Pasos para dar el permiso una sola vez (no se puede hacer desde la propia app). */
    private static void help(final Activity a) {
        String ip = SettingsActivity.localIp();
        String msg = "Para que arranque solo hace falta dar un permiso una vez, desde un ordenador:\n\n"
            + "1. En la tele: Ajustes \u2192 Mi Fire TV (o Preferencias del dispositivo) \u2192 Opciones de desarrollador \u2192 activar «Depuración ADB».\n\n"
            + "2. En el ordenador, con ADB instalado, escribe:\n"
            + "   adb connect " + (ip != null ? ip : "IP-DE-LA-TELE") + ":5555\n\n"
            + "3. Después:\n"
            + "   adb shell pm grant " + a.getPackageName() + " android.permission.WRITE_SECURE_SETTINGS\n\n"
            + "4. Vuelve a abrir FotosTV y pulsa otra vez «Inicio automático». Ya no hace falta repetirlo.\n\n"
            + "Si ya tienes el permiso dado, activa el servicio a mano en Accesibilidad.";
        new android.app.AlertDialog.Builder(a, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setTitle("Falta un permiso")
            .setMessage(msg)
            .setPositiveButton("Abrir Accesibilidad", new android.content.DialogInterface.OnClickListener() {
                public void onClick(android.content.DialogInterface d, int w) {
                    try { a.startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)); } catch (Throwable ignored) { }
                }
            })
            .setNegativeButton("Cerrar", null)
            .show();
    }
}
