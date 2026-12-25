package com.confirmaiboy.app;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.os.Build;

/** Configuração central do app nativo. */
public final class Config {
    private Config() {}

    /** Interface web do ConfirmAí, Boy! (atualiza sozinha ao abrir). */
    public static final String APP_URL = "https://confirmaiboy.diegovansaviscabal.workers.dev";

    /**
     * Auto-update da parte nativa.
     *
     * Hospedado na Cloudflare do Diego, junto da versão web — o Diego não
     * quer o projeto público, então nada de repositório público: o GitHub
     * dele é só backup privado opcional do código-fonte.
     * O arquivo version.json fica no mesmo endereço do app:
     *   {"versionCode": 8, "versionName": "1.7", "apkUrl": "https://confirmaiboy.diegovansaviscabal.workers.dev/ConfirmAiBoy.apk", "notes": "..."}
     */
    public static final String UPDATE_URL =
            "https://confirmaiboy.diegovansaviscabal.workers.dev/version.json";

    /**
     * Versão instalada de verdade, lida do AndroidManifest via PackageManager.
     * Nunca usar constante manual aqui: na 1.6 a constante ficou dessincronizada
     * (6) do manifesto (7) e o app pedia a mesma atualização em loop.
     * Se a leitura falhar, devolve um valor alto para nunca oferecer update
     * repetido por engano.
     */
    public static long installedVersionCode(Context ctx) {
        try {
            PackageInfo info = ctx.getPackageManager()
                    .getPackageInfo(ctx.getPackageName(), 0);
            return Build.VERSION.SDK_INT >= 28
                    ? info.getLongVersionCode() : info.versionCode;
        } catch (Exception e) {
            return Long.MAX_VALUE;
        }
    }

    public static String installedVersionName(Context ctx) {
        try {
            PackageInfo info = ctx.getPackageManager()
                    .getPackageInfo(ctx.getPackageName(), 0);
            return info.versionName != null ? info.versionName : "";
        } catch (Exception e) {
            return "";
        }
    }
}
