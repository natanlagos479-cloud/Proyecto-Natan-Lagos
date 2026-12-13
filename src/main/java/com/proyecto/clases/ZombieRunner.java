package com.proyecto.clases;

import java.util.ArrayList;

import javafx.scene.shape.Rectangle;

public class ZombieRunner extends EnemigoAnimado {
    private int velocidadSprint;

    public ZombieRunner(int x, int y) {
        super(x, y, 2, "runner", "quieto", 175, 1, 150);
        this.velocidadSprint = 3;
    }

    public ZombieRunner(int x, int y, double rangoDeteccion) {
        super(x, y, 2, "runner", "quieto", rangoDeteccion, 1, 150);
        this.velocidadSprint = 3;
    }

    @Override
    public void moverHaciaJugador(int jugadorX, int jugadorY, ArrayList<Rectangle> zonasColision) {
        double distancia = Math.hypot(jugadorX - this.x, jugadorY - this.y);
        int velocidadEfectiva = distancia < 95 ? velocidadSprint : this.velocidad;
        moverConVelocidad(jugadorX, jugadorY, zonasColision, velocidadEfectiva);
    }

    @Override
    public Rectangle obtenerRectangulo() {
        return new Rectangle(this.x + 8, this.y + 28, 30, 28);
    }
}