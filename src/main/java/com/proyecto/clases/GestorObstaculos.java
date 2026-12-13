package com.proyecto.clases;

import java.util.ArrayList;
import java.util.Random;
import javafx.scene.shape.Rectangle;

/** Obstáculos letales generados por distancia, fuera de la vista. */
public final class GestorObstaculos {
    private final ArrayList<Rectangle> activos = new ArrayList<>();
    private final Random azar = new Random();
    private int siguiente;
    public void reiniciar() { activos.clear(); siguiente=0; }
    public Iterable<Rectangle> activos() { return activos; }
    public void actualizar(double camara, int altoMapa, int altoVista, Iterable<Rectangle> fijos, int nivel) {
        int avance=(int)(altoMapa-altoVista-camara);
        while (avance>=siguiente && siguiente<=800) {
            int y=Math.max(110,(int)camara-65);
            int x=azar.nextBoolean()?300:650;
            Rectangle r=new Rectangle(x,y,50,50);
            if (!GestorColisiones.choca(r,fijos) && !GestorColisiones.choca(r,activos)) activos.add(r);
            siguiente+=new int[]{220,180,145,110}[Math.max(0,Math.min(3,nivel))];
        }
        activos.removeIf(r -> r.getY()>=camara+altoVista);
    }
    public boolean choca(Rectangle cuerpo) { return GestorColisiones.choca(cuerpo,activos); }
}
