package com.proyecto.mapas;

import java.util.ArrayList;

public class GestorMapas {

    private final ArrayList<Mapa> mapas;
    private int indiceActual;

    public GestorMapas() {
        mapas = new ArrayList<>();
        indiceActual = 0;
    }

    public void agregarMapa(Mapa mapa) {
        mapas.add(mapa);
    }

    public Mapa getMapaActual() {
        if (mapas.isEmpty()) {
            return null;
        }

        return mapas.get(indiceActual);
    }

    public boolean avanzarMapa() {
        if (indiceActual < mapas.size() - 1) {
            indiceActual++;
            return true;
        }

        return false;
    }

    public boolean retrocederMapa() {
        return false;
    }

    public int getIndiceActual() {
        return indiceActual;
    }

    public int getTotalMapas() {
        return mapas.size();
    }

    public void reiniciar() {
        indiceActual = 0;
    }
}