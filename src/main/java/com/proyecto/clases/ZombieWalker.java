package com.proyecto.clases;

import java.util.ArrayList;

import javafx.scene.shape.Rectangle;

public class ZombieWalker extends EnemigoAnimado {

    public ZombieWalker(int x, int y) {
        super(x, y, 1, "walker", "quieto", 190, 2, 100);
    }

    public ZombieWalker(int x, int y, double rangoDeteccion) {
        super(x, y, 1, "walker", "quieto", rangoDeteccion, 2, 100);
    }

    @Override
    protected void configurarSpritesheet() {
        this.frameAncho = 58;
        this.frameAlto = 74;
        this.filasAnimacion = 3;
    }

    @Override
    public void moverHaciaJugador(int jugadorX, int jugadorY, ArrayList<Rectangle> zonasColision) {
        moverConVelocidad(jugadorX, jugadorY, zonasColision, this.velocidad);
    }
}