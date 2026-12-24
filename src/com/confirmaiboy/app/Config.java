package com.confirmaiboy.app;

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
     *   {"versionCode": 2, "versionName": "1.1", "apkUrl": "https://confirmaiboy.diegovansaviscabal.workers.dev/ConfirmAiBoy.apk", "notes": "..."}
     */
    public static final String UPDATE_URL =
            "https://confirmaiboy.diegovansaviscabal.workers.dev/version.json";

    /** Versão instalada desta build (manter igual ao AndroidManifest). */
    public static final int VERSION_CODE = 1;
    public static final String VERSION_NAME = "1.0";
}
