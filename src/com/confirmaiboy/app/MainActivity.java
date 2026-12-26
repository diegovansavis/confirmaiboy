package com.confirmaiboy.app;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.content.Context;
import android.provider.MediaStore;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.GeolocationPermissions;
import android.webkit.JavascriptInterface;
import android.webkit.PermissionRequest;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import android.util.Base64;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Tela principal: WebView em tela cheia com a versão web do ConfirmAí, Boy!
 * (que já atualiza sozinha), ponte nativa para o localizador e checagem de
 * atualização do APK ao abrir.
 */
public class MainActivity extends Activity {
    public static MainActivity instance;
    private WebView webView;
    private ValueCallback<Uri[]> fileCallback;
    private Uri cameraPhotoUri;
    private static final int REQ_FILE = 1001;
    private static final int REQ_PERMS = 1002;
    private static final int REQ_CAMERA = 1003;

    /** Ponte chamada pela página web: window.ConfirmAiNative.setLocator("12345678") */
    public class NativeBridge {
        @JavascriptInterface
        public void setLocator(String locator) {
            Prefs.setPendingLocator(MainActivity.this, locator);
        }

        /** Ao iniciar a rota: vigia a chegada e abre a confirmação do iFood. */
        @JavascriptInterface
        public void setDestination(double lat, double lon, String locator) {
            if (lat == 0 && lon == 0) return;
            ArrivalService.start(MainActivity.this, lat, lon, locator);
        }

        @JavascriptInterface
        public void openAutomationSettings() {
            runOnUiThread(() -> startActivity(new Intent(MainActivity.this, SettingsActivity.class)));
        }

        /**
         * Abre a câmera nativa (lente ultrawide automática quando o aparelho
         * tem — a WebView só enxerga a principal). A foto volta para a
         * página em window.onNativePhoto(dataUrl); erro/cancelamento em
         * window.onNativeCameraError(mensagem).
         */
        @JavascriptInterface
        public void openCamera() {
            runOnUiThread(() -> {
                if (checkSelfPermission(Manifest.permission.CAMERA)
                        != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{Manifest.permission.CAMERA}, REQ_PERMS);
                    jsCameraError("Permissão de câmera negada. Libere a câmera e toque de novo, ou use a foto da galeria.");
                    return;
                }
                try {
                    startActivityForResult(
                            new Intent(MainActivity.this, CameraActivity.class), REQ_CAMERA);
                } catch (Exception e) {
                    jsCameraError("Não consegui abrir a câmera do app. Use a foto da galeria.");
                }
            });
        }

        /** Leitura ao vivo reconheceu o endereço: vibra e fecha a câmera. */
        @JavascriptInterface
        public void liveScanDone() {
            runOnUiThread(() -> {
                try {
                    Vibrator v = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
                    if (v != null) {
                        if (Build.VERSION.SDK_INT >= 26)
                            v.vibrate(VibrationEffect.createOneShot(180, VibrationEffect.DEFAULT_AMPLITUDE));
                        else v.vibrate(180);
                    }
                } catch (Exception ignored) {
                }
                if (CameraActivity.instance != null) CameraActivity.instance.finishLive();
            });
        }

        /** Status da leitura ao vivo para mostrar sobre a câmera. */
        @JavascriptInterface
        public void liveStatus(String msg) {
            if (CameraActivity.instance != null) CameraActivity.instance.setLiveStatus(msg);
        }

        @JavascriptInterface
        public String appVersion() {
            return Config.installedVersionName(MainActivity.this);
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (TutorialActivity.shouldShow(this)) {
            startActivity(new Intent(this, TutorialActivity.class));
            finish();
            return;
        }

        webView = new WebView(this);
        webView.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        setContentView(webView);

        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setGeolocationEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setAllowFileAccess(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);

        CookieManager cm = CookieManager.getInstance();
        cm.setAcceptCookie(true);
        cm.setAcceptThirdPartyCookies(webView, true);

        webView.addJavascriptInterface(new NativeBridge(), "ConfirmAiNative");

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return handleUrl(request.getUrl());
            }

            @Override
            @SuppressWarnings("deprecation")
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return handleUrl(Uri.parse(url));
            }

            private boolean handleUrl(Uri uri) {
                String host = uri.getHost() == null ? "" : uri.getHost();
                String scheme = uri.getScheme() == null ? "" : uri.getScheme();
                boolean ours = host.endsWith("diegovansaviscabal.workers.dev")
                        || host.endsWith("supabase.co");
                if (ours && (scheme.equals("https") || scheme.equals("http"))) {
                    return false; // fica dentro do app
                }
                // Google Maps, iFood, tel:, geo:, intent: etc. abrem fora.
                try {
                    Intent i = new Intent(Intent.ACTION_VIEW, uri);
                    startActivity(i);
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this,
                            "Não consegui abrir esse link.", Toast.LENGTH_SHORT).show();
                }
                return true;
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onPermissionRequest(PermissionRequest request) {
                // Câmera/microfone da página (scanner de comanda).
                runOnUiThread(() -> request.grant(request.getResources()));
            }

            @Override
            public void onGeolocationPermissionsShowPrompt(
                    String origin, GeolocationPermissions.Callback callback) {
                callback.invoke(origin, true, false);
            }

            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback,
                                             FileChooserParams params) {
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = callback;

                List<Intent> extras = new ArrayList<>();
                // Câmera (foto nova da comanda)
                try {
                    File dir = new File(getCacheDir(), "photos");
                    if (!dir.exists()) dir.mkdirs();
                    String name = "comanda-" + new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US)
                            .format(new Date()) + ".jpg";
                    File photo = new File(dir, name);
                    cameraPhotoUri = ApkFileProvider.uriForFile(MainActivity.this, photo);
                    Intent cam = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                    cam.putExtra(MediaStore.EXTRA_OUTPUT, cameraPhotoUri);
                    cam.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                            | Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    extras.add(cam);
                } catch (Exception ignored) {
                    cameraPhotoUri = null;
                }

                Intent gallery = new Intent(Intent.ACTION_GET_CONTENT);
                gallery.addCategory(Intent.CATEGORY_OPENABLE);
                gallery.setType("image/*");

                Intent chooser = Intent.createChooser(gallery, "Foto da comanda");
                chooser.putExtra(Intent.EXTRA_INITIAL_INTENTS,
                        extras.toArray(new Intent[0]));
                try {
                    startActivityForResult(chooser, REQ_FILE);
                } catch (Exception e) {
                    fileCallback = null;
                    return false;
                }
                return true;
            }
        });

        if (savedInstanceState != null) {
            webView.restoreState(savedInstanceState);
        } else {
            webView.loadUrl(Config.APP_URL);
        }

        // Auto-update da parte nativa (silencioso se não houver versão nova).
        Updater.check(this);

        // Uma vez só: oferece liberar a bateria sem restrições.
        Battery.maybeAskOnce(this);
    }

    private void requestNeededPermissions() {
        List<String> perms = new ArrayList<>();
        if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED)
            perms.add(Manifest.permission.CAMERA);
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED)
            perms.add(Manifest.permission.ACCESS_FINE_LOCATION);
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
            perms.add(Manifest.permission.POST_NOTIFICATIONS);
        if (!perms.isEmpty())
            requestPermissions(perms.toArray(new String[0]), REQ_PERMS);
    }

    private void jsCameraError(String message) {
        String safe = message.replace("\\", "").replace("'", "");
        webView.evaluateJavascript(
                "window.onNativeCameraError&&window.onNativeCameraError('" + safe + "')", null);
    }

    private void deliverNativePhoto(String path) {
        new Thread(() -> {
            try {
                File f = new File(path);
                byte[] bytes = new byte[(int) f.length()];
                FileInputStream in = new FileInputStream(f);
                int read = 0;
                while (read < bytes.length) {
                    int n = in.read(bytes, read, bytes.length - read);
                    if (n < 0) break;
                    read += n;
                }
                in.close();
                String dataUrl = "data:image/jpeg;base64,"
                        + Base64.encodeToString(bytes, Base64.NO_WRAP);
                runOnUiThread(() -> webView.evaluateJavascript(
                        "window.onNativePhoto&&window.onNativePhoto('" + dataUrl + "')", null));
            } catch (Exception e) {
                runOnUiThread(() -> jsCameraError(
                        "Não consegui entregar a foto para leitura. Use a foto da galeria."));
            }
        }).start();
    }

    /** Registra no log de erros do app (local, na página). */
    public void logToPage(String where, String msg) {
        String safe = String.valueOf(msg).replace("\\", "\\\\").replace("'", "\\'");
        runOnUiThread(() -> {
            if (webView != null)
                webView.evaluateJavascript(
                        "window.onNativeLog&&window.onNativeLog('" + where + "','" + safe + "')",
                        null);
        });
    }

    /** Frame reduzido da câmera para leitura ao vivo na página (OCR local). */
    public void deliverLiveFrame(String base64Jpeg) {
        runOnUiThread(() -> {
            if (webView != null)
                webView.evaluateJavascript(
                        "window.onLiveFrame&&window.onLiveFrame('data:image/jpeg;base64,"
                                + base64Jpeg + "')", null);
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_CAMERA) {
            if (resultCode == RESULT_OK && data != null
                    && data.getStringExtra(CameraActivity.EXTRA_PHOTO_PATH) != null) {
                deliverNativePhoto(data.getStringExtra(CameraActivity.EXTRA_PHOTO_PATH));
            } else if (data != null && data.getStringExtra(CameraActivity.EXTRA_ERROR) != null) {
                jsCameraError(data.getStringExtra(CameraActivity.EXTRA_ERROR)
                        + " Use a foto da galeria.");
            } else {
                jsCameraError("Foto cancelada. Toque em abrir a câmera quando quiser escanear.");
            }
            return;
        }
        if (requestCode != REQ_FILE || fileCallback == null) return;
        Uri[] result = null;
        if (resultCode == RESULT_OK) {
            if (data != null && data.getData() != null) {
                result = new Uri[]{data.getData()};
            } else if (cameraPhotoUri != null) {
                result = new Uri[]{cameraPhotoUri};
            }
        }
        fileCallback.onReceiveValue(result);
        fileCallback = null;
        cameraPhotoUri = null;
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        webView.saveState(outState);
    }

    @Override
    protected void onPause() {
        super.onPause();
        CookieManager.getInstance().flush();
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
