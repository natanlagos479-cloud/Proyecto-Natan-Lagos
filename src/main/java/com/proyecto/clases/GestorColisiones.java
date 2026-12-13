package com.proyecto.clases;

import java.util.ArrayList;
import javafx.scene.shape.Rectangle;

/** Geometría compartida por movimiento, obstáculos y proyectiles. */
public final class GestorColisiones {
    private GestorColisiones() {}
    public static ArrayList<Rectangle> desdeMatriz(int[][] matriz, int tile) {
        ArrayList<Rectangle> zonas = new ArrayList<>();
        for (int f=0; f<matriz.length; f++)
            for (int c=0; c<matriz[f].length; c++)
                if (matriz[f][c]!=0) zonas.add(new Rectangle(c*tile,f*tile,tile,tile));
        return zonas;
    }
    public static boolean choca(Rectangle cuerpo, Iterable<Rectangle> zonas) {
        for (Rectangle zona : zonas)
            if (cuerpo.intersects(zona.getBoundsInLocal())) return true;
        return false;
    }
}
