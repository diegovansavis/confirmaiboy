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
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;

/**
 * Acompanhamento de chegada (1.2): ao iniciar a rota no Google Maps, o app
 * vigia a localização; ao entrar num raio de ~80 m do destino, vibra, guarda
 * o localizador como pendente e abre a página oficial de confirmação do
 * iFood — a acessibilidade toca em "Cheguei no local" e preenche os 8
 * dígitos. O código de 4 dígitos do cliente nunca é preenchido nem guardado.
 */
public class ArrivalService extends Service implements LocationListener {
    public static final String ACTION_START = "com.confirmaiboy.app.START_ARRIVAL";
    public static final String ACTION_STOP = "com.confirmaiboy.app.STOP_ARRIVAL";
    public static final String EXTRA_LAT = "lat";
    public static final String EXTRA_LON = "lon";
    public static final String EXTRA_LOCATOR = "locator";

    private static final String CHANNEL_ID = "acompanhamento";
    private static final int NOTIF_ID = 42;
    private static final float ARRIVAL_RADIUS_M = 80f;
    private static final float MAX_ACCURACY_M = 60f;
    private static final long TIMEOUT_MS = 2L * 60 * 60 * 1000;

    private LocationManager locationManager;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private double destLat, destLon;
    private String locator;
    private boolean arrived;

    public static void start(Context c, double lat, double lon, String locator) {
        Intent i = new Intent(c, ArrivalService.class);
        i.setAction(ACTION_START);
        i.putExtra(EXTRA_LAT, lat);
        i.putExtra(EXTRA_LON, lon);
        i.putExtra(EXTRA_LOCATOR, locator);
        if (Build.VERSION.SDK_INT >= 26) c.startForegroundService(i);
        else c.startService(i);
    }

    public static void stop(Context c) {
        Intent i = new Intent(c, ArrivalService.class);
        i.setAction(ACTION_STOP);
        c.startService(i);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && ACTION_STOP.equals(intent.getAction())) {
            stopTracking();
            return START_NOT_STICKY;
        }
        if (intent != null && ACTION_START.equals(intent.getAction())) {
            destLat = intent.getDoubleExtra(EXTRA_LAT, 0);
            destLon = intent.getDoubleExtra(EXTRA_LON, 0);
            locator = intent.getStringExtra(EXTRA_LOCATOR);
            arrived = false;
            Prefs.setDestination(this, destLat, destLon, locator);
            startForegroundWithNotification();
            startLocationUpdates();
            handler.removeCallbacksAndMessages(null);
            handler.postDelayed(this::stopTracking, TIMEOUT_MS);
        }
        return START_STICKY;
    }

    private void startForegroundWithNotification() {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26) {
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
                .setContentText("Ao chegar, abro a confirmação do iFood já preenchida.")
                .setOngoing(true)
                .setContentIntent(contentPi)
                .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Parar", stopPi)
                .build();
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(NOTIF_ID, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION);
        } else {
            startForeground(NOTIF_ID, n);
        }
    }

    private void startLocationUpdates() {
        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
        if (locationManager == null) return;
        if (checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED
                && checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            stopTracking();
            return;
        }
        try {
            locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER, 5000, 10, this, Looper.getMainLooper());
        } catch (Exception ignored) {}
        try {
            locationManager.requestLocationUpdates(
                    LocationManager.NETWORK_PROVIDER, 5000, 10, this, Looper.getMainLooper());
        } catch (Exception ignored) {}
    }

    @Override
    public void onLocationChanged(Location location) {
        if (arrived || location == null) return;
        if (location.hasAccuracy() && location.getAccuracy() > MAX_ACCURACY_M) return;
        float[] result = new float[1];
        Location.distanceBetween(location.getLatitude(), location.getLongitude(),
                destLat, destLon, result);
        if (result[0] <= ARRIVAL_RADIUS_M) onArrived();
    }

    private void onArrived() {
        arrived = true;
        try {
            Vibrator v = (Vibrator) getSystemService(VIBRATOR_SERVICE);
            if (v != null) {
                if (Build.VERSION.SDK_INT >= 26) {
                    v.vibrate(VibrationEffect.createWaveform(
                            new long[]{0, 300, 150, 300}, -1));
                } else {
                    v.vibrate(new long[]{0, 300, 150, 300}, -1);
                }
            }
        } catch (Exception ignored) {}
        if (locator != null) Prefs.setPendingLocator(this, locator);
        try {
            Intent i = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://confirmacao-entrega-propria.ifood.com.br/"));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        } catch (Exception ignored) {}
        stopTracking();
    }

    private void stopTracking() {
        handler.removeCallbacksAndMessages(null);
        if (locationManager != null) {
            try { locationManager.removeUpdates(this); } catch (Exception ignored) {}
        }
        Prefs.clearDestination(this);
        stopForeground(true);
        stopSelf();
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        if (locationManager != null) {
            try { locationManager.removeUpdates(this); } catch (Exception ignored) {}
        }
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
    @Override public void onStatusChanged(String p, int s, Bundle e) {}
    @Override public void onProviderEnabled(String p) {}
    @Override public void onProviderDisabled(String p) {}
}
