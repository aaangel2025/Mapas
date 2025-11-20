package com.example.mapas;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Build;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

public class LocationService extends Service {

    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;
    private DbHelper dbHelper;

    @Override
    public void onCreate() {
        super.onCreate();
        dbHelper = new DbHelper(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Configurar qué hacer cuando llega una nueva coordenada GPS
        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult locationResult) {
                if (locationResult == null) {
                    return;
                }
                for (Location location : locationResult.getLocations()) {
                    // Guardar en la base de datos SQLite
                    Log.d("GPS_TRACKER", "Nueva ubicación guardada: " + location.getLatitude());
                    dbHelper.addLocation(location.getLatitude(), location.getLongitude());
                }
            }
        };
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        // Iniciar la notificación obligatoria para que no maten el servicio
        startForegroundService();
        // Iniciar la petición de ubicación a Google
        startLocationUpdates();

        return START_STICKY; // Intenta revivir el servicio si Android lo mata por falta de memoria
    }

    private void startLocationUpdates() {
        // AQUÍ ESTÁ LA LÓGICA DE LOS 5 MINUTOS O 100 METROS
        LocationRequest locationRequest = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 300000) // 300000ms = 5 minutos
                .setMinUpdateDistanceMeters(100) // O cada 100 metros (lo que pase primero)
                .setWaitForAccurateLocation(false)
                .build();

        // Verificación de seguridad de permisos (obligatorio por Android)
        if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper());
    }

    // Crea la notificación obligatoria para servicios en segundo plano
    private void startForegroundService() {
        String channelId = "location_notification_channel";
        NotificationManager notificationManager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);

        // Crear el canal de notificación (necesario para Android 8+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    channelId,
                    "Rastreo GPS",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            notificationManager.createNotificationChannel(channel);
        }

        Notification notification = new NotificationCompat.Builder(this, channelId)
                .setContentTitle("Rastreando ruta")
                .setContentText("Guardando ubicación cada 5 min o 100m")
                .setSmallIcon(android.R.drawable.ic_menu_mylocation) // Icono genérico de Android
                .build();

        startForeground(1, notification);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        // Dejar de recibir actualizaciones si el servicio se destruye
        if (fusedLocationClient != null && locationCallback != null) {
            fusedLocationClient.removeLocationUpdates(locationCallback);
        }
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
