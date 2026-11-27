package com.example.mapapp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myapp.R;
import com.google.android.gms.maps.GoogleMap;

public class ConfigActivity extends AppCompatActivity {

    public static final String PREFS_NAME = "ConfigTrilhasPrefs";
    public static final String KEY_MAP_TYPE = "map_type";
    public static final String KEY_NAV_MODE = "nav_mode"; // "NORTH_UP" ou "COURSE_UP"

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_configuracao);

        RadioButton rbVetorial = findViewById(R.id.rbVetorial);
        RadioButton rbSatelite = findViewById(R.id.rbSatelite);
        RadioButton rbNorthUp = findViewById(R.id.rbNorthUp);
        RadioButton rbCourseUp = findViewById(R.id.rbCourseUp);
        Button btnSalvar = findViewById(R.id.btnSalvarConfig);

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        int mapType = prefs.getInt(KEY_MAP_TYPE, GoogleMap.MAP_TYPE_NORMAL);
        String navMode = prefs.getString(KEY_NAV_MODE, "NORTH_UP");

        if (mapType == GoogleMap.MAP_TYPE_SATELLITE) {
            rbSatelite.setChecked(true);
        } else {
            rbVetorial.setChecked(true);
        }

        if ("COURSE_UP".equals(navMode)) {
            rbCourseUp.setChecked(true);
        } else {
            rbNorthUp.setChecked(true);
        }

        btnSalvar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                SharedPreferences.Editor editor = prefs.edit();
                editor.putInt(KEY_MAP_TYPE, rbSatelite.isChecked() ? GoogleMap.MAP_TYPE_SATELLITE : GoogleMap.MAP_TYPE_NORMAL);
                editor.putString(KEY_NAV_MODE, rbCourseUp.isChecked() ? "COURSE_UP" : "NORTH_UP");
                editor.apply();

                Toast.makeText(ConfiguracaoActivity.this, "Configurações salvas!", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }
}
