package com.confirmaiboy.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.os.VibrationEffect;
import android.os.Vibrator;

/**
 * Acompanhamento de chegada + alerta em looping (2.12, igual ao AgendaFio
 * a pedido do Diego): ao iniciar a rota, vigia a localização; a ~80 m do
 * destino dispara notificação fixa com voz própria "Confirma aí, boy!" EM LOOPING
 * + vibração, com tela de chegada por cima da tela bloqueada
 * (full-screen intent). Tocar abre o fluxo de confirmação (iFood já com
 * o localizador preenchido); ao tocar em "Confirmar agora" o looping
 * corta na hora (2.14, pedido do Diego), sem continuar tocando enquanto
 * ele digita os 4 dígitos. Também para ao remover/parar na mão, com
 * trava de segurança de 30 min. Na simulação é o mesmo mecanismo, com
 * destino nas telas falsas. O código de 4 dígitos do
 * cliente nunca é preenchido, lido nem guardado.
 */
public class ArrivalService extends Service implements LocationListener {
    public static final String ACTION_START = "com.confirmaiboy.app.START_ARRIVAL";
    public static final String ACTION_STOP = "com.confirmaiboy.app.STOP_ARRIVAL";
    public static final String ACTION_SIMULATION = "com.confirmaiboy.app.SIMULATION_ARRIVAL";
    public static final String ACTION_SIMULATION_ROUTE =
            "com.confirmaiboy.app.SIMULATION_ROUTE_ARRIVAL";
    public static final String EXTRA_LAT = "lat";
    public static final String EXTRA_LON = "lon";
    public static final String EXTRA_LOCATOR = "locator";
    public static final String EXTRA_ADDRESS = "address";
    public static final String EXTRA_CODE = "code";
    public static final String EXTRA_CUSTOMER_NAME = "customer_name";
    public static final String EXTRA_NEIGHBORHOOD = "neighborhood";
    public static final String EXTRA_CITY = "city";
    public static final String EXTRA_DELIVERY_ID = "delivery_id";
    public static final String EXTRA_RESTAURANT_PHONE = "restaurant_phone";
    public static final String EXTRA_ROUTE_STEP = "route_step";
    public static final String EXTRA_ROUTE_DELAY_MS = "route_delay_ms";

    private static final String CHANNEL_ID = "acompanhamento";
    // Canal novo: o antigo ("chegada") já criado no aparelho não aceita
    // mudar som/vibração/visibilidade — no looping o som é do
    // MediaPlayer, não do canal.
    private static final String ARRIVAL_CHANNEL_ID = "chegada_loop_v2";
    private static final int NOTIF_ID = 42;
    private static final int ARRIVAL_NOTIF_ID = 43;
    private static final long[] ARRIVAL_VIBRATION = {0, 400, 200, 400, 1000};
    private static final float ARRIVAL_RADIUS_M = 80f;
    private static final float MAX_ACCURACY_M = 60f;
    private static final long TIMEOUT_MS = 2L * 60 * 60 * 1000;
    private static final long ALERT_SAFETY_MS = 30L * 60 * 1000;

    private static ArrivalService instance;

    private LocationManager locationManager;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private double destLat, destLon;
    private String locator;
    private String address;
    private String customerName;
    private String neighborhood;
    private String city;
    private String deliveryId;
    private String restaurantPhone;
    private String simCode;
    private boolean simulation;
    private boolean simulationRoute;
    private int routeStep;
    private boolean arrived;
    private boolean alerting;
    private MediaPlayer player;
    private Vibrator vibrator;
    private PowerManager.WakeLock wakeLock;

    public static void start(Context c, double lat, double lon, String locator) {
        start(c, lat, lon, locator, null);
    }

    public static void start(Context c, double lat, double lon, String locator,
                             String address) {
        start(c, lat, lon, locator, address, null, null, null, null, null);
    }

    public static void start(Context c, double lat, double lon, String locator,
                             String address, String customerName,
                             String neighborhood, String city,
                             String deliveryId, String restaurantPhone) {
        Intent i = new Intent(c, ArrivalService.class);
        i.setAction(ACTION_START);
        i.putExtra(EXTRA_LAT, lat);
        i.putExtra(EXTRA_LON, lon);
        i.putExtra(EXTRA_LOCATOR, locator);
        i.putExtra(EXTRA_ADDRESS, address);
        i.putExtra(EXTRA_CUSTOMER_NAME, customerName);
        i.putExtra(EXTRA_NEIGHBORHOOD, neighborhood);
        i.putExtra(EXTRA_CITY, city);
        i.putExtra(EXTRA_DELIVERY_ID, deliveryId);
        i.putExtra(EXTRA_RESTAURANT_PHONE, restaurantPhone);
        if (Build.VERSION.SDK_INT >= 26) c.startForegroundService(i);
        else c.startService(i);
    }

    /** Simulação: mesmo alerta em looping, destino nas telas falsas. */
    public static void startSimulationAlert(Context c, String locator, String code) {
        Intent i = new Intent(c, ArrivalService.class);
        i.setAction(ACTION_SIMULATION);
        i.putExtra(EXTRA_LOCATOR, locator);
        i.putExtra(EXTRA_CODE, code);
        if (Build.VERSION.SDK_INT >= 26) c.startForegroundService(i);
        else c.startService(i);
    }

    /** Simulação sem localizador: mesmo alerta, janela de chegada manual. */
    public static void startSimulationNoLocatorAlert(Context c) {
        Intent i = new Intent(c, ArrivalService.class);
        i.setAction(ACTION_SIMULATION);
        i.putExtra(EXTRA_LOCATOR, "");
        i.putExtra(EXTRA_CODE, "");
        if (Build.VERSION.SDK_INT >= 26) c.startForegroundService(i);
        else c.startService(i);
    }

    /**
     * Simulação de rota (1.26): o Maps abre com as paradas de teste e,
     * depois de alguns segundos, este serviço dispara a mesma janela
     * de chegada por cima do Maps — como se o boy tivesse chegado —
     * para ele confirmar ali, sem voltar ao app na mão. Serviço em
     * primeiro plano + full-screen intent porque iniciar uma tela
     * direto de segundo plano é bloqueado pelo Android. Não toca na
     * fila real; a página só agenda se não houver entrega de verdade
     * pendente, para nunca atropelar um acompanhamento real.
     */
    public static void startSimulationRouteAlert(Context c, int step,
                                                 String address,
                                                 String neighborhood,
                                                 String city) {
        Intent i = new Intent(c, ArrivalService.class);
        i.setAction(ACTION_SIMULATION_ROUTE);
        i.putExtra(EXTRA_ROUTE_STEP, step);
        i.putExtra(EXTRA_ADDRESS, address);
        i.putExtra(EXTRA_NEIGHBORHOOD, neighborhood);
        i.putExtra(EXTRA_CITY, city);
        i.putExtra(EXTRA_ROUTE_DELAY_MS, 8000L);
        if (Build.VERSION.SDK_INT >= 26) c.startForegroundService(i);
        else c.startService(i);
    }

    /** Cancela só a simulação de rota pendente/em alerta. Se o
     *  serviço estiver em outro fluxo, não mexe em nada. */
    public static void cancelSimulationRoute(Context c) {
        ArrivalService s = instance;
        if (s != null && s.simulationRoute) {
            s.handler.post(s::stopAll);
            Prefs.addAutoLog(c, "simulação de rota cancelada");
        }
    }

    /** Corta o looping NA HORA ao tocar em "Confirmar agora" (2.14):
     *  som, vibração e notificação param antes de abrir o confirmador,
     *  sem tocar enquanto o boy digita os 4 dígitos. Direto na
     *  instância (thread principal) para não esperar fila de handler. */
    public static void silenceAlert(Context c) {
        ArrivalService s = instance;
        if (s != null) {
            Prefs.addAutoLog(c, "confirmar tocado; looping cortado na hora");
            s.stopAll();
            return;
        }
        try {
            NotificationManager nm = (NotificationManager)
                    c.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) nm.cancel(ARRIVAL_NOTIF_ID);
        } catch (Exception ignored) {}
    }

    /** Para acompanhamento E looping (confirmou, baixou da fila, removeu
     *  ou parou na mão). Direto na instância quando ela existe: iniciar
     *  serviço em segundo plano pode ser recusado pelo Android. */
    public static void stop(Context c) {
        ArrivalService s = instance;
        if (s != null) {
            s.handler.post(s::stopAll);
            return;
        }
        try {
            Intent i = new Intent(c, ArrivalService.class);
            i.setAction(ACTION_STOP);
            c.startService(i);
        } catch (Exception ignored) {
        }
        try {
            NotificationManager nm = (NotificationManager)
                    c.getSystemService(Context.NOTIFICATION_SERVICE);
            if (nm != null) nm.cancel(ARRIVAL_NOTIF_ID);
        } catch (Exception ignored) {}
    }

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String action = intent != null ? intent.getAction() : null;
        if (action == null) {
            // Reinício pelo Android sem destino guardado: não fica
            // serviço fantasma acordado gastando bateria (1.33).
            stopAll();
            return START_NOT_STICKY;
        }
        if (ACTION_STOP.equals(action)) {
            stopAll();
            return START_NOT_STICKY;
        }
        if (ACTION_SIMULATION_ROUTE.equals(action)) {
            stopLoopingAlert();
            if (locationManager != null) {
                try { locationManager.removeUpdates(this); } catch (Exception ignored) {}
            }
            simulation = true;
            simulationRoute = true;
            routeStep = Math.max(0, Math.min(1,
                    intent.getIntExtra(EXTRA_ROUTE_STEP, 0)));
            locator = "";
            simCode = "";
            address = intent.getStringExtra(EXTRA_ADDRESS);
            customerName = "Cliente de teste " + (routeStep + 1);
            neighborhood = intent.getStringExtra(EXTRA_NEIGHBORHOOD);
            city = intent.getStringExtra(EXTRA_CITY);
            deliveryId = null;
            restaurantPhone = null;
            arrived = false;
            long delay = intent.getLongExtra(EXTRA_ROUTE_DELAY_MS, 8000L);
            if (delay < 1000L) delay = 1000L;
            startForegroundSafe(NOTIF_ID,
                    buildSimulationRouteWaitingNotification(delay));
            handler.removeCallbacksAndMessages(null);
            handler.postDelayed(this::triggerSimulationRouteArrival, delay);
            Prefs.addAutoLog(this, "simulação de rota: janela de chegada "
                    + "volta sozinha em " + (delay / 1000) + "s (entrega "
                    + (routeStep + 1) + " de 2)");
            return START_STICKY;
        }
        if (ACTION_SIMULATION.equals(action)) {
            simulation = true;
            simulationRoute = false;
            locator = intent.getStringExtra(EXTRA_LOCATOR);
            simCode = intent.getStringExtra(EXTRA_CODE);
            address = "Rua da Simulação, 123 - Maringá, PR — Centro";
            customerName = "Cliente da Simulação";
            neighborhood = "Centro";
            city = "Maringá, PR";
            deliveryId = null;
            restaurantPhone = null;
            arrived = true;
            startForegroundSafe(ARRIVAL_NOTIF_ID, buildArrivalNotification());
            startLoopingAlert();
            wakeScreen();
            handler.removeCallbacksAndMessages(null);
            handler.postDelayed(this::stopAll, ALERT_SAFETY_MS);
            Prefs.addAutoLog(this, hasLocator()
                    ? "simulação com localizador: alerta em looping disparado"
                    : "simulação sem localizador: alerta em looping disparado");
            return START_STICKY;
        }
        if (ACTION_START.equals(action)) {
            stopLoopingAlert();
            simulation = false;
            simulationRoute = false;
            simCode = null;
            destLat = intent.getDoubleExtra(EXTRA_LAT, 0);
            destLon = intent.getDoubleExtra(EXTRA_LON, 0);
            locator = intent.getStringExtra(EXTRA_LOCATOR);
            address = intent.getStringExtra(EXTRA_ADDRESS);
            customerName = intent.getStringExtra(EXTRA_CUSTOMER_NAME);
            neighborhood = intent.getStringExtra(EXTRA_NEIGHBORHOOD);
            city = intent.getStringExtra(EXTRA_CITY);
            deliveryId = intent.getStringExtra(EXTRA_DELIVERY_ID);
            restaurantPhone = intent.getStringExtra(EXTRA_RESTAURANT_PHONE);
            arrived = false;
            Prefs.setDestination(this, destLat, destLon, locator);
            startForegroundWithNotification();
            startLocationUpdates();
            handler.removeCallbacksAndMessages(null);
            handler.postDelayed(this::stopAll, TIMEOUT_MS);
        }
        return START_STICKY;
    }

    /** Enquanto o Maps está na tela: aviso discreto de que a janela
     *  de chegada da simulação volta sozinha em poucos segundos. */
    private Notification buildSimulationRouteWaitingNotification(long delayMs) {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26 && nm != null
                && nm.getNotificationChannel(CHANNEL_ID) == null) {
            NotificationChannel ch = new NotificationChannel(CHANNEL_ID,
                    "Acompanhamento de entrega", NotificationManager.IMPORTANCE_LOW);
            ch.setDescription("Avisa quando você chegar no cliente");
            nm.createNotificationChannel(ch);
        }
        Intent openApp = new Intent(this, MainActivity.class);
        openApp.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent contentPi = PendingIntent.getActivity(this, 47, openApp,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Intent stopIntent = new Intent(this, ArrivalService.class);
        stopIntent.setAction(ACTION_STOP);
        PendingIntent stopPi = PendingIntent.getService(this, 48, stopIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, CHANNEL_ID)
                : new Notification.Builder(this);
        return b.setSmallIcon(android.R.drawable.ic_dialog_map)
                .setContentTitle("🧪 Simulação de rota — entrega "
                        + (routeStep + 1) + " de 2")
                .setContentText("Google Maps aberto. Em "
                        + Math.max(1, delayMs / 1000)
                        + " segundos a janela de confirmação volta sozinha.")
                .setOngoing(true)
                .setContentIntent(contentPi)
                .addAction(android.R.drawable.ic_menu_close_clear_cancel,
                        "Cancelar simulação", stopPi)
                .build();
    }

    /** "Chegou" na parada de teste: mesmo alerta em looping e mesma
     *  janela de chegada do fluxo real, por cima do Google Maps. */
    private void triggerSimulationRouteArrival() {
        if (!simulationRoute || arrived) return;
        arrived = true;
        startForegroundSafe(ARRIVAL_NOTIF_ID, buildArrivalNotification());
        NotificationManager nm = (NotificationManager)
                getSystemService(NOTIFICATION_SERVICE);
        try {
            if (nm != null) nm.notify(ARRIVAL_NOTIF_ID, buildArrivalNotification());
        } catch (Exception ignored) {}
        startLoopingAlert();
        wakeScreen();
        handler.removeCallbacksAndMessages(null);
        handler.postDelayed(this::stopAll, ALERT_SAFETY_MS);
        Prefs.addAutoLog(this, "simulação de rota: janela de chegada "
                + "aberta sozinha por cima do Maps (entrega "
                + (routeStep + 1) + " de 2)");
    }

    private void startForegroundSafe(int id, Notification n) {
        if (Build.VERSION.SDK_INT >= 34) {
            try {
                startForeground(id, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
                return;
            } catch (Exception ignored) {}
            try {
                startForeground(id, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION);
                return;
            } catch (Exception ignored) {}
        }
        try {
            startForeground(id, n);
        } catch (Exception ignored) {}
    }

    private void startForegroundWithNotification() {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26 && nm != null) {
            NotificationChannel ch = new NotificationChannel(CHANNEL_ID,
                    "Acompanhamento de entrega", NotificationManager.IMPORTANCE_LOW);
            ch.setDescription("Avisa quando você chegar no cliente");
            nm.createNotificationChannel(ch);
        }
        Intent openApp = new Intent(this, SettingsActivity.class);
        openApp.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        PendingIntent contentPi = PendingIntent.getActivity(this, 1, openApp,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Intent stopIntent = new Intent(this, ArrivalService.class);
        stopIntent.setAction(ACTION_STOP);
        PendingIntent stopPi = PendingIntent.getService(this, 2, stopIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, CHANNEL_ID)
                : new Notification.Builder(this);
        Notification n = b
                .setSmallIcon(android.R.drawable.ic_dialog_map)
                .setContentTitle("ConfirmAí, Boy! acompanhando sua entrega")
                .setContentText("Ao chegar, toca em looping; ao tocar em Confirmar agora, o som corta na hora.")
                .setOngoing(true)
                .setContentIntent(contentPi)
                .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Parar", stopPi)
                .build();
        if (Build.VERSION.SDK_INT >= 34) {
            try {
                startForeground(NOTIF_ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION);
                return;
            } catch (Exception ignored) {}
        }
        startForegroundSafe(NOTIF_ID, n);
    }

    // Economia de bateria (1.33, relato do Diego: app puxando muita
    // bateria no turno): GPS de 5 em 5 s a rota inteira era o vilão.
    // Agora o ritmo acompanha a distância: longe, confere de vez em
    // quando; perto do cliente, volta ao ritmo fino de sempre para a
    // chamada disparar nos ~80 m sem atraso. A rede (torre/Wi-Fi) só
    // entra perto, onde ajuda no meio dos prédios.
    // Faixas: 0 longe (>2 km) 45 s/75 m · 1 (>800 m) 20 s/40 m ·
    // 2 (>250 m) 8 s/15 m · 3 perto 5 s/10 m (igual a antes).
    private int gpsBand = -1;

    private static int bandForDistance(float meters) {
        if (meters > 2000f) return 0;
        if (meters > 800f) return 1;
        if (meters > 250f) return 2;
        return 3;
    }

    private void applyGpsBand(int band) {
        if (band == gpsBand || locationManager == null) return;
        gpsBand = band;
        long minTime; float minDist;
        switch (band) {
            case 0: minTime = 45000; minDist = 75f; break;
            case 1: minTime = 20000; minDist = 40f; break;
            case 2: minTime = 8000; minDist = 15f; break;
            default: minTime = 5000; minDist = 10f; break;
        }
        try { locationManager.removeUpdates(this); } catch (Exception ignored) {}
        boolean gpsOn = false;
        try {
            gpsOn = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
        } catch (Exception ignored) {}
        try {
            locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER, minTime, minDist, this,
                    Looper.getMainLooper());
        } catch (Exception ignored) {}
        // Rede só perto do destino (ou sem GPS): longe, ela só
        // acordava o rádio sem melhorar a chegada.
        if (band == 3 || !gpsOn) {
            try {
                locationManager.requestLocationUpdates(
                        LocationManager.NETWORK_PROVIDER, minTime, minDist, this,
                        Looper.getMainLooper());
            } catch (Exception ignored) {}
        }
    }

    private void startLocationUpdates() {
        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
        if (locationManager == null) return;
        if (checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED
                && checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            stopAll();
            return;
        }
        gpsBand = -1;
        // Primeira faixa pela última posição conhecida; sem ela,
        // começa no ritmo médio e ajusta na primeira leitura.
        int band = 1;
        try {
            Location last = locationManager.getLastKnownLocation(
                    LocationManager.GPS_PROVIDER);
            if (last == null) last = locationManager.getLastKnownLocation(
                    LocationManager.NETWORK_PROVIDER);
            if (last != null) {
                float[] r = new float[1];
                Location.distanceBetween(last.getLatitude(), last.getLongitude(),
                        destLat, destLon, r);
                band = bandForDistance(r[0]);
            }
        } catch (Exception ignored) {}
        applyGpsBand(band);
    }

    @Override
    public void onLocationChanged(Location location) {
        if (arrived || location == null) return;
        float[] result = new float[1];
        Location.distanceBetween(location.getLatitude(), location.getLongitude(),
                destLat, destLon, result);
        // Ajusta o ritmo mesmo com leitura imprecisa (longe, basta
        // saber a faixa); a chegada continua exigindo precisão boa.
        applyGpsBand(bandForDistance(result[0]));
        if (location.hasAccuracy() && location.getAccuracy() > MAX_ACCURACY_M) return;
        if (result[0] <= ARRIVAL_RADIUS_M) onArrived();
    }

    private void onArrived() {
        // Uma vez só por entrega: para de vigiar a localização, mas o
        // serviço fica vivo tocando em looping até tocar em confirmar.
        arrived = true;
        if (locator != null) Prefs.setPendingLocator(this, locator);
        if (locationManager != null) {
            try { locationManager.removeUpdates(this); } catch (Exception ignored) {}
        }
        Prefs.clearDestination(this);
        handler.removeCallbacksAndMessages(null);
        handler.postDelayed(this::stopAll, ALERT_SAFETY_MS);
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        try {
            if (nm != null) nm.notify(ARRIVAL_NOTIF_ID, buildArrivalNotification());
        } catch (Exception ignored) {}
        startLoopingAlert();
        wakeScreen();
        Prefs.addAutoLog(this, "chegou no destino; alerta em looping até tocar em confirmar");
    }

    /** Voz própria "Confirma aí, boy!" em looping + vibração
     *  em looping, até tocar em confirmar ou parar na mão. */
    private void startLoopingAlert() {
        if (alerting) return;
        alerting = true;
        try {
            PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
            if (pm != null) {
                wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,
                        "confirmaiboy:chegada");
                wakeLock.acquire(ALERT_SAFETY_MS);
            }
        } catch (Exception ignored) {}
        try {
            // Som próprio estilo chamada: voz sintética natural falando
            // "Confirma aí, boy! Confirma aí, boy!" em looping, para o
            // boy já saber que é para confirmar os 4 dígitos (sem usar
            // áudio/marca do iFood). Se o arquivo falhar, cai no toque
            // de alarme do próprio celular (abaixo).
            int resId = getResources().getIdentifier(
                    "confirma_ai_boy", "raw", getPackageName());
            if (resId != 0) player = MediaPlayer.create(this, resId);
            if (player == null) {
                Uri uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
                if (uri == null)
                    uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
                player = new MediaPlayer();
                player.setDataSource(this, uri);
                player.prepare();
            }
            player.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build());
            player.setLooping(true);
            player.start();
        } catch (Exception ignored) {}
        try {
            vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
            if (vibrator != null) {
                if (Build.VERSION.SDK_INT >= 26)
                    vibrator.vibrate(VibrationEffect.createWaveform(ARRIVAL_VIBRATION, 0));
                else
                    vibrator.vibrate(ARRIVAL_VIBRATION, 0);
            }
        } catch (Exception ignored) {}
    }

    private void stopLoopingAlert() {
        alerting = false;
        try {
            if (player != null) { player.stop(); player.release(); }
        } catch (Exception ignored) {}
        player = null;
        try { if (vibrator != null) vibrator.cancel(); } catch (Exception ignored) {}
        try {
            if (wakeLock != null && wakeLock.isHeld()) wakeLock.release();
        } catch (Exception ignored) {}
        wakeLock = null;
    }

    /** Acorda a tela na hora, mesmo se o full-screen intent estiver desligado. */
    @SuppressWarnings("deprecation")
    private void wakeScreen() {
        try {
            PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
            if (pm == null) return;
            PowerManager.WakeLock wl = pm.newWakeLock(
                    PowerManager.SCREEN_BRIGHT_WAKE_LOCK
                            | PowerManager.ACQUIRE_CAUSES_WAKEUP,
                    "confirmaiboy:tela");
            wl.acquire(15_000);
        } catch (Exception ignored) {}
    }

    private boolean hasLocator() {
        return locator != null && locator.replaceAll("\\D", "").length() == 8;
    }

    /** Janela de chegada. {@code silenceOnOpen} só no toque do boy na
     *  notificação: corta o looping e dispensa a notificação, com a
     *  janela na tela. Na abertura automática (full-screen intent na
     *  tela bloqueada) vai sem a marca, para o looping continuar até
     *  ele tocar em confirmar. Request codes diferentes porque os
     *  extras não fazem parte da identidade do PendingIntent. */
    private PendingIntent alertScreenIntent(boolean silenceOnOpen, int requestCode) {
        Intent i = new Intent(this, ArrivalAlertActivity.class);
        i.putExtra(ArrivalAlertActivity.EXTRA_LOCATOR, locator);
        i.putExtra(ArrivalAlertActivity.EXTRA_ADDRESS, address);
        i.putExtra(ArrivalAlertActivity.EXTRA_SIMULATION, simulation);
        i.putExtra(ArrivalAlertActivity.EXTRA_SIMULATION_ROUTE, simulationRoute);
        i.putExtra(ArrivalAlertActivity.EXTRA_ROUTE_STEP, routeStep);
        i.putExtra(ArrivalAlertActivity.EXTRA_CODE, simCode);
        i.putExtra(ArrivalAlertActivity.EXTRA_CUSTOMER_NAME, customerName);
        i.putExtra(ArrivalAlertActivity.EXTRA_NEIGHBORHOOD, neighborhood);
        i.putExtra(ArrivalAlertActivity.EXTRA_CITY, city);
        i.putExtra(ArrivalAlertActivity.EXTRA_DELIVERY_ID, deliveryId);
        i.putExtra(ArrivalAlertActivity.EXTRA_RESTAURANT_PHONE, restaurantPhone);
        i.putExtra(ArrivalAlertActivity.EXTRA_SILENCE_ON_OPEN, silenceOnOpen);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        return PendingIntent.getActivity(this, requestCode, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private PendingIntent confirmIntent() {
        Intent confirm;
        if (simulation) {
            // Na simulação, o botão da notificação abre a janela de
            // chegada (é o que o boy quer testar); confirmar direto
            // pela notificação fazia a simulação "não abrir" e já
            // baixar sem ele ver os botões (relato do Diego, 25/12/2026).
            confirm = new Intent(this, ArrivalAlertActivity.class);
            confirm.putExtra(ArrivalAlertActivity.EXTRA_LOCATOR, locator);
            confirm.putExtra(ArrivalAlertActivity.EXTRA_ADDRESS, address);
            confirm.putExtra(ArrivalAlertActivity.EXTRA_SIMULATION, true);
            confirm.putExtra(ArrivalAlertActivity.EXTRA_SIMULATION_ROUTE,
                    simulationRoute);
            confirm.putExtra(ArrivalAlertActivity.EXTRA_ROUTE_STEP, routeStep);
            confirm.putExtra(ArrivalAlertActivity.EXTRA_CODE, simCode);
            confirm.putExtra(ArrivalAlertActivity.EXTRA_CUSTOMER_NAME, customerName);
            confirm.putExtra(ArrivalAlertActivity.EXTRA_NEIGHBORHOOD, neighborhood);
            confirm.putExtra(ArrivalAlertActivity.EXTRA_CITY, city);
            // Toque do boy: corta o looping na hora (1.15 — antes esse
            // botão só reabria a janela já aberta e o som seguia em
            // loop, como o Diego relatou com captura).
            confirm.putExtra(ArrivalAlertActivity.EXTRA_SILENCE_ON_OPEN, true);
        } else if (!hasLocator()) {
            // Manual/WhatsApp: confirma aqui no app, baixa e vai para a próxima.
            confirm = new Intent(this, MainActivity.class);
            confirm.putExtra(MainActivity.EXTRA_CONFIRM_DELIVERY_ID, deliveryId);
        } else {
            confirm = new Intent(this, ConfirmActivity.class);
            confirm.putExtra(ConfirmActivity.EXTRA_LOCATOR, locator);
        }
        confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        return PendingIntent.getActivity(this, 3, confirm,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    /** Notificação fixa em looping: texto completo na tela bloqueada,
     *  tela de chegada por cima do bloqueio. Tocar em "Confirmar agora"
     *  corta o looping na hora e abre a confirmação. */
    private Notification buildArrivalNotification() {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26 && nm != null
                && nm.getNotificationChannel(ARRIVAL_CHANNEL_ID) == null) {
            NotificationChannel ch = new NotificationChannel(ARRIVAL_CHANNEL_ID,
                    "Chegou no cliente", NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription("Toca em looping até você tocar em Confirmar agora");
            ch.setSound(null, null); // som é do MediaPlayer em loop
            ch.enableVibration(false); // vibração também é manual, em loop
            ch.setBypassDnd(true);
            ch.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
            nm.createNotificationChannel(ch);
        }
        String title = simulation
                ? "🧪 SIMULAÇÃO — Chegou! Toque para confirmar"
                : "🏍️ Chegou! Toque para confirmar";
        String actionText = simulationRoute
                ? "entrega " + (routeStep + 1) + " de 2 de teste. "
                        + (routeStep == 0
                                ? "Confirme aqui: o Google Maps reabre "
                                        + "sozinho para a próxima parada."
                                : "Confirme aqui: a rota encerra sem "
                                        + "reabrir o Google Maps.")
                : hasLocator()
                ? "toque para confirmar o código. "
                        + "Ao tocar em Confirmar agora, o som corta na hora."
                : "entregue e toque em Entreguei — confirmar, "
                        + "ou abra para avisar que não conseguiu falar com o cliente.";
        String text = (address != null && !address.trim().isEmpty())
                ? address.trim() + " — " + actionText
                : "Chegou no cliente — " + actionText;
        Notification.Builder pub = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, ARRIVAL_CHANNEL_ID)
                : new Notification.Builder(this);
        Notification publicVersion = pub
                .setSmallIcon(android.R.drawable.ic_dialog_map)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new Notification.BigTextStyle().bigText(text))
                .build();

        Intent stopIntent = new Intent(this, ArrivalService.class);
        stopIntent.setAction(ACTION_STOP);
        PendingIntent stopPi = PendingIntent.getService(this, 45, stopIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, ARRIVAL_CHANNEL_ID)
                : new Notification.Builder(this);
        Notification n = b
                .setSmallIcon(android.R.drawable.ic_dialog_map)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new Notification.BigTextStyle().bigText(text))
                .setCategory(Notification.CATEGORY_CALL)
                .setPriority(Notification.PRIORITY_MAX)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .setPublicVersion(publicVersion)
                .setOngoing(true)
                .setAutoCancel(false)
                .setContentIntent(alertScreenIntent(true, 46))
                .setFullScreenIntent(alertScreenIntent(false, 44), true)
                .addAction(android.R.drawable.ic_menu_send,
                        simulation ? "Abrir a simulação"
                                : hasLocator() ? "Confirmar agora"
                                : "Entreguei — confirmar",
                        confirmIntent())
                .addAction(android.R.drawable.ic_menu_close_clear_cancel,
                        "Parar o som", stopPi)
                .build();
        n.flags |= Notification.FLAG_INSISTENT;
        return n;
    }

    /** Para tudo: looping, vibração, notificações e acompanhamento. */
    private void stopAll() {
        simulationRoute = false;
        handler.removeCallbacksAndMessages(null);
        stopLoopingAlert();
        if (locationManager != null) {
            try { locationManager.removeUpdates(this); } catch (Exception ignored) {}
        }
        Prefs.clearDestination(this);
        try {
            NotificationManager nm = (NotificationManager)
                    getSystemService(NOTIFICATION_SERVICE);
            if (nm != null) nm.cancel(ARRIVAL_NOTIF_ID);
        } catch (Exception ignored) {}
        try { stopForeground(true); } catch (Exception ignored) {}
        stopSelf();
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        stopLoopingAlert();
        if (locationManager != null) {
            try { locationManager.removeUpdates(this); } catch (Exception ignored) {}
        }
        if (instance == this) instance = null;
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
    @Override public void onStatusChanged(String p, int s, Bundle e) {}
    @Override public void onProviderEnabled(String p) {}
    @Override public void onProviderDisabled(String p) {}
}
