package com.confirmaiboy.app;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        root.setPadding(pad, pad, pad, pad);
        root.setBackgroundColor(0xFF111111);

        TextView title = new TextView(this);
        title.setText("Automação iFood 🏍️");
        title.setTextSize(24);
        title.setTextColor(0xFFFFD400);
        root.addView(title);

        TextView help = new TextView(this);
        help.setTextColor(0xFFFFFFFF);
        help.setTextSize(16);
        help.setText("\nComo funciona:\n\n"
                + "1. Toque no botão amarelo abaixo e ative "
                + "\"ConfirmAí, Boy! — preencher localizador\" nas Configurações "
                + "de Acessibilidade (é uma vez só).\n\n"
                + "2. No app, na porta do cliente, toque no botão verde da entrega. "
                + "O localizador fica guardado e a página oficial do iFood abre.\n\n"
                + "3. O aplicativo toca em \"Cheguei no local\" e preenche os 8 dígitos "
                + "sozinho. Você só digita o código de 4 dígitos do cliente.\n\n"
                + "O código do cliente nunca é guardado nem preenchido pelo app.\n\n"
                + "Acompanhamento de chegada (novo): ao tocar em Maps ou em "
                + "iniciar a rota no app, o ConfirmAí acompanha sua localização "
                + "durante o caminho. Quando você chegar perto do cliente "
                + "(uns 80 metros), ele vibra, abre a página do iFood e "
                + "preenche o localizador sozinho — você só pede o código de "
                + "4 dígitos ao cliente. Para funcionar, precisa da localização "
                + "permitida e da automação acima ativada. Dá para parar o "
                + "acompanhamento na notificação ou no botão abaixo.\n");
        root.addView(help);

        status = new TextView(this);
        status.setTextSize(16);
        status.setPadding(0, pad / 2, 0, pad / 2);
        root.addView(status);

        Button open = new Button(this);
        open.setText("Abrir Configurações de Acessibilidade");
        open.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            } catch (Exception e) {
                Toast.makeText(this, "Abra Configurações > Acessibilidade no celular.",
                        Toast.LENGTH_LONG).show();
            }
        });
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
        input.setHintTextColor(0xFFAAAAAA);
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
        root.addView(save);

        Button battery = new Button(this);
        battery.setText("🔋 Liberar bateria sem restrições");
        battery.setOnClickListener(v -> Battery.requestUnrestricted(this));
        root.addView(battery);

        Button stopArrival = new Button(this);
        stopArrival.setText("Parar acompanhamento de chegada");
        stopArrival.setOnClickListener(v -> {
            ArrivalService.stop(this);
            Toast.makeText(this, "Acompanhamento parado.", Toast.LENGTH_SHORT).show();
            refreshStatus();
        });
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

    @Override
    protected void onResume() {
        super.onResume();
        refreshStatus();
    }

    private void refreshStatus() {
        boolean on = isAccessibilityEnabled();
        boolean tracking = Prefs.hasDestination(this);
        status.setText((on
                ? "✅ Automação ATIVADA — pode entregar!"
                : "⚠️ Automação desligada — ative no botão abaixo.")
                + (tracking ? "\n📍 Acompanhando sua entrega agora." : "")
                + (Battery.isUnrestricted(this)
                        ? "\n🔋 Bateria sem restrições: liberada."
                        : "\n🔋 Bateria ainda restrita — toque em Liberar bateria abaixo."));
        status.setTextColor(on ? 0xFF7CFC00 : 0xFFFFD400);
    }

    private boolean isAccessibilityEnabled() {
        String enabled = Settings.Secure.getString(
                getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        if (TextUtils.isEmpty(enabled)) return false;
        ComponentName me = new ComponentName(this, LocatorAccessibilityService.class);
        for (String part : enabled.split(":")) {
            ComponentName cn = ComponentName.unflattenFromString(part);
            if (cn != null && cn.equals(me)) return true;
        }
        return false;
    }
}
