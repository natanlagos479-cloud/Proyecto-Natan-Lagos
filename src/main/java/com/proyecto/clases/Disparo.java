package com.proyecto.clases;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class Disparo {
    private double x;
    private double y;
    private int velocidad;
    private int direccionX;
    private int direccionY;
    private boolean activo;

    public Disparo(int x, int y) {
        this(x, y, 8, 0, -1);
    }

    public Disparo(int x, int y, int velocidad, int direccionX, int direccionY) {
        this.x = x;
        this.y = y;
        this.velocidad = velocidad;
        this.direccionX = direccionX;
        this.direccionY = direccionY;
        this.activo = true;
    }

    public void mover() {
        double longitud = Math.hypot(direccionX, direccionY);
    
        if (longitud > 0) {
            x += velocidad * direccionX / longitud;
            y += velocidad * direccionY / longitud;
    }
}

    public boolean estaFueraDelMapa(int anchoMapa, int altoMapa) {
        return x < -20 || x > anchoMapa + 20 || y < -20 || y > altoMapa + 20;
    }

    public boolean estaFueraDePantalla(double camaraX, double camaraY, double ancho, double alto) {
        Rectangle r = obtenerRectangulo();
        return r.getX()+r.getWidth() <= camaraX || r.getX() >= camaraX+ancho
            || r.getY()+r.getHeight() <= camaraY || r.getY() >= camaraY+alto;
    }

    public void pintar(GraphicsContext graficos) {
    if (!activo) {
        return;
    }

    double angulo = Math.toDegrees(
        Math.atan2(direccionY, direccionX)
    );

    graficos.save();
    graficos.translate(x, y);
    graficos.rotate(angulo);
    graficos.setFill(Color.GOLD);
    graficos.fillOval(-7, -3, 14, 6);
    graficos.restore();
}

    public Rectangle obtenerRectangulo() {
    double angulo = Math.atan2(direccionY, direccionX);

    double mitadAncho = Math.hypot(
        7 * Math.cos(angulo), 3 * Math.sin(angulo)
    );

    double mitadAlto = Math.hypot(
        7 * Math.sin(angulo), 3 * Math.cos(angulo)
    );

    return new Rectangle(
        x - mitadAncho,
        y - mitadAlto,
        mitadAncho * 2,
        mitadAlto * 2
    );
}

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public int getX() {
    return (int) Math.round(x);
    }
    public int getY() {
        return (int) Math.round(y);
}
}