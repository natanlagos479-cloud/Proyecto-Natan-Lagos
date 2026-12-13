package com.proyecto.clases;

import java.util.ArrayList;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class ZombieBrute extends EnemigoAnimado {

    public ZombieBrute(int x, int y) {
        super(x, y, 1, "brute", "quieto", 240, 4, 300);
        this.dibujo_ancho = 52;
        this.dibujo_alto = 64;
    }

    public ZombieBrute(int x, int y, double rangoDeteccion) {
        super(x, y, 1, "brute", "quieto", rangoDeteccion, 4, 300);
        this.dibujo_ancho = 52;
        this.dibujo_alto = 64;
    }

    @Override
    public void moverHaciaJugador(int jugadorX, int jugadorY, ArrayList<Rectangle> zonasColision) {
        int velocidadEfectiva = (this.vida <= this.vidaMaxima / 2) ? this.velocidad + 1 : this.velocidad;
        moverConVelocidad(jugadorX, jugadorY, zonasColision, velocidadEfectiva);
    }

    @Override
    public void pintar(GraphicsContext graficos) {
        super.pintar(graficos);

        if (activo && vida < vidaMaxima) {
            double anchoBarra = 36.0;
            double porcentaje = (double) vida / vidaMaxima;
            graficos.setFill(Color.DARKRED);
            graficos.fillRect(this.x + 8, this.y - 6, anchoBarra, 4);
            graficos.setFill(Color.LIMEGREEN);
            graficos.fillRect(this.x + 8, this.y - 6, anchoBarra * porcentaje, 4);
        }
    }

    @Override
    public Rectangle obtenerRectangulo() {
        return new Rectangle(this.x + 6, this.y + 30, 40, 30);
    }
}