package com.confirmaiboy.app;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class TutorialActivity extends Activity {
    private static final String PREFS = "confirmaiboy";
    private static final String KEY_DONE = "tutorial_done";

    private LinearLayout list;
    private TextView instrView;
    private int dp(int v) { return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics()); }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#1A1A1A"));

        LinearLayout outer = new LinearLayout(this);
        outer.setOrientation(LinearLayout.VERTICAL);
        outer.setGravity(Gravity.CENTER_HORIZONTAL);
        outer.setPadding(dp(16), dp(32), dp(16), dp(32));

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(20), dp(24), dp(20), dp(24));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#2A2A2A"));
        bg.setCornerRadius(dp(16));
        bg.setStroke(dp(1), Color.parseColor("#FFD700"));
        card.setBackground(bg);
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(dp(480), ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.gravity = Gravity.CENTER_HORIZONTAL;
        card.setLayoutParams(cardLp);

        TextView title = new TextView(this);
        title.setText("Deixe o app pronto");
        title.setTextSize(24);
        title.setTextColor(Color.parseColor("#FFD700"));
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, dp(4));
        card.addView(title);

        TextView sub = new TextView(this);
        sub.setText("Um item por vez. Toque em Ligar.");
        sub.setTextSize(15);
        sub.setTextColor(Color.parseColor("#CCCCCC"));
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, 0, 0, dp(16));
        card.addView(sub);

        TextView instr = new TextView(this);
        instr.setText("");
        instr.setTextSize(14);
        instr.setTextColor(Color.parseColor("#FFD700"));
        instr.setGravity(Gravity.CENTER);
        instr.setPadding(0, 0, 0, dp(8));
        instr.setVisibility(android.view.View.GONE);
        card.addView(instr);
        this.instrView = instr;

        Button skip = new Button(this);
        skip.setText("Pular");
        skip.setTextSize(16);
        skip.setTextColor(Color.parseColor("#999999"));
        skip.setBackgroundColor(Color.TRANSPARENT);
        skip.setPadding(0, dp(16), 0, 0);
        skip.setOnClickListener(v -> finishTutorial());
        card.addView(skip);

        outer.addView(card);
        scroll.addView(outer);
        setContentView(scroll);
        rebuild();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (restrictedShown && !restrictedAllowed()) {
            instrView.setText(restrictedInstruction() + " Depois toque em Já liberei.");
            instrView.setVisibility(android.view.View.VISIBLE);
        } else {
            instrView.setVisibility(android.view.View.GONE);
        }
        rebuild();
        if (allDone()) finishTutorial();
    }

    private void rebuild() {
        list.removeAllViews();
        addItem("Notificações", notificationsOk(), true, this::requestNotifications);
        addItem("Câmera", cameraOk(), true, this::requestCamera);
        addItem("Localização", locationOk(), true, this::requestLocation);
        if (Build.VERSION.SDK_INT >= 33) addRestrictedItem();
        addItem("Preencher localizador", accessibilityOk(), restrictedAllowed(), this::openAccessibility);
        addItem("Bateria sem restrição", batteryOk(), true, this::requestBattery);
    }

    private String restrictedInstruction() {
        String m = (Build.MANUFACTURER == null ? "" : Build.MANUFACTURER.toLowerCase());
        if (m.contains("xiaomi") || m.contains("redmi") || m.contains("poco"))
            return "Configurações → Apps → Gerenciar apps → ConfirmAí, Boy! → ⋮ → Permitir configurações restritas.";
        if (m.contains("samsung"))
            return "Configurações → Apps → ConfirmAí, Boy! → ⋮ → Permitir configurações restritas.";
        if (m.contains("motorola") || m.contains("lenovo"))
            return "Configurações → Apps → Ver todos os apps → ConfirmAí, Boy! → ⋮ → Permitir configurações restritas.";
        return "Configurações → Apps → ConfirmAí, Boy! → ⋮ → Permitir configurações restritas.";
    }

    private void addRestrictedItem() {
        boolean ok = restrictedAllowed();
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(12), dp(10), dp(12), dp(10));
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(Color.parseColor("#333333"));
        cardBg.setCornerRadius(dp(12));
        card.setBackground(cardBg);
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.setMargins(0, 0, 0, dp(8));
        card.setLayoutParams(cardLp);

        TextView status = new TextView(this);
        status.setText(ok ? "✅" : "⬜");
        status.setTextSize(24);
        status.setPadding(0, 0, dp(10), 0);
        card.addView(status);

        TextView txt = new TextView(this);
        txt.setText("Liberar o aplicativo");
        txt.setTextSize(17);
        txt.setTextColor(Color.WHITE);
        txt.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        card.addView(txt);

        Button btn = new Button(this);
        GradientDrawable btnBg = new GradientDrawable();
        btnBg.setCornerRadius(dp(22));
        if (ok) {
            btn.setText("Ligado");
            btn.setTextColor(Color.parseColor("#1A1A1A"));
            btnBg.setColor(Color.parseColor("#4CAF50"));
            btn.setEnabled(false);
        } else if (!restrictedShown) {
            btn.setText("Ligar");
            btn.setTextColor(Color.parseColor("#1A1A1A"));
            btnBg.setColor(Color.parseColor("#FFD700"));
            btn.setEnabled(true);
            btn.setOnClickListener(v -> openAppDetails());
        } else {
            btn.setText("Já liberei");
            btn.setTextColor(Color.parseColor("#1A1A1A"));
            btnBg.setColor(Color.parseColor("#FFD700"));
            btn.setEnabled(true);
            btn.setOnClickListener(v -> { setRestrictedAllowed(true); instrView.setVisibility(android.view.View.GONE); rebuild(); });
        }
        btn.setTextSize(15);
        btn.setMinHeight(dp(44));
        btn.setMinWidth(dp(100));
        btn.setBackground(btnBg);
        card.addView(btn);

        list.addView(card);
    }

    private void addItem(String label, boolean ok, boolean enabled, Runnable action) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(12), dp(10), dp(12), dp(10));
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(Color.parseColor("#333333"));
        cardBg.setCornerRadius(dp(12));
        card.setBackground(cardBg);
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.setMargins(0, 0, 0, dp(8));
        card.setLayoutParams(cardLp);

        TextView status = new TextView(this);
        status.setText(ok ? "✅" : "⬜");
        status.setTextSize(24);
        status.setPadding(0, 0, dp(10), 0);
        card.addView(status);

        TextView txt = new TextView(this);
        txt.setText(label);
        txt.setTextSize(17);
        txt.setTextColor(Color.WHITE);
        txt.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        card.addView(txt);

        Button btn = new Button(this);
        btn.setText(ok ? "Ligado" : "Ligar");
        btn.setTextSize(15);
        btn.setMinHeight(dp(44));
        btn.setMinWidth(dp(88));
        GradientDrawable btnBg = new GradientDrawable();
        btnBg.setCornerRadius(dp(22));
        if (ok) {
            btn.setTextColor(Color.parseColor("#1A1A1A"));
            btnBg.setColor(Color.parseColor("#4CAF50"));
            btn.setEnabled(false);
        } else if (!enabled) {
            btn.setTextColor(Color.parseColor("#888888"));
            btnBg.setColor(Color.parseColor("#555555"));
            btn.setEnabled(false);
        } else {
            btn.setTextColor(Color.parseColor("#1A1A1A"));
            btnBg.setColor(Color.parseColor("#FFD700"));
            btn.setEnabled(true);
            btn.setOnClickListener(v -> action.run());
        }
        btn.setBackground(btnBg);
        card.addView(btn);

        list.addView(card);
    }

    private boolean notificationsOk() {
        if (Build.VERSION.SDK_INT >= 33) {
            return checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED;
        }
        return true;
    }

    private boolean cameraOk() {
        return checkSelfPermission(android.Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED;
    }

    private boolean locationOk() {
        return checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    private boolean accessibilityOk() {
        String enabled = Settings.Secure.getString(getContentResolver(),
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        return enabled != null && enabled.contains(getPackageName());
    }

    private boolean batteryOk() {
        if (Build.VERSION.SDK_INT >= 23) {
            PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
            return pm != null && pm.isIgnoringBatteryOptimizations(getPackageName());
        }
        return true;
    }

    private boolean allDone() {
        return notificationsOk() && cameraOk() && locationOk() && restrictedAllowed() && accessibilityOk() && batteryOk();
    }

    private void requestNotifications() {
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS}, 1);
        } else {
            Intent i = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName());
            try { startActivity(i); } catch (Exception ignored) {}
        }
    }

    private void requestCamera() {
        if (checkSelfPermission(android.Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.CAMERA}, 2);
        }
    }

    private void requestLocation() {
        if (checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION,
                    android.Manifest.permission.ACCESS_COARSE_LOCATION}, 3);
        }
    }

private boolean restrictedShown = false;

    private boolean restrictedAllowed() {
        if (Build.VERSION.SDK_INT < 33) return true;
        return getSharedPreferences(PREFS, MODE_PRIVATE).getBoolean("restricted_allowed", false);
    }

    private void setRestrictedAllowed(boolean v) {
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean("restricted_allowed", v).apply();
    }

    private void openAppDetails() {
        try {
            Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                    .setData(Uri.parse("package:" + getPackageName()));
            startActivity(i);
        } catch (Exception ignored) {}
        restrictedShown = true;
    }

    private void openAccessibility() {
        try { startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)); }
        catch (Exception ignored) {}
    }

    private void requestBattery() {
        if (Build.VERSION.SDK_INT >= 23) {
            try {
                Intent i = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
                        .setData(Uri.parse("package:" + getPackageName()));
                startActivity(i);
            } catch (Exception ignored) {}
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        rebuild();
    }

    private void finishTutorial() {
        SharedPreferences sp = getSharedPreferences(PREFS, MODE_PRIVATE);
        sp.edit().putBoolean(KEY_DONE, true).apply();
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    public static boolean shouldShow(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, MODE_PRIVATE);
        return !sp.getBoolean(KEY_DONE, false);
    }
}
