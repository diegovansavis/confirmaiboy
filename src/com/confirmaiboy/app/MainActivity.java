package com.confirmaiboy.app;

import android.Manifest;
import android.app.Activity;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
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
    public static final String EXTRA_CONFIRMED_LOCATOR = "confirmed_locator";
    public static final String EXTRA_NO_CODE_LOCATOR = "no_code_locator";
    public static final String EXTRA_SIMULATION_NO_CODE = "simulation_no_code";
    public static final String EXTRA_SIMULATION_CONFIRMED = "simulation_confirmed";
    public static final String EXTRA_CONFIRM_DELIVERY_ID = "confirm_delivery_id";
    public static final String EXTRA_SIMULATION_NO_LOCATOR_CONFIRMED =
            "simulation_no_locator_confirmed";
    public static final String EXTRA_SIMULATION_ROUTE_STEP =
            "simulation_route_step";
    public static final String EXTRA_SIMULATION_ROUTE_CANCELLED =
            "simulation_route_cancelled";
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
            // Também deixa na área de transferência (plano B: colar na mão).
            try {
                String digits = locator == null ? "" : locator.replaceAll("\\D", "");
                if (digits.length() == 8) {
                    android.content.ClipboardManager cm = (android.content.ClipboardManager)
                            getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) cm.setPrimaryClip(
                            android.content.ClipData.newPlainText("localizador", digits));
                }
            } catch (Exception ignored) {
            }
            Prefs.addAutoLog(MainActivity.this, "localizador guardado; automação "
                    + (Prefs.isAutomationEnabled(MainActivity.this) ? "ATIVADA" : "DESLIGADA"));
        }

        /** A página pergunta antes de abrir o iFood: a automação está ligada? */
        /** A página vai abrir o WhatsApp com mensagem pronta e a
         *  fila fica aguardando: ao enviar, a automação traz o app
         *  de volta sozinho (1.17). */
        @JavascriptInterface
        public void expectWhatsAppReturn() {
            Prefs.setWhatsAppReturn(MainActivity.this, "main");
        }

        @JavascriptInterface
        public boolean automationEnabled() {
            return Prefs.isAutomationEnabled(MainActivity.this);
        }

        /**
         * A trava das configurações restritas já foi liberada?
         * "allowed" pula o passo 1 da ativação; "blocked" mostra o
         * passo 1; "unknown" usa o passo guardado na página.
         */
        @JavascriptInterface
        public String restrictedSettingsState() {
            return AccessibilitySettingsOpener.restrictedSettingsState(
                    MainActivity.this);
        }

        /** Ao iniciar a rota: vigia a chegada e avisa com notificação. */
        @JavascriptInterface
        public void setDestination(double lat, double lon, String locator) {
            setDestination(lat, lon, locator, null);
        }

        @JavascriptInterface
        public void setDestination(double lat, double lon, String locator,
                                   String address) {
            if (lat == 0 && lon == 0) return;
            ArrivalService.start(MainActivity.this, lat, lon, locator, address);
        }

        /**
         * Rota com os dados internos da comanda (1.13): a janela de
         * chegada monta a mensagem "cliente não atende" com nome,
         * endereço, bairro, cidade e localizador (se houver), inclusive
         * em entrega manual/WhatsApp sem localizador. O nome não aparece
         * na tela principal; só entra na mensagem ao restaurante.
         */
        @JavascriptInterface
        public void setDestination(double lat, double lon, String locator,
                                   String address, String customerName,
                                   String neighborhood, String city,
                                   String deliveryId, String restaurantPhone) {
            if (lat == 0 && lon == 0) return;
            ArrivalService.start(MainActivity.this, lat, lon, locator, address,
                    customerName, neighborhood, city, deliveryId, restaurantPhone);
        }

        /** Entrega confirmada/removida: para o acompanhamento de chegada. */
        @JavascriptInterface
        public void stopDestination() {
            ArrivalService.stop(MainActivity.this);
        }

        /**
         * Confirmou uma entrega e ainda há paradas (1.24): reabre o
         * Google Maps já com a rota restante, partindo da posição
         * atual. Só aceita URL de rota do Google Maps gerada pela
         * página; sem o Maps instalado, cai no navegador/outro app.
         */
        @JavascriptInterface
        public boolean openMapsRoute(String url) {
            if (url == null || !url.startsWith(
                    "https://www.google.com/maps/dir/")) return false;
            runOnUiThread(() -> {
                Intent maps = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                maps.setPackage("com.google.android.apps.maps");
                try {
                    startActivity(maps);
                    Prefs.addAutoLog(MainActivity.this,
                            "entrega confirmada; Google Maps reaberto "
                                    + "para continuar a rota");
                } catch (Exception e) {
                    try {
                        maps.setPackage(null);
                        startActivity(maps);
                        Prefs.addAutoLog(MainActivity.this,
                                "Maps não abriu direto; rota aberta "
                                        + "pelo app padrão");
                    } catch (Exception e2) {
                        Prefs.addAutoLog(MainActivity.this,
                                "falha ao reabrir o Maps para continuar "
                                        + "a rota (" + e2 + ")");
                        Toast.makeText(MainActivity.this,
                                "Não consegui reabrir o Google Maps. "
                                        + "Toque em Abrir a melhor rota na fila.",
                                Toast.LENGTH_LONG).show();
                    }
                }
            });
            return true;
        }

        /**
         * Última entrega confirmada (1.24): encerra o nosso serviço
         * de acompanhamento/GPS e notificações. O Android não permite
         * que um app feche/force a parada do Google Maps; ele fica em
         * segundo plano sob controle do sistema.
         */
        @JavascriptInterface
        public void finishRoute() {
            ArrivalService.stop(MainActivity.this);
            Prefs.addAutoLog(MainActivity.this,
                    "última entrega confirmada; acompanhamento encerrado "
                            + "sem reabrir o Maps");
            runOnUiThread(() -> Toast.makeText(MainActivity.this,
                    "🏁 Rota concluída — acompanhamento encerrado. "
                            + "O Android não deixa fechar o Google Maps "
                            + "por outro app.",
                    Toast.LENGTH_LONG).show());
        }

        /**
         * Passo 1 do passo a passo: abre direto as informações do app,
         * onde ficam os ⋮ > "Permitir configurações restritas" (trava do
         * Android para app fora da Play Store; sem liberar, a chave de
         * acessibilidade fica cinza).
         */
        @JavascriptInterface
        public void openAppInfoSettings() {
            runOnUiThread(() -> {
                if (!AccessibilitySettingsOpener.openAppInfo(MainActivity.this)) {
                    Toast.makeText(MainActivity.this,
                            "Abra Configurações > Apps > Gerenciar apps > "
                                    + "ConfirmAí, Boy! > ⋮ > Permitir "
                                    + "configurações restritas.",
                            Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(MainActivity.this,
                            "Agora: ⋮ (canto superior) > Permitir "
                                    + "configurações restritas. Depois volte.",
                            Toast.LENGTH_LONG).show();
                }
            });
        }

        @JavascriptInterface
        public void openAutomationSettings() {
            runOnUiThread(() -> {
                // Direto na tela do serviço, se o Android deixar. Se ele
                // recusar (comum no Xiaomi/HyperOS), abre a lista geral
                // já avisando o caminho — sem tela intermediária do app,
                // para ser um toque a menos para o boy.
                if (AccessibilitySettingsOpener.openServiceDetails(MainActivity.this)) {
                    return;
                }
                Toast.makeText(MainActivity.this,
                        "Role até Apps baixados > ConfirmAí, Boy! e ligue "
                                + "a chave. Não é o Menu de acessibilidade.",
                        Toast.LENGTH_LONG).show();
                if (!AccessibilitySettingsOpener.openGeneralList(MainActivity.this)) {
                    Toast.makeText(MainActivity.this,
                            "Abra Configurações > Acessibilidade > "
                                    + "Apps baixados > ConfirmAí, Boy!.",
                            Toast.LENGTH_LONG).show();
                }
            });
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

        /**
         * Bateria para o aviso antes do turno (1.30): devolve
         * "nivel|carregando" (ex.: "25|0", "80|1") ou "-1|0" se
         * não der para ler. Só nível e carregando, nada além disso.
         */
        @JavascriptInterface
        public String batteryStatus() {
            try {
                android.content.Intent intent = registerReceiver(null,
                        new android.content.IntentFilter(
                                android.content.Intent.ACTION_BATTERY_CHANGED));
                if (intent == null) return "-1|0";
                int level = intent.getIntExtra(
                        android.os.BatteryManager.EXTRA_LEVEL, -1);
                int scale = intent.getIntExtra(
                        android.os.BatteryManager.EXTRA_SCALE, -1);
                int status = intent.getIntExtra(
                        android.os.BatteryManager.EXTRA_STATUS, -1);
                if (level < 0 || scale <= 0) return "-1|0";
                int pct = Math.round(level * 100f / scale);
                boolean charging = status
                        == android.os.BatteryManager.BATTERY_STATUS_CHARGING
                        || status
                        == android.os.BatteryManager.BATTERY_STATUS_FULL;
                return pct + "|" + (charging ? "1" : "0");
            } catch (Exception e) {
                return "-1|0";
            }
        }

        /**
         * SIMULAÇÃO (2.10): em ~3 segundos dispara a notificação de
         * chegada de teste (vibração + toque), igual à real. Tocar nela
         * abre as telas falsas do confirmador — nunca o iFood de verdade.
         */
        @JavascriptInterface
        public void startSimulation(String locator, String code) {
            runOnUiThread(() -> {
                Toast.makeText(MainActivity.this,
                        "🧪 Simulação: a janela de chegada abre na tela "
                                + "em 3 segundos, tocando em looping!",
                        Toast.LENGTH_LONG).show();
                Prefs.addAutoLog(MainActivity.this,
                        "simulação com localizador: janela abre em 3s");
                new Handler(Looper.getMainLooper()).postDelayed(
                        () -> postSimulationNotification(locator, code), 3000);
            });
        }

        /** Plano B da simulação: abrir as telas falsas direto. */
        @JavascriptInterface
        public void openSimulation(String locator, String code) {
            runOnUiThread(() -> openSimulationActivity(locator, code));
        }

        /**
         * SIMULAÇÃO sem localizador (manual/WhatsApp): em ~3 segundos
         * dispara a mesma chamada de chegada em looping, abrindo a
         * janela com "Entreguei — confirmar" e "Não consegui falar
         * com o cliente". Não mexe na fila real.
         */
        @JavascriptInterface
        public void startSimulationNoLocator() {
            runOnUiThread(() -> {
                Toast.makeText(MainActivity.this,
                        "🧪 Simulação sem localizador: a janela de chegada "
                                + "abre na tela em 3 segundos, tocando em looping!",
                        Toast.LENGTH_LONG).show();
                Prefs.addAutoLog(MainActivity.this,
                        "simulação sem localizador: janela abre em 3s");
                new Handler(Looper.getMainLooper()).postDelayed(
                        MainActivity.this::postSimulationNoLocatorNotification, 3000);
            });
        }

        /** Plano B: abrir a janela de chegada da simulação direto. */
        @JavascriptInterface
        public void openSimulationNoLocator() {
            runOnUiThread(MainActivity.this::openSimulationNoLocatorActivity);
        }

        /**
         * SIMULAÇÃO DE ROTA (1.26): agenda a janela de chegada para
         * voltar sozinha por cima do Google Maps em ~8 segundos,
         * como se tivesse chegado na parada de teste. A página só
         * chama sem entrega real pendente.
         */
        @JavascriptInterface
        public boolean scheduleSimulationRouteArrival(int step, String address,
                                                      String neighborhood,
                                                      String city) {
            try {
                ArrivalService.startSimulationRouteAlert(
                        MainActivity.this, step, address, neighborhood, city);
                return true;
            } catch (Exception e) {
                Prefs.addAutoLog(MainActivity.this,
                        "simulação de rota: falha ao agendar retorno ("
                                + e + ")");
                return false;
            }
        }

        @JavascriptInterface
        public void cancelSimulationRouteArrival() {
            ArrivalService.cancelSimulationRoute(MainActivity.this);
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        instance = this;
        // Primeiros passos (1.33): quem instala — ou atualiza com algo
        // desligado, ex. automação após reinstalar — vê o tutorial com
        // ✅ verdinho item por item antes dos popups soltos de permissão.
        boolean showTutorial = TutorialActivity.shouldShow(this);
        if (showTutorial) {
            startActivity(new Intent(this, TutorialActivity.class));
        } else {
            requestNeededPermissions();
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

        handleConfirmedIntent(getIntent());

        // Auto-update da parte nativa (silencioso se não houver versão nova).
        Updater.check(this);

        // Uma vez só: oferece liberar a bateria sem restrições.
        // Com o tutorial aberto, a bateria é item dele — sem popup por cima.
        if (!showTutorial) Battery.maybeAskOnce(this);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleConfirmedIntent(intent);
    }

    private void openSimulationActivity(String locator, String code) {
        try {
            Intent i = new Intent(this, SimulationActivity.class);
            i.putExtra(SimulationActivity.EXTRA_LOCATOR, locator);
            i.putExtra(SimulationActivity.EXTRA_CODE, code);
            startActivity(i);
        } catch (Exception ignored) {
        }
    }

    /** Notificação de chegada da SIMULAÇÃO (2.12): mesmo alerta em
     *  LOOPING da chegada real (som mensagempush + vibração + tela por
     *  cima do bloqueio), com destino nas telas falsas. Para ao concluir
     *  a simulação. Sem permissão de notificação, abre direto. */
    private void postSimulationNotification(String locator, String code) {
        try {
            NotificationManager nm = (NotificationManager)
                    getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null || !nm.areNotificationsEnabled()) {
                Toast.makeText(this,
                        "Notificações desligadas — abrindo a simulação direto.",
                        Toast.LENGTH_LONG).show();
                openSimulationActivity(locator, code);
                return;
            }
            ArrivalService.startSimulationAlert(this, locator, code);
            // Com o app aberto e a tela desbloqueada, o Android mostra
            // só a notificação suspensa em vez de abrir a janela pelo
            // full-screen intent (foi o que o Diego viu na simulação
            // manual em 25/12/2026). Abrir a janela direto garante que
            // ele veja a chamada com os botões; singleTop evita duplicar
            // se o full-screen intent também disparar.
            openSimulationArrivalActivity(locator, code);
        } catch (Exception e) {
            Prefs.addAutoLog(this,
                    "simulação: falha ao disparar alerta (" + e + "); abrindo direto");
            openSimulationActivity(locator, code);
        }
    }

    private void openSimulationArrivalActivity(String locator, String code) {
        try {
            Intent i = new Intent(this, ArrivalAlertActivity.class);
            i.putExtra(ArrivalAlertActivity.EXTRA_SIMULATION, true);
            i.putExtra(ArrivalAlertActivity.EXTRA_LOCATOR, locator);
            i.putExtra(ArrivalAlertActivity.EXTRA_CODE, code);
            i.putExtra(ArrivalAlertActivity.EXTRA_ADDRESS,
                    "Rua da Simulação, 123 - Maringá, PR — Centro");
            i.putExtra(ArrivalAlertActivity.EXTRA_CUSTOMER_NAME,
                    "Cliente da Simulação");
            i.putExtra(ArrivalAlertActivity.EXTRA_NEIGHBORHOOD, "Centro");
            i.putExtra(ArrivalAlertActivity.EXTRA_CITY, "Maringá, PR");
            startActivity(i);
            Prefs.addAutoLog(this, "simulação: janela de chegada aberta na tela");
        } catch (Exception e) {
            Prefs.addAutoLog(this,
                    "simulação: FALHA ao abrir a janela de chegada (" + e + ")");
            Toast.makeText(this,
                    "Não consegui abrir a janela da simulação. "
                            + "Toque no botão de abrir direto na aba Mais.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void openSimulationNoLocatorActivity() {
        try {
            Intent i = new Intent(this, ArrivalAlertActivity.class);
            i.putExtra(ArrivalAlertActivity.EXTRA_SIMULATION, true);
            i.putExtra(ArrivalAlertActivity.EXTRA_ADDRESS,
                    "Rua da Simulação, 123 - Maringá, PR — Centro");
            i.putExtra(ArrivalAlertActivity.EXTRA_CUSTOMER_NAME,
                    "Cliente da Simulação");
            i.putExtra(ArrivalAlertActivity.EXTRA_NEIGHBORHOOD, "Centro");
            i.putExtra(ArrivalAlertActivity.EXTRA_CITY, "Maringá, PR");
            startActivity(i);
            Prefs.addAutoLog(this,
                    "simulação sem localizador: janela de chegada aberta na tela");
        } catch (Exception e) {
            Prefs.addAutoLog(this, "simulação sem localizador: FALHA ao abrir "
                    + "a janela de chegada (" + e + ")");
            Toast.makeText(this,
                    "Não consegui abrir a janela da simulação. "
                            + "Toque no botão de abrir direto na aba Mais.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void postSimulationNoLocatorNotification() {
        try {
            NotificationManager nm = (NotificationManager)
                    getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm == null || !nm.areNotificationsEnabled()) {
                Toast.makeText(this,
                        "Notificações desligadas — abrindo a simulação direto.",
                        Toast.LENGTH_LONG).show();
                openSimulationNoLocatorActivity();
                return;
            }
            ArrivalService.startSimulationNoLocatorAlert(this);
            // Idem à simulação com localizador: abrir a janela direto,
            // porque com a tela desbloqueada o full-screen intent vira
            // só notificação suspensa e o Diego não via a simulação.
            openSimulationNoLocatorActivity();
        } catch (Exception e) {
            Prefs.addAutoLog(this, "simulação sem localizador: falha ao "
                    + "disparar alerta (" + e + "); abrindo direto");
            openSimulationNoLocatorActivity();
        }
    }

    /** Confirmação concluída no iFood: avisa a página para baixar a
     *  entrega da fila e deixar a próxima pronta (com tentativas, caso a
     *  página ainda esteja carregando). */
    private void handleConfirmedIntent(Intent intent) {
        if (intent == null) return;
        String simNoCode = intent.getStringExtra(EXTRA_SIMULATION_NO_CODE);
        if (simNoCode != null && !simNoCode.isEmpty()) {
            intent.removeExtra(EXTRA_SIMULATION_NO_CODE);
            injectSimulationNoCode(simNoCode, 0);
        }
        String sim = intent.getStringExtra(EXTRA_SIMULATION_CONFIRMED);
        if (sim != null && !sim.isEmpty()) {
            intent.removeExtra(EXTRA_SIMULATION_CONFIRMED);
            injectSimulationConfirmed(sim, 0);
        }
        String noCode = intent.getStringExtra(EXTRA_NO_CODE_LOCATOR);
        if (noCode != null && !noCode.isEmpty()) {
            intent.removeExtra(EXTRA_NO_CODE_LOCATOR);
            injectNoCode(noCode, 0);
        }
        if (intent.getBooleanExtra(EXTRA_SIMULATION_NO_LOCATOR_CONFIRMED, false)) {
            intent.removeExtra(EXTRA_SIMULATION_NO_LOCATOR_CONFIRMED);
            ArrivalService.silenceAlert(this);
            injectSimulationNoLocatorConfirmed(0);
        }
        if (intent.hasExtra(EXTRA_SIMULATION_ROUTE_STEP)) {
            int routeStep = intent.getIntExtra(EXTRA_SIMULATION_ROUTE_STEP, -1);
            intent.removeExtra(EXTRA_SIMULATION_ROUTE_STEP);
            ArrivalService.silenceAlert(this);
            injectSimulationRouteConfirmed(routeStep, 0);
        }
        if (intent.getBooleanExtra(EXTRA_SIMULATION_ROUTE_CANCELLED, false)) {
            intent.removeExtra(EXTRA_SIMULATION_ROUTE_CANCELLED);
            injectSimulationRouteCancelled(0);
        }
        String confirmDeliveryId = intent.getStringExtra(EXTRA_CONFIRM_DELIVERY_ID);
        if (confirmDeliveryId != null && !confirmDeliveryId.isEmpty()) {
            intent.removeExtra(EXTRA_CONFIRM_DELIVERY_ID);
            ArrivalService.silenceAlert(this);
            injectConfirmDelivery(confirmDeliveryId, 0);
        }
        String locator = intent.getStringExtra(EXTRA_CONFIRMED_LOCATOR);
        if (locator == null || locator.isEmpty()) return;
        intent.removeExtra(EXTRA_CONFIRMED_LOCATOR);
        injectConfirmed(locator, 0);
    }

    private void injectSimulationNoLocatorConfirmed(int attempt) {
        if (webView == null || attempt > 12) return;
        webView.evaluateJavascript(
                "(function(){try{if(!window.__simulationNoLocatorConfirmed)return false;"
                        + "return window.__simulationNoLocatorConfirmed();}"
                        + "catch(e){try{logError('simulacao-sem-localizador',e);}catch(_){}"
                        + "return true;}})()",
                value -> {
                    if (!"true".equals(value)) {
                        webView.postDelayed(
                                () -> injectSimulationNoLocatorConfirmed(attempt + 1),
                                1000);
                    }
                });
    }

    private void injectSimulationRouteConfirmed(int step, int attempt) {
        if (webView == null || attempt > 12) return;
        webView.evaluateJavascript(
                "(function(){try{if(!window.__simulationRouteConfirmed)return false;"
                        + "return window.__simulationRouteConfirmed(" + step + ");}"
                        + "catch(e){try{logError('simulacao-rota-confirmada',e);}catch(_){}"
                        + "return true;}})()",
                value -> {
                    if (!"true".equals(value)) {
                        webView.postDelayed(
                                () -> injectSimulationRouteConfirmed(step, attempt + 1),
                                1000);
                    }
                });
    }

    private void injectSimulationRouteCancelled(int attempt) {
        if (webView == null || attempt > 12) return;
        webView.evaluateJavascript(
                "(function(){try{if(!window.__simulationRouteCancelled)return false;"
                        + "return window.__simulationRouteCancelled();}"
                        + "catch(e){try{logError('simulacao-rota-cancelada',e);}catch(_){}"
                        + "return true;}})()",
                value -> {
                    if (!"true".equals(value)) {
                        webView.postDelayed(
                                () -> injectSimulationRouteCancelled(attempt + 1),
                                1000);
                    }
                });
    }

    private void injectConfirmDelivery(String deliveryId, int attempt) {
        if (webView == null || attempt > 12) return;
        String safe = deliveryId.replaceAll("[^A-Za-z0-9-]", "");
        webView.evaluateJavascript(
                "(function(){try{if(!window.__nativeConfirmDelivery)return false;"
                        + "return window.__nativeConfirmDelivery('" + safe + "');}"
                        + "catch(e){try{logError('native-confirm-delivery',e);}catch(_){}"
                        + "return true;}})()",
                value -> {
                    if (!"true".equals(value)) {
                        webView.postDelayed(
                                () -> injectConfirmDelivery(deliveryId, attempt + 1),
                                1000);
                    }
                });
    }

    private void injectSimulationConfirmed(String locator, int attempt) {
        if (webView == null || attempt > 12) return;
        String digits = locator.replaceAll("\\D", "");
        webView.evaluateJavascript(
                "(function(){try{if(!window.__simulationConfirmed)return false;"
                        + "window.__simulationConfirmed('" + digits + "');return true;}"
                        + "catch(e){try{logError('simulacao-confirmada',e);}catch(_){}"
                        + "return true;}})()",
                value -> {
                    if (!"true".equals(value)) {
                        webView.postDelayed(
                                () -> injectSimulationConfirmed(locator, attempt + 1),
                                1000);
                    }
                });
    }

    private void injectSimulationNoCode(String locator, int attempt) {
        if (webView == null || attempt > 12) return;
        String digits = locator.replaceAll("\\D", "");
        webView.evaluateJavascript(
                "(function(){try{if(!window.__simulationNoCode)return false;"
                        + "return window.__simulationNoCode('" + digits + "');}"
                        + "catch(e){try{logError('simulacao-sem-codigo',e);}catch(_){}"
                        + "return true;}})()",
                value -> {
                    if (!"true".equals(value)) {
                        webView.postDelayed(
                                () -> injectSimulationNoCode(locator, attempt + 1),
                                1000);
                    }
                });
    }

    private void injectNoCode(String locator, int attempt) {
        if (webView == null || attempt > 12) return;
        String digits = locator.replaceAll("\\D", "");
        webView.evaluateJavascript(
                "(function(){try{if(!window.__nativeNoCode)return false;"
                        + "return window.__nativeNoCode('" + digits + "');}"
                        + "catch(e){try{logError('native-sem-codigo',e);}catch(_){}"
                        + "return true;}})()",
                value -> {
                    if (!"true".equals(value)) {
                        webView.postDelayed(
                                () -> injectNoCode(locator, attempt + 1),
                                1000);
                    }
                });
    }

    private void injectConfirmed(String locator, int attempt) {
        if (webView == null || attempt > 12) return;
        String digits = locator.replaceAll("\\D", "");
        webView.evaluateJavascript(
                "(function(){try{if(!window.__nativeConfirmed)return false;"
                        + "window.__nativeConfirmed('" + digits + "');return true;}"
                        + "catch(e){try{logError('native-confirmed',e);}catch(_){}"
                        + "return true;}})()",
                value -> {
                    if (!"true".equals(value)) {
                        webView.postDelayed(() -> injectConfirmed(locator, attempt + 1), 1000);
                    }
                });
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
    protected void onResume() {
        super.onResume();
        if (webView != null) webView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        CookieManager.getInstance().flush();
        // Bateria (1.33): com o Maps na frente ou a tela bloqueada, a
        // página dorme — sem vigia de sessão/dia rodando atrás. Ao
        // voltar, retoma e os vigias conferem na hora (visibility).
        if (webView != null) webView.onPause();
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
