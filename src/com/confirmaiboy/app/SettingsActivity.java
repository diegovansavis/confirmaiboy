package com.confirmaiboy.app;

import android.app.Activity;
import android.content.ComponentName;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/**
 * Tela da automação: explica como ativar a acessibilidade, abre as
 * Configurações do Android e permite colar/digitar um localizador pendente
 * manualmente (plano B; o caminho normal é o botão verde no app).
 */
public class SettingsActivity extends Activity {
    private TextView status;
    private TextView help;
    private Button appInfoButton;
    private Button automationButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        root.setPadding(pad, pad, pad, pad);
        root.setBackgroundColor(0xFF08080A);

        TextView title = new TextView(this);
        title.setText("⚡ Preenchimento automático");
        title.setTextSize(26);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(0xFFFFC400);
        root.addView(title);

        help = new TextView(this);
        help.setTextColor(0xFFFFFFFF);
        help.setTextSize(17);
        root.addView(help);

        status = new TextView(this);
        status.setTextSize(16);
        status.setPadding(0, pad / 2, 0, pad / 2);
        root.addView(status);

        Button appInfo = new Button(this);
        appInfoButton = appInfo;
        appInfo.setText("Abrir e liberar");
        appInfo.setOnClickListener(v -> {
            Toast.makeText(this,
                    "Agora: ⋮ (canto superior) > Permitir "
                            + "configurações restritas. Depois volte.",
                    Toast.LENGTH_LONG).show();
            if (!AccessibilitySettingsOpener.openAppInfo(this)) {
                Toast.makeText(this,
                        "Abra Configurações > Apps > Gerenciar apps > "
                                + "ConfirmAí, Boy! > ⋮.",
                        Toast.LENGTH_LONG).show();
            }
        });
        styleButton(appInfo, true);
        root.addView(appInfo);

        Button open = new Button(this);
        automationButton = open;
        open.setText("Ligar agora");
        open.setOnClickListener(v -> {
            if (AccessibilitySettingsOpener.openServiceDetails(this)) return;
            // Android recusou o atalho direto: abre a lista geral já
            // avisando o caminho exato no POCO/Xiaomi.
            Toast.makeText(this,
                    "Role até Apps baixados > ConfirmAí, Boy! e ligue "
                            + "a chave. Não é o Menu de acessibilidade.",
                    Toast.LENGTH_LONG).show();
            if (!AccessibilitySettingsOpener.openGeneralList(this)) {
                Toast.makeText(this,
                        "Abra Configurações > Acessibilidade > Apps baixados.",
                        Toast.LENGTH_LONG).show();
            }
        });
        styleButton(open, false);
        root.addView(open);

        TextView manualLabel = new TextView(this);
        manualLabel.setTextColor(0xFFFFFFFF);
        manualLabel.setTextSize(16);
        manualLabel.setText("\nPlano B — colar o localizador na mão:");
        root.addView(manualLabel);

        EditText input = new EditText(this);
        input.setHint("8 dígitos do localizador");
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        input.setTextColor(0xFFFFFFFF);
        input.setHintTextColor(0xFF8A8A84);
        GradientDrawable field = new GradientDrawable();
        field.setColor(0x66000000);
        field.setCornerRadius(dp(16));
        field.setStroke(dp(1.2f), 0x33FFFFFF);
        input.setBackground(field);
        input.setPadding(dp(16), dp(14), dp(16), dp(14));
        input.setTextSize(18);
        root.addView(input);

        Button save = new Button(this);
        save.setText("Guardar localizador para preencher no iFood");
        save.setOnClickListener(v -> {
            String digits = input.getText().toString().replaceAll("\\D", "");
            if (digits.length() != 8) {
                Toast.makeText(this, "O localizador tem 8 dígitos.", Toast.LENGTH_SHORT).show();
                return;
            }
            Prefs.setPendingLocator(this, digits);
            Toast.makeText(this, "Guardado! Abra a página do iFood que eu preencho.",
                    Toast.LENGTH_LONG).show();
            refreshStatus();
        });
        styleButton(save, false);
        root.addView(save);

        Button battery = new Button(this);
        battery.setText("🔋 Liberar bateria sem restrições");
        battery.setOnClickListener(v -> Battery.requestUnrestricted(this));
        styleButton(battery, false);
        root.addView(battery);

        Button stopArrival = new Button(this);
        stopArrival.setText("Parar acompanhamento de chegada");
        stopArrival.setOnClickListener(v -> {
            ArrivalService.stop(this);
            Toast.makeText(this, "Acompanhamento parado.", Toast.LENGTH_SHORT).show();
            refreshStatus();
        });
        styleButton(stopArrival, false);
        root.addView(stopArrival);

        TextView version = new TextView(this);
        version.setTextColor(0xFFAAAAAA);
        version.setGravity(Gravity.CENTER);
        version.setText("\nConfirmAí, Boy! versão " + Config.installedVersionName(this));
        root.addView(version);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);
    }


    private int dp(float v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    /** Botão moderno arredondado, no padrão visual do app. */
    private void styleButton(Button b, boolean primary) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(primary ? 0xFFFFC400 : 0xFF232329);
        d.setCornerRadius(dp(18));
        if (!primary) d.setStroke(dp(1.2f), 0x33FFFFFF);
        b.setBackground(d);
        b.setTextColor(primary ? Color.BLACK : Color.WHITE);
        b.setTextSize(primary ? 20f : 16.5f);
        b.setMinHeight(dp(primary ? 72 : 56));
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setAllCaps(false);
        b.setPadding(dp(18), dp(15), dp(18), dp(15));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(6), 0, dp(6));
        b.setLayoutParams(lp);
        b.setElevation(dp(4));
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshStatus();
    }

    private void refreshStatus() {
        boolean on = Prefs.isAutomationEnabled(this);
        boolean tracking = Prefs.hasDestination(this);
        String restricted = AccessibilitySettingsOpener.restrictedSettingsState(this);
        // Um passo por vez: só o próximo passo aparece como botão gigante.
        if (on) {
            help.setText("\n✅ Pronto! O app preenche o localizador sozinho "
                    + "na porta do cliente. Você só digita o código de 4 "
                    + "dígitos dele.\n");
            appInfoButton.setVisibility(android.view.View.GONE);
            automationButton.setVisibility(android.view.View.GONE);
        } else if ("blocked".equals(restricted)) {
            help.setText("\nPasso 1 de 2 — uma vez só.\n\n"
                    + "Toque no botão amarelo. Na tela que abrir:\n"
                    + "⋮ → Permitir configurações restritas.\n\n"
                    + "Depois volte para cá: o passo 2 aparece sozinho.\n");
            appInfoButton.setVisibility(android.view.View.VISIBLE);
            automationButton.setVisibility(android.view.View.GONE);
        } else {
            help.setText("\nSó falta ligar a chave — uma vez só.\n\n"
                    + "Toque no botão amarelo e ligue a chave do ConfirmAí. "
                    + "Se cair na lista, role até Apps baixados → ConfirmAí. "
                    + "Não é o \"Menu de acessibilidade\".\n");
            appInfoButton.setVisibility(android.view.View.GONE);
            automationButton.setVisibility(android.view.View.VISIBLE);
            styleButton(automationButton, true);
            automationButton.setText("Ligar agora");
        }
        String log = Prefs.getAutoLog(this);
        status.setText((tracking ? "📍 Acompanhando sua entrega agora.\n" : "")
                + (Battery.isUnrestricted(this)
                        ? "🔋 Bateria sem restrições: liberada."
                        : "🔋 Bateria ainda restrita — toque em Liberar bateria abaixo.")
                + (log.isEmpty() ? "" : "\n\nÚltimas ações da automação:\n" + log));
        status.setTextColor(on ? 0xFF7CFC00 : 0xFFFFC400);
    }
}
