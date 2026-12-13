package com.proyecto.clases;

import com.proyecto.App;

public class MunicionRapida extends Item {
    private long duracionMs;

    public MunicionRapida(int x, int y) {
        super(x, y, 28, 28, "municion", 50);
        this.duracionMs = 5000;
    }

    public MunicionRapida(int x, int y, long duracionMs) {
        super(x, y, 28, 28, "municion", 50);
        this.duracionMs = duracionMs;
    }

    @Override
    public void aplicarEfecto(App juego, JugadorAnimado jugador) {
        super.aplicarEfecto(juego, jugador);
        jugador.activarDisparoRapido(this.duracionMs);
        juego.sumarPuntuacion(this.valor);
    }
}