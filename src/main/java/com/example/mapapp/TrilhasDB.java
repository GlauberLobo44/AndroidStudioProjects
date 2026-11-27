package com.example.mapapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class TrilhasDB extends SQLiteOpenHelper {
    private static final String DATABASE = "trilha_database";
    private static final int VERSION = 1;

    public TrilhasDB(Context context) {
        super(context, DATABASE, null, VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String create_trilhas_table =
                "CREATE TABLE trilhas (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "nome TEXT NOT NULL, " +
                        "data_inicio INTEGER NOT NULL, " +
                        "data_fim INTEGER NOT NULL, " +
                        "vel_media REAL NOT NULL, " +
                        "vel_max REAL NOT NULL, " +
                        "distancia REAL NOT NULL);";

        String create_way_points_table =
                "CREATE TABLE waypoints (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "trilha_id INTEGER NOT NULL, " +
                        "latitude NUMERIC NOT NULL, " +
                        "longitude NUMERIC NOT NULL, " +
                        "altitude NUMERIC NOT NULL);";

        db.execSQL(create_trilhas_table);
        db.execSQL(create_way_points_table);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int i, int i1) {
        db.execSQL("DROP TABLE IF EXISTS waypoints");
        db.execSQL("DROP TABLE IF EXISTS trilhas");
        onCreate(db);
    }

    public long registrarTrilha(Trilha trilha) {
        ContentValues values = new ContentValues();
        values.put("nome", trilha.getNome());
        values.put("data_inicio", trilha.getDataInicio());
        values.put("data_fim", trilha.getDataFim());
        values.put("vel_media", trilha.getVelocidadeMedia());
        values.put("vel_max", trilha.getVelocidadeMax());
        values.put("distancia", trilha.getDistancia());
        return getWritableDatabase().insert("trilhas", null, values);
    }

    public void registrarWaypoint(Waypoint waypoint) {
        ContentValues values = new ContentValues();
        values.put("trilha_id", waypoint.getTrilhaId());
        values.put("latitude", waypoint.getLatitude());
        values.put("longitude", waypoint.getLongitude());
        values.put("altitude", waypoint.getAltitude());
        getWritableDatabase().insert("waypoints", null, values);
    }

    public ArrayList<Trilha> recuperarTrilhas() {
        ArrayList<Trilha> trilhas = new ArrayList<>();
        String[] columns = {"id", "nome", "data_inicio", "data_fim", "vel_media", "vel_max", "distancia"};
        Cursor cursor = getWritableDatabase().query("trilhas", columns, null, null, null, null, "data_inicio DESC");

        while (cursor.moveToNext()) {
            Trilha t = new Trilha();
            t.setId(cursor.getLong(0));
            t.setNome(cursor.getString(1));
            t.setDataInicio(cursor.getLong(2));
            t.setDataFim(cursor.getLong(3));
            t.setVelocidadeMedia(cursor.getFloat(4));
            t.setVelocidadeMax(cursor.getFloat(5));
            t.setDistancia(cursor.getFloat(6));
            trilhas.add(t);
        }
        cursor.close();
        return trilhas;
    }

    public Trilha recuperarTrilhaPorId(long id) {
        String[] columns = {"id", "nome", "data_inicio", "data_fim", "vel_media", "vel_max", "distancia"};
        Cursor cursor = getWritableDatabase().query("trilhas", columns, "id = ?", new String[]{String.valueOf(id)}, null, null, null);
        Trilha t = null;
        if (cursor.moveToFirst()) {
            t = new Trilha();
            t.setId(cursor.getLong(0));
            t.setNome(cursor.getString(1));
            t.setDataInicio(cursor.getLong(2));
            t.setDataFim(cursor.getLong(3));
            t.setVelocidadeMedia(cursor.getFloat(4));
            t.setVelocidadeMax(cursor.getFloat(5));
            t.setDistancia(cursor.getFloat(6));
        }
        cursor.close();
        return t;
    }

    public ArrayList<Waypoint> recuperarWaypoints(long trilhaId) {
        ArrayList<Waypoint> waypoints = new ArrayList<>();
        String[] columns = {"id", "latitude", "longitude", "altitude"};
        Cursor cursor = getWritableDatabase().query("waypoints", columns, "trilha_id = ?", new String[]{String.valueOf(trilhaId)}, null, null, null);

        while (cursor.moveToNext()) {
            Waypoint waypoint = new Waypoint();
            waypoint.setId(cursor.getLong(0));
            waypoint.setTrilhaId(trilhaId);
            waypoint.setLatitude(cursor.getDouble(1));
            waypoint.setLongitude(cursor.getDouble(2));
            waypoint.setAltitude(cursor.getDouble(3));
            waypoints.add(waypoint);
        }
        cursor.close();
        return waypoints;
    }

    public void atualizarNomeTrilha(long id, String novoNome) {
        ContentValues values = new ContentValues();
        values.put("nome", novoNome);
        getWritableDatabase().update("trilhas", values, "id = ?", new String[]{String.valueOf(id)});
    }

    public void apagaTrilhaEspecifica(long id) {
        getWritableDatabase().execSQL("DELETE FROM waypoints WHERE trilha_id = " + id);
        getWritableDatabase().execSQL("DELETE FROM trilhas WHERE id = " + id);
    }

    public void apagaTrilhasIntervalo(long inicioMs, long fimMs) {
        getWritableDatabase().execSQL("DELETE FROM waypoints WHERE trilha_id IN (SELECT id FROM trilhas WHERE data_inicio BETWEEN " + inicioMs + " AND " + fimMs + ")");
        getWritableDatabase().execSQL("DELETE FROM trilhas WHERE data_inicio BETWEEN " + inicioMs + " AND " + fimMs);
    }

    public void apagaTodasTrilhas() {
        getWritableDatabase().execSQL("DELETE FROM waypoints");
        getWritableDatabase().execSQL("DELETE FROM trilhas");
    }
}

