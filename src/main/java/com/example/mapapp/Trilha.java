package com.example.mapapp;

public class Trilha {
    private long id;
    private String nome;
    private long dataInicio;
    private long dataFim;
    private float velocidadeMedia;
    private float velocidadeMax;
    private float distancia;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public long getDataInicio() { return dataInicio; }
    public void setDataInicio(long dataInicio) { this.dataInicio = dataInicio; }

    public long getDataFim() { return dataFim; }
    public void setDataFim(long dataFim) { this.dataFim = dataFim; }

    public float getVelocidadeMedia() { return velocidadeMedia; }
    public void setVelocidadeMedia(float velocidadeMedia) { this.velocidadeMedia = velocidadeMedia; }

    public float getVelocidadeMax() { return velocidadeMax; }
    public void setVelocidadeMax(float velocidadeMax) { this.velocidadeMax = velocidadeMax; }

    public float getDistancia() { return distancia; }
    public void setDistancia(float distancia) { this.distancia = distancia; }
}

