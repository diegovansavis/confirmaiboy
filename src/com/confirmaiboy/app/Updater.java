package com.confirmaiboy.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Auto-update da parte nativa via GitHub.
 *
 * Ao abrir, consulta Config.UPDATE_URL (version.json no repositório).
 * Se houver versionCode maior, baixa o APK do campo apkUrl (Cloudflare do Diego
 * Releases) e abre o instalador do Android. O Android SEMPRE pede a
 * confirmação do usuário para instalar fora da Play Store — não existe
 * instalação silenciosa, e este código não tenta contornar isso.
 *
 * A interface (versão web) já atualiza sozinha ao abrir; este mecanismo
 * cobre só a parte nativa (acessibilidade, ponte, etc.).
 */
public final class Updater {
    private Updater() {}

    public static void check(Activity activity) {
        new Thread(() -> {
            try {
                JSONObject remote = fetchJson(activity, Config.UPDATE_URL);
                int remoteCode = remote.optInt("versionCode", 0);
                String apkUrl = remote.optString("apkUrl", "");
                String notes = remote.optString("notes", "");
                String versionName = remote.optString("versionName", "");
                if (remoteCode <= Config.installedVersionCode(activity) || apkUrl.isEmpty()) return;
                activity.runOnUiThread(() -> new AlertDialog.Builder(activity)
                        .setTitle("Atualização do ConfirmAí, Boy!")
                        .setMessage("Tem versão nova do aplicativo"
                                + (versionName.isEmpty() ? "" : " (" + versionName + ")") + "."
                                + (notes.isEmpty() ? "" : "\n\n" + notes)
                                + "\n\nBaixar e instalar agora? O Android vai pedir sua confirmação.")
                        .setPositiveButton("Atualizar", (d, w) -> downloadAndInstall(activity, apkUrl))
                        .setNegativeButton("Depois", null)
                        .show());
            } catch (Exception ignored) {
                // Sem internet ou version.json indisponível: segue normal.
            }
        }).start();
    }

    private static JSONObject fetchJson(Activity activity, String url) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setConnectTimeout(8000);
        conn.setReadTimeout(8000);
        conn.setRequestProperty("User-Agent", "ConfirmAiBoy-Android/" + Config.installedVersionName(activity));
        try (InputStream in = conn.getInputStream();
             BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = r.readLine()) != null) sb.append(line);
            return new JSONObject(sb.toString());
        } finally {
            conn.disconnect();
        }
    }

    private static void downloadAndInstall(Activity activity, String apkUrl) {
        Toast.makeText(activity, "Baixando atualização…", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            try {
                File dir = new File(activity.getCacheDir(), "updates");
                if (!dir.exists()) dir.mkdirs();
                File apk = new File(dir, "ConfirmAiBoy.apk");

                HttpURLConnection conn = (HttpURLConnection) new URL(apkUrl).openConnection();
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(60000);
                conn.setInstanceFollowRedirects(true);
                try (InputStream in = conn.getInputStream();
                     FileOutputStream out = new FileOutputStream(apk)) {
                    byte[] buf = new byte[64 * 1024];
                    int n;
                    while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
                } finally {
                    conn.disconnect();
                }

                activity.runOnUiThread(() -> openInstaller(activity, apk));
            } catch (Exception e) {
                activity.runOnUiThread(() -> Toast.makeText(activity,
                        "Não consegui baixar a atualização. Tenta de novo com internet boa.",
                        Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private static void openInstaller(Activity activity, File apk) {
        if (Build.VERSION.SDK_INT >= 26
                && !activity.getPackageManager().canRequestPackageInstalls()) {
            Toast.makeText(activity,
                    "Permita instalar aplicativos por aqui para concluir a atualização.",
                    Toast.LENGTH_LONG).show();
            Intent settings = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:" + activity.getPackageName()));
            activity.startActivity(settings);
            return;
        }
        Uri uri = ApkFileProvider.uriForFile(activity, apk);
        Intent install = new Intent(Intent.ACTION_VIEW);
        install.setDataAndType(uri, "application/vnd.android.package-archive");
        install.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_ACTIVITY_NEW_TASK);
        activity.startActivity(install);
    }
}
