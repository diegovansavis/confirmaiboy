package com.confirmaiboy.app;

import android.Manifest;
import android.app.Activity;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Primeiros passos: mostra, um por vez, tudo que precisa estar ligado
 * para o app funcionar perfeitamente. Cada item fica com ✅ verde quando
 * o Android confirma que está liberado; ao voltar das Configurações a
 * tela confere de novo sozinha (onResume).
 */
public class TutorialActivity extends Activity {
    private static final String PREFS = "confirmaiboy";
    private static final String KEY_SEEN_VERSION = "tutorial_seen_version";
    private static final String KEY_AWAITING_AUTOMATION = "tutorial_awaiting_automation";
    private static final String KEY_AWAITING_RESTRICTED = "tutorial_awaiting_restricted";
    private static final String KEY_RESTRICTED_CONFIRMED = "tutorial_restricted_confirmed";
    private static final int REQ_PERMISSION = 4101;

    private LinearLayout itemsBox;
    private TextView progress;
    private TextView instruction;
    private Button continueButton;

    /** Deve aparecer nesta abertura? Só se falta algo e esta versão ainda não mostrou. */
    static boolean shouldShow(Context c) {
        SharedPreferences sp = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        if (sp.getLong(KEY_SEEN_VERSION, 0) >= Config.installedVersionCode(c)) return false;
        return !allReady(c);
    }

    static void markSeen(Context c) {
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putLong(KEY_SEEN_VERSION, Config.installedVersionCode(c)).apply();
    }

    static void markAwaitingAutomation(Context c) {
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putBoolean(KEY_AWAITING_AUTOMATION, true).apply();
    }

    static boolean consumeAwaitingAutomation(Context c) {
        SharedPreferences sp = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        boolean waiting = sp.getBoolean(KEY_AWAITING_AUTOMATION, false);
        if (waiting) sp.edit().putBoolean(KEY_AWAITING_AUTOMATION, false).apply();
        return waiting;
    }

    private void setAwaitingRestricted(boolean waiting) {
        getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putBoolean(KEY_AWAITING_RESTRICTED, waiting).apply();
    }

    private boolean awaitingRestricted() {
        return getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getBoolean(KEY_AWAITING_RESTRICTED, false);
    }

    private boolean restrictedConfirmed() {
        return getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getBoolean(KEY_RESTRICTED_CONFIRMED, false);
    }

    private void setRestrictedConfirmed(boolean confirmed) {
        getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putBoolean(KEY_RESTRICTED_CONFIRMED, confirmed).apply();
    }

    private static String manufacturer() {
        return Build.MANUFACTURER == null ? "" : Build.MANUFACTURER.toLowerCase();
    }

    private static String restrictedPath() {
        String m = manufacturer();
        if (m.contains("xiaomi") || m.contains("redmi") || m.contains("poco"))
            return "Configurações → Apps → Gerenciar apps → ConfirmAí, Boy! → ⋮ → Permitir configurações restritas";
        if (m.contains("samsung"))
            return "Configurações → Apps → ConfirmAí, Boy! → ⋮ → Permitir configurações restritas";
        if (m.contains("motorola") || m.contains("lenovo"))
            return "Configurações → Apps → Ver todos os apps → ConfirmAí, Boy! → ⋮ → Permitir configurações restritas";
        return "Configurações → Apps → ConfirmAí, Boy! → ⋮ → Permitir configurações restritas";
    }

    private static String accessibilityPath() {
        String m = manufacturer();
        if (m.contains("xiaomi") || m.contains("redmi") || m.contains("poco"))
            return "Acessibilidade → Apps baixados → ConfirmAí, Boy!";
        if (m.contains("samsung"))
            return "Acessibilidade → Apps instalados → ConfirmAí, Boy!";
        if (m.contains("motorola") || m.contains("lenovo"))
            return "Acessibilidade → Apps instalados → ConfirmAí, Boy!";
        return "Acessibilidade → Apps baixados/instalados → ConfirmAí, Boy!";
    }

    private static boolean granted(Context c, String permission) {
        return c.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED;
    }

    private static boolean notificationsReady(Context c) {
        NotificationManager nm = (NotificationManager)
                c.getSystemService(Context.NOTIFICATION_SERVICE);
        boolean enabled = nm != null && nm.areNotificationsEnabled();
        if (Build.VERSION.SDK_INT >= 33) {
            return enabled && granted(c, Manifest.permission.POST_NOTIFICATIONS);
        }
        return enabled;
    }

    private static boolean allReady(Context c) {
        return notificationsReady(c)
                && granted(c, Manifest.permission.CAMERA)
                && granted(c, Manifest.permission.ACCESS_FINE_LOCATION)
                && Prefs.isAutomationEnabled(c)
                && Battery.isUnrestricted(c);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(24), dp(20), dp(24));
        root.setBackgroundColor(0xFF08080A);

        TextView title = new TextView(this);
        title.setText("Deixe o app pronto");
        title.setTextColor(0xFFFFC400);
        title.setTextSize(30);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Um item por vez. Toque em Ligar.");
        subtitle.setTextColor(0xFFD8D8D2);
        subtitle.setTextSize(17);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, dp(6), 0, dp(4));
        root.addView(subtitle);

        progress = new TextView(this);
        progress.setTextColor(0xFF9A9A92);
        progress.setTextSize(15);
        progress.setGravity(Gravity.CENTER);
        progress.setPadding(0, 0, 0, dp(14));
        root.addView(progress);

        instruction = new TextView(this);
        instruction.setTextColor(0xFFFFC400);
        instruction.setTextSize(16);
        instruction.setTypeface(Typeface.DEFAULT_BOLD);
        instruction.setGravity(Gravity.CENTER);
        instruction.setPadding(dp(8), 0, dp(8), dp(12));
        instruction.setVisibility(View.GONE);
        root.addView(instruction);

        itemsBox = new LinearLayout(this);
        itemsBox.setOrientation(LinearLayout.VERTICAL);
        root.addView(itemsBox);

        continueButton = new Button(this);
        styleButton(continueButton, true);
        continueButton.setOnClickListener(v -> {
            consumeAwaitingAutomation(this);
            setAwaitingRestricted(false);
            markSeen(this);
            finish();
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(16), 0, 0);
        continueButton.setLayoutParams(lp);
        root.addView(continueButton);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFF08080A);
        scroll.addView(root);
        setContentView(scroll);
    }

    @Override
    protected void onResume() {
        super.onResume();
        rebuild();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                           int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        rebuild();
    }

    private void rebuild() {
        if (itemsBox == null) return;
        itemsBox.removeAllViews();

        boolean notifications = notificationsReady(this);
        boolean camera = granted(this, Manifest.permission.CAMERA);
        boolean location = granted(this, Manifest.permission.ACCESS_FINE_LOCATION);
        boolean automation = Prefs.isAutomationEnabled(this);
        boolean needsRestrictedStep = Build.VERSION.SDK_INT >= 33;
        boolean released = !needsRestrictedStep || automation || restrictedConfirmed();
        boolean battery = Battery.isUnrestricted(this);

        boolean[] readyItems = needsRestrictedStep
                ? new boolean[]{notifications, camera, location, released, automation, battery}
                : new boolean[]{notifications, camera, location, automation, battery};
        int next = -1;
        for (int i = 0; i < readyItems.length; i++) {
            if (!readyItems[i]) { next = i; break; }
        }
        addItem(notifications, next == 0, "🔔 Notificações",
                "Para a chamada de chegada tocar.", v -> askNotifications());
        addItem(camera, next == 1, "📷 Câmera",
                "Para escanear as comandas.", v ->
                        requestPermissions(new String[]{Manifest.permission.CAMERA},
                                REQ_PERMISSION));
        addItem(location, next == 2, "📍 Localização",
                "Para km, rota e aviso ao chegar.", v ->
                        requestPermissions(
                                new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                                REQ_PERMISSION));
        if (needsRestrictedStep) {
            boolean confirmRelease = awaitingRestricted() && !released;
            addItem(released, next == 3, "🔓 Liberar o aplicativo",
                    confirmRelease ? "Voltou? Toque em Já liberei."
                            : restrictedPath() + ".",
                    v -> {
                        if (awaitingRestricted() && !restrictedConfirmed()) {
                            setRestrictedConfirmed(true);
                            setAwaitingRestricted(false);
                            rebuild();
                        } else {
                            openRestrictedSettings();
                        }
                    }, true, confirmRelease ? "Já liberei" : null);
        }
        addItem(automation, next == (needsRestrictedStep ? 4 : 3), "⚡ Preencher localizador",
                released ? "Para abrir o iFood já preenchido."
                        : "Libere o aplicativo primeiro.",
                v -> openAutomation(), released);
        addItem(battery, next == (needsRestrictedStep ? 5 : 4), "🔋 Bateria sem restrição",
                "Para o Android não fechar o acompanhamento.", v ->
                        Battery.requestUnrestricted(this));

        if (automation) {
            consumeAwaitingAutomation(this);
            setAwaitingRestricted(false);
            instruction.setVisibility(View.GONE);
        } else if (awaitingRestricted() && !released) {
            instruction.setText("Liberou lá? Toque em Já liberei. Caminho: "
                    + restrictedPath() + ".");
            instruction.setVisibility(View.VISIBLE);
        } else {
            instruction.setVisibility(View.GONE);
        }

        int total = needsRestrictedStep ? 6 : 5;
        int ready = (notifications ? 1 : 0) + (camera ? 1 : 0) + (location ? 1 : 0)
                + (needsRestrictedStep && released ? 1 : 0)
                + (automation ? 1 : 0) + (battery ? 1 : 0);
        progress.setText(ready + " de " + total + " prontos");
        continueButton.setText(ready == total ? "✅ Começar" : "Continuar mesmo assim");
        if (ready == total) markSeen(this);
    }

    /** LIGAR de Liberar o aplicativo: direto às informações do app. */
    private void openRestrictedSettings() {
        setAwaitingRestricted(true);
        instruction.setText("Na tela que abrir: ⋮ → Permitir "
                + "configurações restritas → Permitir. Depois volte e toque em Já liberei.");
        instruction.setVisibility(View.VISIBLE);
        Toast.makeText(this,
                "Agora: ⋮ > Permitir configurações restritas. Depois volte.",
                Toast.LENGTH_LONG).show();
        if (!AccessibilitySettingsOpener.openAppInfo(this)) {
            Toast.makeText(this,
                    "Abra " + restrictedPath() + ".",
                    Toast.LENGTH_LONG).show();
        }
    }

    /** LIGAR do localizador: só depois de liberar; direto à chave. */
    private void openAutomation() {
        if (Build.VERSION.SDK_INT >= 33 && "blocked".equals(
                AccessibilitySettingsOpener.restrictedSettingsState(this))) {
            setRestrictedConfirmed(false);
            openRestrictedSettings();
            return;
        }
        openAccessibilitySettings();
    }

    private void openAccessibilitySettings() {
        markAwaitingAutomation(this);
        if (AccessibilitySettingsOpener.openServiceDetails(this)) return;
        Toast.makeText(this,
                "Role até Apps baixados > ConfirmAí, Boy! e ligue a chave. "
                        + "Não é o Menu de acessibilidade.",
                Toast.LENGTH_LONG).show();
        if (!AccessibilitySettingsOpener.openGeneralList(this)) {
            Toast.makeText(this,
                    "Abra Configurações > " + accessibilityPath() + ".",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void askNotifications() {
        if (Build.VERSION.SDK_INT >= 33
                && !granted(this, Manifest.permission.POST_NOTIFICATIONS)) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},
                    REQ_PERMISSION);
            return;
        }
        try {
            Intent i = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName());
            startActivity(i);
        } catch (Exception e) {
            try {
                startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:" + getPackageName())));
            } catch (Exception e2) {
                Toast.makeText(this,
                        "Abra Configurações > Apps > ConfirmAí, Boy! > Notificações.",
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    private void addItem(boolean ready, boolean next, String label, String hint,
                         View.OnClickListener action) {
        addItem(ready, next, label, hint, action, true);
    }

    private void addItem(boolean ready, boolean next, String label, String hint,
                         View.OnClickListener action, boolean enabled) {
        addItem(ready, next, label, hint, action, enabled, null);
    }

    private void addItem(boolean ready, boolean next, String label, String hint,
                         View.OnClickListener action, boolean enabled,
                         String buttonLabel) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(16), dp(14), dp(14), dp(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF17171C);
        bg.setCornerRadius(dp(18));
        bg.setStroke(dp(next ? 2.2f : 1.2f),
                ready ? 0xFF2E7D32 : (next ? 0xFFFFC400 : 0x33FFFFFF));
        card.setBackground(bg);
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cardLp.setMargins(0, dp(5), 0, dp(5));
        card.setLayoutParams(cardLp);

        TextView check = new TextView(this);
        check.setText(ready ? "✅" : "⬜");
        check.setTextSize(22);
        check.setPadding(0, 0, dp(12), 0);
        card.addView(check);

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView name = new TextView(this);
        name.setText(label);
        name.setTextColor(Color.WHITE);
        name.setTextSize(18);
        name.setTypeface(Typeface.DEFAULT_BOLD);
        texts.addView(name);

        TextView sub = new TextView(this);
        sub.setText(ready ? "Ligado" : hint);
        sub.setTextColor(ready ? 0xFF7CFC00 : 0xFFB8B8B0);
        sub.setTextSize(14.5f);
        texts.addView(sub);
        card.addView(texts);

        Button button = new Button(this);
        button.setText(ready ? "LIGADO" : (buttonLabel != null ? buttonLabel : "LIGAR"));
        button.setEnabled(!ready && enabled);
        styleButton(button, !ready && enabled);
        button.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        if (!ready && enabled) button.setOnClickListener(action);
        card.addView(button);

        itemsBox.addView(card);
    }

    private void styleButton(Button b, boolean primary) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(primary ? 0xFFFFC400 : 0xFF232329);
        d.setCornerRadius(dp(28));
        if (!primary) d.setStroke(dp(1.2f), 0x33FFFFFF);
        b.setBackground(d);
        b.setTextColor(primary ? Color.BLACK : 0xFF9A9A92);
        b.setTextSize(16);
        b.setMinHeight(dp(56));
        b.setMinWidth(dp(96));
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setAllCaps(false);
        b.setPadding(dp(16), dp(12), dp(16), dp(12));
    }

    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
