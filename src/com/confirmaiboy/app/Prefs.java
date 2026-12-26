package com.confirmaiboy.app;

import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.provider.Settings;
import android.text.TextUtils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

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
        boolean same = digits.equals(sp(c).getString(KEY_AWAIT_LOCATOR, null));
        SharedPreferences.Editor e = sp(c).edit()
                .putString(KEY_LOCATOR, digits)
                .putLong(KEY_LOCATOR_AT, System.currentTimeMillis())
                // Também passa a aguardar a conclusão da confirmação:
                // a acessibilidade só reconhece sucesso depois de ver a
                // tela do código do cliente (nunca lê os 4 dígitos).
                .putString(KEY_AWAIT_LOCATOR, digits)
                .putLong(KEY_AWAIT_AT, System.currentTimeMillis());
        if (!same) e.putBoolean(KEY_AWAIT_SAW_CODE, false);
        e.apply();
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

    private static final String KEY_AWAIT_LOCATOR = "awaiting_locator";
    private static final String KEY_AWAIT_AT = "awaiting_at";
    private static final String KEY_AWAIT_SAW_CODE = "awaiting_saw_code";

    /** Localizador aguardando conclusão no iFood (vale por 30 min). */
    public static String getAwaitingLocator(Context c) {
        SharedPreferences s = sp(c);
        String v = s.getString(KEY_AWAIT_LOCATOR, null);
        if (v == null || v.length() != 8) return null;
        if (System.currentTimeMillis() - s.getLong(KEY_AWAIT_AT, 0) > 30L * 60 * 1000) {
            clearAwaiting(c);
            return null;
        }
        return v;
    }

    public static void markAwaitingSawCodeScreen(Context c) {
        sp(c).edit().putBoolean(KEY_AWAIT_SAW_CODE, true).apply();
    }

    public static boolean awaitingSawCodeScreen(Context c) {
        return sp(c).getBoolean(KEY_AWAIT_SAW_CODE, false);
    }

    public static void clearAwaiting(Context c) {
        sp(c).edit().remove(KEY_AWAIT_LOCATOR).remove(KEY_AWAIT_AT)
                .remove(KEY_AWAIT_SAW_CODE).apply();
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

    private static final String KEY_LENS_WIDE = "lens_wide";

    /** Lente escolhida na câmera: TRUE=0,6x, FALSE=1x, null=nunca escolheu (padrão 1x). */
    public static Boolean getLensWide(Context c) {
        SharedPreferences s = sp(c);
        if (!s.contains(KEY_LENS_WIDE)) return null;
        return s.getBoolean(KEY_LENS_WIDE, false);
    }

    public static void setLensWide(Context c, boolean wide) {
        sp(c).edit().putBoolean(KEY_LENS_WIDE, wide).apply();
    }

    private static final String KEY_LENS_MODE = "lens_mode";

    /** Modo de lente: 0=0,6x, 1=1x, 2=2x. Padrão 1x. */
    public static int getLensMode(Context c) {
        SharedPreferences s = sp(c);
        if (s.contains(KEY_LENS_MODE)) return s.getInt(KEY_LENS_MODE, 1);
        Boolean wide = getLensWide(c);
        return wide != null && wide ? 0 : 1;
    }

    public static void setLensMode(Context c, int mode) {
        sp(c).edit().putInt(KEY_LENS_MODE, mode)
                .putBoolean(KEY_LENS_WIDE, mode == 0).apply();
    }

    public static void clearPendingLocator(Context c) {
        sp(c).edit().remove(KEY_LOCATOR).remove(KEY_LOCATOR_AT).apply();
    }

    /** Há quantos ms o localizador pendente foi guardado (-1 se nenhum). */
    public static long pendingLocatorAgeMs(Context c) {
        long at = sp(c).getLong(KEY_LOCATOR_AT, 0);
        return at > 0 ? System.currentTimeMillis() - at : -1;
    }

    /** A automação (serviço de acessibilidade) está ativada no Android? */
    public static boolean isAutomationEnabled(Context c) {
        String enabled = Settings.Secure.getString(
                c.getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        if (TextUtils.isEmpty(enabled)) return false;
        ComponentName me = new ComponentName(c, LocatorAccessibilityService.class);
        for (String part : enabled.split(":")) {
            ComponentName cn = ComponentName.unflattenFromString(part);
            if (cn != null && cn.equals(me)) return true;
        }
        return false;
    }

    private static final String KEY_WHATS_RETURN = "whats_return_target";
    private static final String KEY_WHATS_RETURN_AT = "whats_return_at";

    /** O boy abriu o WhatsApp com mensagem pronta e esta tela ficou
     *  aguardando ("arrival", "simulation" ou "main"). Só vale por
     *  3 minutos: é a janela para ele tocar em enviar e a automação
     *  trazer o app de volta sozinho — mas só depois de conferir
     *  que o campo de mensagem esvaziou (1.19). Nenhum conteúdo da
     *  conversa é guardado ou registrado; só vazio/não-vazio. */
    public static void setWhatsAppReturn(Context c, String target) {
        sp(c).edit().putString(KEY_WHATS_RETURN, target)
                .putLong(KEY_WHATS_RETURN_AT, System.currentTimeMillis())
                .apply();
    }

    public static String getWhatsAppReturn(Context c) {
        SharedPreferences s = sp(c);
        String v = s.getString(KEY_WHATS_RETURN, null);
        if (v == null) return null;
        if (System.currentTimeMillis() - s.getLong(KEY_WHATS_RETURN_AT, 0)
                > 3L * 60 * 1000) {
            clearWhatsAppReturn(c);
            return null;
        }
        return v;
    }

    public static void clearWhatsAppReturn(Context c) {
        sp(c).edit().remove(KEY_WHATS_RETURN)
                .remove(KEY_WHATS_RETURN_AT).apply();
    }

    private static final String KEY_AUTO_LOG = "automation_log";

    /** Registro curto do que a automação fez (sem dígitos do localizador). */
    public static void addAutoLog(Context c, String msg) {
        String time = new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date());
        String old = sp(c).getString(KEY_AUTO_LOG, "");
        String[] lines = (old + "\n" + time + " " + msg).trim().split("\n");
        StringBuilder sb = new StringBuilder();
        for (int i = Math.max(0, lines.length - 15); i < lines.length; i++) {
            if (sb.length() > 0) sb.append('\n');
            sb.append(lines[i]);
        }
        sp(c).edit().putString(KEY_AUTO_LOG, sb.toString()).apply();
    }

    public static String getAutoLog(Context c) {
        return sp(c).getString(KEY_AUTO_LOG, "");
    }
}
