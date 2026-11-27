package com.example.mapapp;

import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.mapapp.R;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class ConsultarTrilhasActivity extends AppCompatActivity {

    private TrilhasDB trilhadb;
    private ListView lvTrilhas;
    private ArrayList<Trilha> listaTrilhas = new ArrayList<>();
    private ArrayList<String> listaTextos = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_consultar_trilhas);

        trilhadb = new TrilhasDB(this);
        lvTrilhas = findViewById(R.id.lvTrilhas);
        Button btnApagarIntervalo = findViewById(R.id.btnApagarIntervalo);
        Button btnApagarTodas = findViewById(R.id.btnApagarTodas);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, listaTextos);
        lvTrilhas.setAdapter(adapter);

        carregarLista();

        lvTrilhas.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Trilha selecionada = listaTrilhas.get(position);
                String[] opcoes = {"Consultar no Mapa", "Editar Nome", "Apagar Trilha"};

                new AlertDialog.Builder(ConsultarTrilhasActivity.this)
                        .setTitle(selecionada.getNome())
                        .setItems(opcoes, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                if (which == 0) {
                                    Intent i = new Intent(getApplicationContext(), VisualizarTrilhaActivity.class);
                                    i.putExtra("TRILHA_ID", selecionada.getId());
                                    startActivity(i);
                                } else if (which == 1) {
                                    editarNome(selecionada);
                                } else if (which == 2) {
                                    trilhadb.apagaTrilhaEspecifica(selecionada.getId());
                                    carregarLista();
                                    Toast.makeText(ConsultarTrilhasActivity.this, "Trilha apagada!", Toast.LENGTH_SHORT).show();
                                }
                            }
                        }).show();
            }
        });

        btnApagarTodas.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                trilhadb.apagaTodasTrilhas();
                carregarLista();
                Toast.makeText(ConsultarTrilhasActivity.this, "Todas as trilhas foram apagadas!", Toast.LENGTH_SHORT).show();
            }
        });

        btnApagarIntervalo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                apagarPorIntervalo();
            }
        });
    }

    private void carregarLista() {
        listaTrilhas = trilhadb.recuperarTrilhas();
        listaTextos.clear();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

        for (Trilha t : listaTrilhas) {
            listaTextos.add(t.getNome() + "\nData: " + sdf.format(new Date(t.getDataInicio())));
        }
        adapter.notifyDataSetChanged();
    }

    private void editarNome(Trilha trilha) {
        EditText input = new EditText(this);
        input.setText(trilha.getNome());

        new AlertDialog.Builder(this)
                .setTitle("Editar Nome da Trilha")
                .setView(input)
                .setPositiveButton("Salvar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String novoNome = input.getText().toString().trim();
                        if (!novoNome.isEmpty()) {
                            trilhadb.atualizarNomeTrilha(trilha.getId(), novoNome);
                            carregarLista();
                        }
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void apagarPorIntervalo() {
        Calendar calInicio = Calendar.getInstance();
        new DatePickerDialog(this, new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                calInicio.set(year, month, dayOfMonth, 0, 0, 0);
                long inicioMs = calInicio.getTimeInMillis();

                Calendar calFim = Calendar.getInstance();
                new DatePickerDialog(ConsultarTrilhasActivity.this, new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view2, int year2, int month2, int dayOfMonth2) {
                        calFim.set(year2, month2, dayOfMonth2, 23, 59, 59);
                        long fimMs = calFim.getTimeInMillis();

                        trilhadb.apagaTrilhasIntervalo(inicioMs, fimMs);
                        carregarLista();
                        Toast.makeText(ConsultarTrilhasActivity.this, "Trilhas do intervalo apagadas!", Toast.LENGTH_SHORT).show();
                    }
                }, calFim.get(Calendar.YEAR), calFim.get(Calendar.MONTH), calFim.get(Calendar.DAY_OF_MONTH)).show();
            }
        }, calInicio.get(Calendar.YEAR), calInicio.get(Calendar.MONTH), calInicio.get(Calendar.DAY_OF_MONTH)).show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (trilhadb != null) trilhadb.close();
    }
}