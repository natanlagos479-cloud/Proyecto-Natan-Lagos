package com.proyecto.clases;

import java.util.ArrayList;
import java.util.HashMap;

import com.proyecto.App;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.shape.Rectangle;

public class JugadorAnimado {
    private int frame_ancho = 120;
    private int frame_alto = 130;
    private int dibujo_ancho = 48;
    private int dibujo_alto = 58;

    private int x;
    private int y;
    private String indiceImagen;
    private double velocidad;
    private double restoX, restoY;
    private HashMap<String, Animacion> animaciones;
    private String animacionActual;
    private String ultimaDireccion;
    private int direccionDisparoX = 0;
    private int direccionDisparoY = -1;
    private long cooldownDisparo;
    private long finDisparoRapido;

    private int xImagen;
    private int yImagen;
    private int anchoImagen;
    private int altoImagen;

    public JugadorAnimado(int x, int y, String indiceImagen, double velocidad, String animacionActual) {
        this.x = x;
        this.y = y;
        this.indiceImagen = indiceImagen;
        this.velocidad = velocidad;
        this.animacionActual = animacionActual;
        this.ultimaDireccion = "arriba";
        this.cooldownDisparo = 200;
        this.finDisparoRapido = 0;
        inicializarAnimaciones();

        this.xImagen = 0;
        this.yImagen = 0;
        this.anchoImagen = frame_ancho;
        this.altoImagen = frame_alto;
    }

    public void actualizarAnimacion(double t) {
    Rectangle coordenadasActuales;

    if (animacionActual.startsWith("quieto")) {
        coordenadasActuales = animaciones.get(ultimaDireccion)
                .calcularFrame(0);
    } else {
        coordenadasActuales = animaciones.get(animacionActual)
                .calcularFrame(t);
    }

    this.xImagen = (int) coordenadasActuales.getX();
    this.yImagen = (int) coordenadasActuales.getY();
    this.anchoImagen = (int) coordenadasActuales.getWidth();
    this.altoImagen = (int) coordenadasActuales.getHeight();
    }

    public boolean mover(ArrayList<Rectangle> zonasColision, double limiteInferiorCamara) {
        int dx = 0;
        int dy = 0;

        if (App.derecha) {
            dx += 1;
        }
        if (App.izquierda) {
            dx -= 1;
        }
        if (App.arriba) {
            dy -= 1;
        }
        if (App.abajo) {
            dy += 1;
        }

        if (dx == 0 && dy == 0) {
        animacionActual = "quieto_" + ultimaDireccion;
        return false;
        }

        direccionDisparoX = dx;
        direccionDisparoY = dy;
        
        if (dy < 0) {
            animacionActual = "arriba";
            ultimaDireccion = "arriba";
        } else if (dy > 0) {
            animacionActual = "abajo";
            ultimaDireccion = "abajo";
        } else if (dx > 0) {
            animacionActual = "derecha";
            ultimaDireccion = "derecha";
        } else if (dx < 0) {
            animacionActual = "izquierda";
            ultimaDireccion = "izquierda";
        }

        double factor = (dx != 0 && dy != 0) ? 0.7071 : 1.0;
        double pasoX = dx * velocidad * factor + (dx == 0 ? 0 : restoX);
        double pasoY = dy * velocidad * factor + (dy == 0 ? 0 : restoY);
        int enteroX = (int) pasoX, enteroY = (int) pasoY;
        restoX = pasoX - enteroX; restoY = pasoY - enteroY;
        int nuevoX = this.x + enteroX;
        int nuevoY = this.y + enteroY;

        Rectangle rectX = new Rectangle(nuevoX + 20, this.y + 46, 16, 10);
        boolean colisionX = false;
        for (Rectangle r : zonasColision) {
            if (rectX.intersects(r.getBoundsInLocal())) {
                colisionX = true;
                break;
            }
        }
        if (!colisionX) {
            this.x = nuevoX;
        }

        if (nuevoY + dibujo_alto > limiteInferiorCamara) {
            nuevoY = (int) (limiteInferiorCamara - dibujo_alto);
        }

        Rectangle rectY = new Rectangle(this.x + 20, nuevoY + 46, 16, 10);
        boolean colisionY = false;
        for (Rectangle r : zonasColision) {
            if (rectY.intersects(r.getBoundsInLocal())) {
                colisionY = true;
                break;
            }
        }
        if (!colisionY) {
            this.y = nuevoY;
        }
        return colisionX || colisionY;
    }

    public void activarDisparoRapido(long duracionMs) {
        this.finDisparoRapido = System.currentTimeMillis() + duracionMs;
    }

    public long getCooldownDisparoActual() {
        if (System.currentTimeMillis() < finDisparoRapido) {
            return 100;
        }
        return cooldownDisparo;
    }

    public boolean tieneDisparoRapido() {
        return System.currentTimeMillis() < finDisparoRapido;
    }

    public void pintar(GraphicsContext graficos) {
        graficos.drawImage(
            App.imagenes.get(this.indiceImagen),
            this.xImagen, this.yImagen,
            this.anchoImagen, this.altoImagen,
            this.x, this.y,
            dibujo_ancho, dibujo_alto
        );
    }

    public Rectangle obtenerRectangulo() {
        return new Rectangle(this.x + 20, this.y + 46, 16, 10);
    }

    public String getUltimaDireccion() {
        return ultimaDireccion;
    }

    public int getDireccionDisparoX() {
        return direccionDisparoX;
    }

    public int getDireccionDisparoY() {
        return direccionDisparoY;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public void inicializarAnimaciones() {
        animaciones = new HashMap<>();

        int ancho = frame_ancho;
        int alto = frame_alto;

        Rectangle[] quieto = {
            new Rectangle(0, 260, ancho, alto)
        };
        animaciones.put("quieto", new Animacion("quieto", quieto, 0.2));

        Rectangle[] abajo = {
            new Rectangle(0, 0, ancho, alto),
            new Rectangle(120, 0, ancho, alto),
            new Rectangle(240, 0, ancho, alto)
        };
        animaciones.put("abajo", new Animacion("abajo", abajo, 0.15));

        Rectangle[] izquierda = {
            new Rectangle(0, 130, ancho, alto),
            new Rectangle(120, 130, ancho, alto),
            new Rectangle(240, 130, ancho, alto)
        };
        animaciones.put("izquierda", new Animacion("izquierda", izquierda, 0.15));

        Rectangle[] arriba = {
            new Rectangle(0, 260, ancho, alto),
            new Rectangle(120, 260, ancho, alto),
            new Rectangle(240, 260, ancho, alto)
        };
        animaciones.put("arriba", new Animacion("arriba", arriba, 0.15));

        Rectangle[] derecha = {
            new Rectangle(0, 390, ancho, alto),
            new Rectangle(120, 390, ancho, alto),
            new Rectangle(240, 390, ancho, alto)
        };
        animaciones.put("derecha", new Animacion("derecha", derecha, 0.15));
    }
}