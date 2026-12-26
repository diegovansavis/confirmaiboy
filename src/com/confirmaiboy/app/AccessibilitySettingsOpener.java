package com.confirmaiboy.app;

import android.content.ComponentName;
import android.content.Context;
import android.app.AppOpsManager;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Process;
import android.provider.Settings;

/**
 * Abre a tela de acessibilidade do próprio ConfirmAí quando o Android
 * permite. A ação de detalhes do serviço é protegida pelo sistema
 * (permissão de assinatura/instalador), então em muitos aparelhos —
 * inclusive Xiaomi/HyperOS — ela é recusada; nesse caso quem chama
 * mostra a instrução exata e abre a lista geral como alternativa.
 */
final class AccessibilitySettingsOpener {
    private AccessibilitySettingsOpener() {}

    /** Tenta abrir direto a tela do serviço do ConfirmAí. */
    static boolean openServiceDetails(Context context) {
        try {
            ComponentName service = new ComponentName(
                    context, LocatorAccessibilityService.class);
            Intent intent = new Intent(
                    "android.settings.ACCESSIBILITY_DETAILS_SETTINGS");
            intent.putExtra(Intent.EXTRA_COMPONENT_NAME,
                    service.flattenToString());
            context.startActivity(intent);
            Prefs.addAutoLog(context,
                    "atalho direto da acessibilidade abriu");
            return true;
        } catch (Exception e) {
            Prefs.addAutoLog(context,
                    "atalho direto da acessibilidade recusado; usando caminho guiado");
            return false;
        }
    }

    /**
     * A trava das "configurações restritas" já foi liberada?
     * "allowed" = pode ir direto ligar a chave (pula o passo 1);
     * "blocked" = chave cinza até liberar nos ⋮ das informações do app;
     * "unknown" = aparelho não respondeu (o app usa o passo guardado).
     * É o mesmo sinal que a tela de Acessibilidade do Android usa para
     * deixar a chave cinza (AppOps ACCESS_RESTRICTED_SETTINGS).
     */
    static String restrictedSettingsState(Context context) {
        // A trava nasceu no Android 13; antes disso não existe passo 1.
        if (Build.VERSION.SDK_INT < 33) return "allowed";
        try {
            AppOpsManager appOps = context.getSystemService(AppOpsManager.class);
            if (appOps == null) return "unknown";
            int mode = appOps.checkOpNoThrow(
                    "android:access_restricted_settings",
                    Process.myUid(), context.getPackageName());
            // MODE_DEFAULT não prova liberação: em instalação por fora da
            // loja a chave continua cinza. Só MODE_ALLOWED é certeza.
            if (mode == AppOpsManager.MODE_ALLOWED) return "allowed";
            if (mode == AppOpsManager.MODE_DEFAULT) return "blocked";
            if (mode == AppOpsManager.MODE_IGNORED
                    || mode == AppOpsManager.MODE_ERRORED) return "blocked";
            return "unknown";
        } catch (Exception e) {
            return "unknown";
        }
    }

    /** Lista geral de Acessibilidade (no POCO: aba Geral > Apps baixados). */
    static boolean openGeneralList(Context context) {
        try {
            context.startActivity(
                    new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /** Informações do app, para "Permitir configurações restritas" (⋮). */
    static boolean openAppInfo(Context context) {
        try {
            Intent intent = new Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:" + context.getPackageName()));
            context.startActivity(intent);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
