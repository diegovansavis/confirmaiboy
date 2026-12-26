package com.confirmaiboy.app;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

/**
 * Ponte invisível da notificação "Chegou! Toque para confirmar" (2.8):
 * tocar na notificação faz exatamente o mesmo que o botão verde da fila —
 * guarda o localizador para a acessibilidade, copia (plano B) e abre o
 * confirmador oficial do iFood, sem tela intermediária. O código de
 * 4 dígitos do cliente nunca é tocado.
 */
public class ConfirmActivity extends Activity {
    public static final String EXTRA_LOCATOR = "locator";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Ação "Confirmar agora" da notificação: corta o looping na hora.
        ArrivalService.silenceAlert(this);
        String locator = getIntent() != null
                ? getIntent().getStringExtra(EXTRA_LOCATOR) : null;
        if (locator != null) {
            Prefs.setPendingLocator(this, locator);
            try {
                String digits = locator.replaceAll("\\D", "");
                if (digits.length() == 8) {
                    ClipboardManager cm = (ClipboardManager)
                            getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) cm.setPrimaryClip(
                            ClipData.newPlainText("localizador", digits));
                }
            } catch (Exception ignored) {}
        }
        Prefs.addAutoLog(this, "notificação de chegada tocada; abrindo iFood, automação "
                + (Prefs.isAutomationEnabled(this) ? "ATIVADA" : "DESLIGADA"));
        try {
            Intent i = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://confirmacao-entrega-propria.ifood.com.br/"));
            startActivity(i);
        } catch (Exception ignored) {}
        finish();
    }
}
