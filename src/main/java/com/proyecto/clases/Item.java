package com.proyecto.clases;

import com.proyecto.App;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.shape.Rectangle;

public class Item {
    protected int x;
    protected int y;
    protected int ancho;
    protected int alto;
    protected String indiceImagen;
    protected boolean capturado;
    protected int valor;

    public Item(int x, int y, String indiceImagen, int valor) {
        this(x, y, 28, 28, indiceImagen, valor);
    }

    public Item(int x, int y, int ancho, int alto, String indiceImagen, int valor) {
        this.x = x;
        this.y = y;
        this.ancho = ancho;
        this.alto = alto;
        this.indiceImagen = indiceImagen;
        this.valor = valor;
        this.capturado = false;
    }

    public void pintar(GraphicsContext graficos) {
        if (!capturado) {
            graficos.drawImage(App.imagenes.get(indiceImagen), this.x, this.y, this.ancho, this.alto);
        }
    }

    public void aplicarEfecto(App juego, JugadorAnimado jugador) {
        this.capturado = true;
    }

    public Rectangle obtenerRectangulo() {
        return new Rectangle(this.x, this.y, this.ancho, this.alto);
    }

    public boolean isCapturado() {
        return capturado;
    }

    public void setCapturado(boolean capturado) {
        this.capturado = capturado;
    }

    public int getValor() {
        return valor;
    }
}