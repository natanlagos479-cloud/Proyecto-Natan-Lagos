package com.proyecto.clases;

import com.proyecto.App;

public class Suministro extends Item {

    public Suministro(int x, int y) {
        super(x, y, 28, 28, "suministro", 100);
    }

    public Suministro(int x, int y, int puntosExtra) {
        super(x, y, 28, 28, "suministro", puntosExtra);
    }

    @Override
    public void aplicarEfecto(App juego, JugadorAnimado jugador) {
        super.aplicarEfecto(juego, jugador);
        juego.sumarPuntuacion(this.valor);
    }
}