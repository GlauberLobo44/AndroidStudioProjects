package com.example.mapapp;

import android.Manifest;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.widget.Button;
import android.widget.Chronometer;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.mapapp.R;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.UiSettings;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.Circle;
import com.google.android.gms.maps.model.CircleOptions;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RegistrarTrilhaActivity extends AppCompatActivity implements OnMapReadyCallback {

    // Request code para o gerenciamento de permissões (Slide 30)
    private static final int REQUEST_LOCATION_UPDATES = 1;

    // Objetos da API de Localização (Slide 30)
    private FusedLocationProviderClient fusedLocationProviderClient;
    private LocationRequest locationRequest;
    private LocationCallback locationCallback;

    // Mapa e elementos visuais (Slides 21 a 23)
    private GoogleMap mMap;
    private Marker marcadorUsuario;
    private Circle circuloAcuracia;
    private Polyline polilinhaTrajeto;

    // Banco de dados (Slide 10)
    private TrilhasDB trilhadb;

    // Componentes da interface sobreposta
    private TextView tvVelAtual, tvVelMax, tvDistancia;
    private Chronometer chronometer;
    private Button btnStart, btnStop;

    // Variáveis de controle da trilha
    private boolean isGravando = false;
    private long dataInicioMs;
    private float velocidadeMax = 0f;
    private float distanciaTotal = 0f;
    private Location ultimaLocalizacao = null;
    private ArrayList<Location> pontosColetados = new ArrayList<>();

    // Preferências carregadas
    private int mapTypePref;
    private String navModePref;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registrar_trilha);

        tvVelAtual = findViewById(R.id.tvVelAtual);
        tvVelMax = findViewById(R.id.tvVelMax);
        tvDistancia = findViewById(R.id.tvDistancia);
        chronometer = findViewById(R.id.chronometer);
        btnStart = findViewById(R.id.buttonStart);
        btnStop = findViewById(R.id.buttonStop);

        // Carrega configurações salvas (Slide 2 - Shared Preferences)
        SharedPreferences prefs = getSharedPreferences(ConfigActivity.PREFS_NAME, MODE_PRIVATE);
        mapTypePref = prefs.getInt(ConfigActivity.KEY_MAP_TYPE, GoogleMap.MAP_TYPE_NORMAL);
        navModePref = prefs.getString(ConfigActivity.KEY_NAV_MODE, "NORTH_UP");

        // Obtém o SupportMapFragment (Slide 18)
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.mapRegistrar);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        btnStart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                isGravando = true;
                dataInicioMs = System.currentTimeMillis();
                velocidadeMax = 0f;
                distanciaTotal = 0f;
                ultimaLocalizacao = null;
                pontosColetados.clear();

                if (polilinhaTrajeto != null) {
                    polilinhaTrajeto.remove();
                    polilinhaTrajeto = null;
                }

                chronometer.setBase(SystemClock.elapsedRealtime());
                chronometer.start();
                btnStart.setEnabled(false);
                btnStop.setEnabled(true);
                Toast.makeText(RegistrarTrilhaActivity.this, "Monitoramento iniciado!", Toast.LENGTH_SHORT).show();
            }
        });

        btnStop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (isGravando) {
                    isGravando = false;
                    chronometer.stop();
                    btnStart.setEnabled(true);
                    btnStop.setEnabled(false);
                    salvarTrilhaNoBanco();
                }
            }
        });
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;

        // Aplica tipo de mapa configurado (Slide 29 e 32)
        mMap.setMapType(mapTypePref);

        // Configura elementos da interface gráfica (Slide 34)
        UiSettings mapUI = mMap.getUiSettings();
        mapUI.setAllGesturesEnabled(true);
        mapUI.setCompassEnabled(true);
        mapUI.setZoomControlsEnabled(true);

        // Inicia a obtenção contínua da localização (Slide 27)
        startLocationUpdates();
    }

    // Roteiro dos Slides 31, 35 a 40
    private void startLocationUpdates() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            // 3. Cria o cliente (Slide 36)
            fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);

            // 4. Configura a solicitação de localizações (Slide 37)
            long timeInterval = 2 * 1000;
            locationRequest = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, timeInterval).build();

            // 5. Programa o escutador para consumir as novas localizações geradas (Slide 39)
            locationCallback = new LocationCallback() {
                @Override
                public void onLocationResult(@NonNull LocationResult locationResult) {
                    super.onLocationResult(locationResult);
                    Location location = locationResult.getLastLocation();
                    if (location != null) {
                        processarNovaLocalizacao(location);
                    }
                }
            };

            // 6. Manda o cliente começar a gerar atualizações de localização (Slide 40)
            fusedLocationProviderClient.requestLocationUpdates(locationRequest, locationCallback, null);
        } else {
            // Solicita a permissão (Slide 31)
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    REQUEST_LOCATION_UPDATES);
        }
    }

    // Processando o Resultado do Diálogo (Slide 34)
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_LOCATION_UPDATES) {
            if (grantResults.length == 1 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startLocationUpdates();
            } else {
                Toast.makeText(this, "Sem permissão para mostrar atualizações da sua localização", Toast.LENGTH_SHORT).show();
                finish();
            }
        }
    }

    private void processarNovaLocalizacao(Location location) {
        LatLng posAtual = new LatLng(location.getLatitude(), location.getLongitude());

        // Marcador personalizado com anchor e rotation (Slides 22 e 23)
        if (marcadorUsuario == null) {
            MarkerOptions markerOptions = new MarkerOptions()
                    .position(posAtual)
                    .title("Posição Atual")
                    .anchor(0.5f, 0.5f)
                    .icon(getBitmapDescriptor(R.drawable.ic_marcador_usuario));
            marcadorUsuario = mMap.addMarker(markerOptions);
        } else {
            marcadorUsuario.setPosition(posAtual);
            marcadorUsuario.setRotation(location.getBearing());
        }

        // Círculo semitransparente de acurácia (Slide 21)
        if (circuloAcuracia == null) {
            CircleOptions circleOptions = new CircleOptions()
                    .center(posAtual)
                    .radius(location.getAccuracy())
                    .strokeColor(Color.BLUE)
                    .strokeWidth(2f)
                    .fillColor(Color.argb(60, 0, 100, 255));
            circuloAcuracia = mMap.addCircle(circleOptions);
        } else {
            circuloAcuracia.setCenter(posAtual);
            circuloAcuracia.setRadius(location.getAccuracy());
        }

        // Orientação da Câmera: North Up (bearing = 0) vs Course Up (bearing = getBearing()) (Slide 28)
        float bearing = 0f;
        if ("COURSE_UP".equals(navModePref)) {
            bearing = location.getBearing();
        }
        CameraPosition cameraPosition = new CameraPosition(posAtual, 17f, 0f, bearing);
        mMap.animateCamera(CameraUpdateFactory.newCameraPosition(cameraPosition));
// Atualiza dados textuais e percurso se estiver gravando
        if (isGravando) {
            float velAtualKmh = location.getSpeed() * 3.6f;
            if (velAtualKmh > velocidadeMax) {
                velocidadeMax = velAtualKmh;
            }
            if (ultimaLocalizacao != null) {
                distanciaTotal += ultimaLocalizacao.distanceTo(location); // Slide 44
            }
            pontosColetados.add(location);
// Desenha polilinha do percurso (Slide 21)
            List listaLatLng = new ArrayList<>();
            for (Location loc : pontosColetados) {
                listaLatLng.add(new LatLng(loc.getLatitude(), loc.getLongitude()));
            }
            if (polilinhaTrajeto == null) {
                polilinhaTrajeto = mMap.addPolyline(new PolylineOptions().addAll(listaLatLng).color(Color.RED).width(8f));
            } else {
                polilinhaTrajeto.setPoints(listaLatLng);
            }
            tvVelAtual.setText(String.format(Locale.getDefault(), "Velocidade Atual: %.1f km/h", velAtualKmh));
            tvVelMax.setText(String.format(Locale.getDefault(), "Velocidade Máxima: %.1f km/h", velocidadeMax));
            tvDistancia.setText(String.format(Locale.getDefault(), "Distância: %.2f km", distanciaTotal / 1000f));
        }
        ultimaLocalizacao = location;
    }
    private void salvarTrilhaNoBanco() {
        long dataFimMs = System.currentTimeMillis();
        EditText inputNome = new EditText(this);
        inputNome.setHint("Digite o nome da trilha");
        new AlertDialog.Builder(this)
                .setTitle("Salvar Trilha")
                .setView(inputNome)
                .setCancelable(false)
                .setPositiveButton("Salvar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String nome = inputNome.getText().toString().trim();
                        if (nome.isEmpty()) nome = "Trilha " + dataInicioMs;
                        float duracaoHoras = (dataFimMs - dataInicioMs) / 3600000f;
                        float velMedia = duracaoHoras > 0 ? (distanciaTotal / 1000f) / duracaoHoras : 0f;
// Instancia/abre o banco de dados (Slides 10 e 20)
                        trilhadb = new TrilhasDB(RegistrarTrilhaActivity.this);
                        Trilha trilha = new Trilha();
                        trilha.setNome(nome);
                        trilha.setDataInicio(dataInicioMs);
                        trilha.setDataFim(dataFimMs);
                        trilha.setVelocidadeMedia(velMedia);
                        trilha.setVelocidadeMax(velocidadeMax);
                        trilha.setDistancia(distanciaTotal);
                        long trilhaId = trilhadb.registrarTrilha(trilha);
                        for (Location loc : pontosColetados) {
                            Waypoint wp = new Waypoint(loc, trilhaId);
                            trilhadb.registrarWaypoint(wp);
                        }
                        trilhadb.close();
                        Toast.makeText(RegistrarTrilhaActivity.this, "Trilha salva no SQLite!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Descartar", null)
                .show();
    }
    // Parando a Coleta (Slide 43)
    private void stopLocationUpdates() {
        if (fusedLocationProviderClient != null && locationCallback != null) {
            fusedLocationProviderClient.removeLocationUpdates(locationCallback);
        }
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopLocationUpdates();
    }
    private BitmapDescriptor getBitmapDescriptor(int id) {
        Drawable vectorDrawable = ContextCompat.getDrawable(this, id);
        vectorDrawable.setBounds(0, 0, vectorDrawable.getIntrinsicWidth(), vectorDrawable.getIntrinsicHeight());
        Bitmap bitmap = Bitmap.createBitmap(vectorDrawable.getIntrinsicWidth(), vectorDrawable.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        vectorDrawable.draw(canvas);
        return BitmapDescriptorFactory.fromBitmap(bitmap);
    }
}