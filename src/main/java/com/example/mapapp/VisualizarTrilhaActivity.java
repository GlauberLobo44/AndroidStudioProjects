package com.example.mapapp;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mapapp.R;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.UiSettings;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PolylineOptions;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class VisualizarTrilhaActivity extends AppCompatActivity implements OnMapReadyCallback {

    private long trilhaId;
    private TextView tvResumoTrilha;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_visualizar_trilha);

        trilhaId = getIntent().getLongExtra("TRILHA_ID", -1);
        tvResumoTrilha = findViewById(R.id.tvResumoTrilha);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.mapVisualizar);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        // Respeita o tipo de mapa configurado (Slide 29)
        SharedPreferences prefs = getSharedPreferences(ConfigActivity.PREFS_NAME, MODE_PRIVATE);
        int mapType = prefs.getInt(ConfigActivity.KEY_MAP_TYPE, GoogleMap.MAP_TYPE_NORMAL);
        googleMap.setMapType(mapType);

        UiSettings mapUI = googleMap.getUiSettings();
        mapUI.setAllGesturesEnabled(true);
        mapUI.setZoomControlsEnabled(true);

        TrilhasDB trilhadb = new TrilhasDB(this);
        Trilha trilha = trilhadb.recuperarTrilhaPorId(trilhaId);

        if (trilha != null) {
            long duracaoMs = trilha.getDataFim() - trilha.getDataInicio();
            String duracaoStr = String.format(Locale.getDefault(), "%02d:%02d:%02d",
                    TimeUnit.MILLISECONDS.toHours(duracaoMs),
                    TimeUnit.MILLISECONDS.toMinutes(duracaoMs) % 60,
                    TimeUnit.MILLISECONDS.toSeconds(duracaoMs) % 60);

            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault());

            String texto = String.format(Locale.getDefault(),
                    "Trilha: %s\nInício: %s\nDuração: %s | Distância: %.2f km\nVel. Média: %.1f km/h | Vel. Máx: %.1f km/h",
                    trilha.getNome(),
                    sdf.format(new Date(trilha.getDataInicio())),
                    duracaoStr,
                    trilha.getDistancia() / 1000f,
                    trilha.getVelocidadeMedia(),
                    trilha.getVelocidadeMax());

            tvResumoTrilha.setText(texto);
        }

        // Recupera waypoints do SQLite (Slide 22) e desenha Polyline (Slide 21)
        ArrayList<Waypoint> waypoints = trilhadb.recuperarWaypoints(trilhaId);
        trilhadb.close();

        if (!waypoints.isEmpty()) {
            List<LatLng> pontos = new ArrayList<>();
            LatLngBounds.Builder boundsBuilder = new LatLngBounds.Builder();

            for (Waypoint wp : waypoints) {
                LatLng latLng = new LatLng(wp.getLatitude(), wp.getLongitude());
                pontos.add(latLng);
                boundsBuilder.include(latLng);
            }

            googleMap.addPolyline(new PolylineOptions().addAll(pontos).color(Color.BLUE).width(10f));
            googleMap.addMarker(new MarkerOptions().position(pontos.get(0)).title("Início"));
            googleMap.addMarker(new MarkerOptions().position(pontos.get(pontos.size() - 1)).title("Fim"));
            googleMap.moveCamera(CameraUpdateFactory.newLatLngBounds(boundsBuilder.build(), 100));
        }
    }
}
