package com.proyecto.mapas;

public class Mapa {

    private final String nombre;
    private final int[][] suelo;
    private final int[][] estructuras;
    private final int[][] decoracion;
    private final int[][] colisiones;

    public Mapa(String nombre, int[][] suelo,
                int[][] estructuras, int[][] decoracion,
                int[][] colisiones) {

        this.nombre = nombre;
        this.suelo = suelo;
        this.estructuras = estructuras;
        this.decoracion = decoracion;
        this.colisiones = colisiones;
    }

    public String getNombre() {
        return nombre;
    }

    public int[][] getSuelo() {
        return suelo;
    }

    public int[][] getEstructuras() {
        return estructuras;
    }

    public int[][] getDecoracion() {
        return decoracion;
    }

    public int[][] getColisiones() {
        return colisiones;
    }

    public int getFilas() {
        return suelo.length;
    }

    public int getColumnas() {
        return suelo[0].length;
    }
}