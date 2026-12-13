package com.proyecto.clases;

import com.proyecto.App;

public class Botiquin extends Item {

    public Botiquin(int x, int y) {
        super(x, y, 28, 28, "botiquin", 1);
    }

    public Botiquin(int x, int y, int curacion) {
        super(x, y, 28, 28, "botiquin", curacion);
    }

    @Override
    public void aplicarEfecto(App juego, JugadorAnimado jugador) {
        super.aplicarEfecto(juego, jugador);
        juego.incrementarVidas(this.valor);
    }
}