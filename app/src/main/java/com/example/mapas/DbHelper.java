package com.example.mapas;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

// Clase simple para manejar los datos de ubicación
class LocationData {
    double lat;
    double lng;
    String timestamp;

    public LocationData(double lat, double lng, String timestamp) {
        this.lat = lat;
        this.lng = lng;
        this.timestamp = timestamp;
    }
}

public class DbHelper extends SQLiteOpenHelper {

    // Nombre y versión de la base de datos
    private static final String DB_NAME = "RastreoGPS.db";
    private static final int DB_VERSION = 1;
    private static final String TABLE_NAME = "ubicaciones";

    public DbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Creamos la tabla con columnas: ID, Latitud, Longitud, Fecha
        String query = "CREATE TABLE " + TABLE_NAME + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "lat REAL, " +
                "lng REAL, " +
                "timestamp TEXT)";
        db.execSQL(query);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Si cambiamos la versión, borramos la tabla vieja y creamos una nueva
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    // Método para insertar una nueva ubicación
    public void addLocation(double lat, double lng) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("lat", lat);
        values.put("lng", lng);
        // Guardamos la hora actual del sistema
        values.put("timestamp", String.valueOf(System.currentTimeMillis()));

        db.insert(TABLE_NAME, null, values);
        db.close();
    }

    // Método para recuperar todas las ubicaciones y pintarlas en el mapa
    public List<LocationData> getAllLocations() {
        List<LocationData> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_NAME, null);

        if (cursor.moveToFirst()) {
            do {
                // Obtenemos los datos de las columnas
                double lat = cursor.getDouble(cursor.getColumnIndexOrThrow("lat"));
                double lng = cursor.getDouble(cursor.getColumnIndexOrThrow("lng"));
                String time = cursor.getString(cursor.getColumnIndexOrThrow("timestamp"));

                lista.add(new LocationData(lat, lng, time));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return lista;
    }
}
