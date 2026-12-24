package com.confirmaiboy.app;

import android.content.Context;
import android.content.SharedPreferences;

/** Guarda o localizador pendente que a acessibilidade vai preencher no iFood. */
public final class Prefs {
    private static final String NAME = "confirmaiboy";
    private static final String KEY_LOCATOR = "pending_locator";
    private static final String KEY_LOCATOR_AT = "pending_locator_at";

    private Prefs() {}

    private static SharedPreferences sp(Context c) {
        return c.getSharedPreferences(NAME, Context.MODE_PRIVATE);
    }

    public static void setPendingLocator(Context c, String locator) {
        if (locator == null) return;
        String digits = locator.replaceAll("\\D", "");
        if (digits.length() != 8) return;
        sp(c).edit()
                .putString(KEY_LOCATOR, digits)
                .putLong(KEY_LOCATOR_AT, System.currentTimeMillis())
                .apply();
    }

    /** Retorna o localizador pendente se tiver menos de 2 horas, senão null. */
    public static String getPendingLocator(Context c) {
        SharedPreferences s = sp(c);
        String v = s.getString(KEY_LOCATOR, null);
        if (v == null || v.length() != 8) return null;
        long at = s.getLong(KEY_LOCATOR_AT, 0);
        if (System.currentTimeMillis() - at > 2L * 60 * 60 * 1000) {
            clearPendingLocator(c);
            return null;
        }
        return v;
    }

    private static final String KEY_DEST_LAT = "dest_lat";
    private static final String KEY_DEST_LON = "dest_lon";
    private static final String KEY_DEST_LOCATOR = "dest_locator";
    private static final String KEY_DEST_AT = "dest_at";

    public static void setDestination(Context c, double lat, double lon, String locator) {
        sp(c).edit()
                .putLong(KEY_DEST_LAT, Double.doubleToRawLongBits(lat))
                .putLong(KEY_DEST_LON, Double.doubleToRawLongBits(lon))
                .putString(KEY_DEST_LOCATOR, locator)
                .putLong(KEY_DEST_AT, System.currentTimeMillis())
                .apply();
    }

    public static boolean hasDestination(Context c) {
        long at = sp(c).getLong(KEY_DEST_AT, 0);
        return at > 0 && System.currentTimeMillis() - at < 2L * 60 * 60 * 1000;
    }

    public static void clearDestination(Context c) {
        sp(c).edit().remove(KEY_DEST_LAT).remove(KEY_DEST_LON)
                .remove(KEY_DEST_LOCATOR).remove(KEY_DEST_AT).apply();
    }

    public static void clearPendingLocator(Context c) {
        sp(c).edit().remove(KEY_LOCATOR).remove(KEY_LOCATOR_AT).apply();
    }
}
