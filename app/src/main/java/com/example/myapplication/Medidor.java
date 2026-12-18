package com.example.myapplication;

public class Medidor {

    private long id;
    private String codigo;
    private double consumo;
    private String barrio;
    private double latitud;
    private double longitud;
    private String fecha;

    // Constructor para registros nuevos (el id lo asigna SQLite)
    public Medidor(String codigo, double consumo, String barrio,
                   double latitud, double longitud, String fecha) {
        this(0, codigo, consumo, barrio, latitud, longitud, fecha);
    }

    // Constructor para registros leídos de la base de datos
    public Medidor(long id, String codigo, double consumo, String barrio,
                   double latitud, double longitud, String fecha) {
        this.id = id;
        this.codigo = codigo;
        this.consumo = consumo;
        this.barrio = barrio;
        this.latitud = latitud;
        this.longitud = longitud;
        this.fecha = fecha;
    }

    public long getId() { return id; }
    public String getCodigo() { return codigo; }
    public double getConsumo() { return consumo; }
    public String getBarrio() { return barrio; }
    public double getLatitud() { return latitud; }
    public double getLongitud() { return longitud; }
    public String getFecha() { return fecha; }
}
