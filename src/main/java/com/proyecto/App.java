package com.proyecto;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import javax.swing.JOptionPane;

import com.proyecto.clases.Botiquin;
import com.proyecto.clases.Disparo;
import com.proyecto.clases.GestorColisiones;
import com.proyecto.clases.GestorObstaculos;
import com.proyecto.clases.EnemigoAnimado;
import com.proyecto.clases.Item;
import com.proyecto.clases.JugadorAnimado;
import com.proyecto.clases.MunicionRapida;
import com.proyecto.clases.Suministro;
import com.proyecto.clases.Tile;
import com.proyecto.clases.ZombieBrute;
import com.proyecto.clases.ZombieRunner;
import com.proyecto.clases.ZombieWalker;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyEvent;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;
import com.proyecto.mapas.Mapa;
import com.proyecto.mapas.GestorMapas;

public class App extends Application {
    private com.proyecto.mapas.GestorMapas niveles = com.proyecto.mapas.FabricaMapas.crear();
    private static class Estado {
        ArrayList<Item> items = new ArrayList<>();
        ArrayList<EnemigoAnimado> enemigos = new ArrayList<>();
        ArrayList<double[]> manchas = new ArrayList<>(), cuerpos = new ArrayList<>();
        int total;
    }
    private final HashMap<Integer, Estado> estados = new HashMap<>();
    private Estado estado;
    private long ultimaPuerta;
    private final GestorObstaculos obstaculos = new GestorObstaculos();
    private void cargarNivel(boolean regreso) {
        Mapa m = niveles.getMapaActual();
        mapa = m.getEstructuras();
        anchomapa = 1000; altomapa = 1500;
        cargartiles(); cargarzonascolision(); obstaculos.reiniciar();
        int n = niveles.getIndiceActual();
        estado = estados.get(n);
        if (estado == null) {
            estado = new Estado(); estados.put(n, estado);
            items = estado.items; enemigos = estado.enemigos;
            cargaritems(); cargarenemigos(); estado.total = enemigos.size();
        }
        items = estado.items; enemigos = estado.enemigos;
        manchas = estado.manchas;
        totalenemigos = estado.total; enemigosmuertos = totalenemigos - enemigos.size();
        disparos.clear(); particulas.clear(); heridos.clear();
        jugador = new JugadorAnimado(475, 1350, "sobreviviente", 2.4, "quieto");
        ultimaPuerta = System.currentTimeMillis();
        camaray = altomapa - altoventana;
        actualizarcamara();
    }


    private static class Puntaje {
        private String nombre;
        private int puntaje;

        Puntaje(String nombre, int puntaje) {
            this.nombre = nombre;
            this.puntaje = puntaje;
        }
    }

    private int anchoventana = 1000;
    private int altoventana = 500;
    private int tilesize = 50;
    private boolean mostrarcolisiones = false;
    private int vidasiniciales = 3;
    private int vidasmaximas = 5;
    private long invulnerabilidad = 1000;
    private int cantidadenemigos = 35;
    private int jugadoriniciox = 80;
    private int jugadorinicioy = 195;
    private int itemsize = 28;

    private Scene escena;
    private Group root;
    private Canvas canvas;
    private GraphicsContext graficos;
    private Stage ventanaPrincipal;
    private Image imginicio;
    private Image imgcomojugar;
    private Image imgfinal;
    private int pantalla = 0;
    private int puntuacion = 0;
    private int municion = 60;
    private ArrayList<double[]> manchas = new ArrayList<>();
    private final ArrayList<double[]> particulas = new ArrayList<>();
    private final HashMap<EnemigoAnimado, double[]> heridos = new HashMap<>();
    private int vidas = vidasiniciales;
    private long ultimodisparo = 0;
    private long ultimodano = -invulnerabilidad;
    private boolean juegoTerminado = false;
    private boolean gano = false;
    private boolean puntajeGuardado = false;
    private int totalenemigos = 0;
    private int enemigosmuertos = 0;
    private String nombrejugador = "";
    private List<Puntaje> top = new ArrayList<>();
    private Rectangle botonreiniciar = new Rectangle((anchoventana - 210) / 2.0, 425, 210, 40);
    private double camarax = 0;
    private double camaray = 0;
    private double camarayminima = 0;
    private int anchomapa;
    private int altomapa;

    private JugadorAnimado jugador;

    public static boolean derecha = false;
    public static boolean izquierda = false;
    public static boolean arriba = false;
    public static boolean abajo = false;

    public static HashMap<String, Image> imagenes;

    private ArrayList<Item> items;
    private ArrayList<Tile> tilesfondo;
    private ArrayList<Disparo> disparos;
    private ArrayList<EnemigoAnimado> enemigos;
    private ArrayList<Tile> tilessuelo;
    private ArrayList<Tile> tilesobjetos;
    private ArrayList<Rectangle> zonascolision;

    private int[][] mapa;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage ventana) {
        ventanaPrincipal = ventana;
        inicializarComponentes();

        graficos = canvas.getGraphicsContext2D();
        graficos.setImageSmoothing(false);

        root.getChildren().add(canvas);
        ventana.setScene(escena);
        ventana.setTitle("Outbreak: Zona Cero");
        ventana.setResizable(false);
        gestionareventos();
        ventana.show();
        ciclojuego();
    }

    public void inicializarComponentes() {
        jugador = new JugadorAnimado(jugadoriniciox, jugadorinicioy, "sobreviviente", 2.4, "quieto");

        root = new Group();
        escena = new Scene(root, anchoventana, altoventana);
        canvas = new Canvas(anchoventana, altoventana);
        imagenes = new HashMap<>();

        items = new ArrayList<>();
        disparos = new ArrayList<>();
        enemigos = new ArrayList<>();
        anchomapa = 1000; altomapa = 1500;

        cargarimagenes();
        cargarNivel(false);
        top = leertoppuntajes();

        camarayminima = Math.max(0, altomapa - canvas.getHeight());
        camaray = camarayminima;
        actualizarcamara();
    }

    public void cargarimagenes() {
        for(int n=0;n<4;n++) imagenes.put("escenario"+n,new Image(getClass().getResource("escenario"+n+".png").toExternalForm()));
        imagenes.put("obstaculos", new Image(getClass().getResource("obstaculos.png").toExternalForm()));
        imagenes.put("ciudad", new Image(getClass().getResource("ciudad.png").toExternalForm()));
        imagenes.put("edificios", new Image(getClass().getResource("edificios.png").toExternalForm()));
        imagenes.put("barricadas", new Image(getClass().getResource("barricadas.png").toExternalForm()));
        imagenes.put("refugio", new Image(getClass().getResource("refugio.png").toExternalForm()));
        imagenes.put("extraccion", new Image(getClass().getResource("extraccion.png").toExternalForm()));
        imagenes.put("hidrante", new Image(getClass().getResource("hidrante.png").toExternalForm()));
        imagenes.put("sobreviviente", new Image(getClass().getResource("sobreviviente.png").toExternalForm()));
        imagenes.put("walker", new Image(getClass().getResource("walker.png").toExternalForm()));
        imagenes.put("runner", new Image(getClass().getResource("runner.png").toExternalForm()));
        imagenes.put("brute", new Image(getClass().getResource("brute.png").toExternalForm()));
        imagenes.put("botiquin", new Image(getClass().getResource("botiquin.png").toExternalForm()));
        imagenes.put("suministro", new Image(getClass().getResource("suministro.png").toExternalForm()));
        imagenes.put("municion", new Image(getClass().getResource("municion.png").toExternalForm()));
        imagenes.put("interfaz", new Image(getClass().getResource("interfaz.png").toExternalForm()));
        imginicio = new Image(getClass().getResource("inicio.png").toExternalForm());
        imgcomojugar = new Image(getClass().getResource("comojugar.png").toExternalForm());
        imgfinal = new Image(getClass().getResource("final.png").toExternalForm());
    }

    public void pintar() {
        if (pantalla == 0) {
            pintarpantallainicio();
            return;
        }

        if (pantalla == 1) {
            pintarpantallacomojugar();
            return;
        }

        if (juegoTerminado) {
            pintarpantallafinal();
            return;
        }

        graficos.setFill(Color.web("#2b2e2b"));
        graficos.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        graficos.save();
        graficos.translate(-camarax, -camaray);

        for (Tile t : tilesfondo) {
            t.pintar(graficos);
        }

        for (Tile t : tilessuelo) {
            t.pintar(graficos);
        }

        graficos.setFill(Color.web("#79252b", 0.75));
        for (double[] m : manchas) graficos.fillOval(m[0]-m[2]/2, m[1]-m[2]/4, m[2], m[2]/2);
        for (Tile t : tilesobjetos) {
            t.pintar(graficos);
        }

        for(double[] c : estado.cuerpos) {
            graficos.save(); graficos.translate(c[0]+23,c[1]+40); graficos.rotate(90);
            Image im=imagenes.get("walker"); graficos.drawImage(im,0,0,im.getWidth()/3,im.getHeight()/3,-23,-29,46,58); graficos.restore();
        }
        graficos.setStroke((niveles.getIndiceActual()<3 || enemigos.stream().noneMatch(e -> e instanceof com.proyecto.clases.ZombieJefe))?Color.LIMEGREEN:Color.DARKRED); graficos.strokeRect(450,50,100,50);
        for (Rectangle r : obstaculos.activos()) { graficos.drawImage(imagenes.get("escenario"+niveles.getIndiceActual()), 400,50,50,50,r.getX(),r.getY(),r.getWidth(),r.getHeight()); }
        for (Item itemMapa : items) {
            itemMapa.pintar(graficos);
        }

        if (!esinvulnerable() || (System.currentTimeMillis() / 100) % 2 == 0) {
            jugador.pintar(graficos);
        }

        for (Disparo disparo : disparos) {
            disparo.pintar(graficos);
        }

        for (EnemigoAnimado enemigo : enemigos) {
            enemigo.pintar(graficos);
        }

        graficos.setFill(Color.web("#c6373e"));
        for (double[] p : particulas) graficos.fillOval(p[0], p[1], 4, 4);
        if (mostrarcolisiones) {
            graficos.setStroke(Color.RED);
            for (Rectangle r : zonascolision) graficos.strokeRect(r.getX(), r.getY(), r.getWidth(), r.getHeight());
            for (Rectangle r : obstaculos.activos()) graficos.strokeRect(r.getX(), r.getY(), r.getWidth(), r.getHeight());
        }

        graficos.restore();

        graficos.setFill(Color.rgb(8,12,25,0.23)); graficos.fillRect(0,0,1000,500);
        pintarhud();
        graficos.setFill(Color.WHITE); graficos.setFont(Font.font(16));
        graficos.fillText(niveles.getMapaActual().getNombre()+" | Restantes: "+enemigos.size()+" | "+((niveles.getIndiceActual()<3 || enemigos.stream().noneMatch(e -> e instanceof com.proyecto.clases.ZombieJefe))?"Salida abierta":"Derrota al jefe"),210,22);
    }

    private void pintarpantallainicio() {
        graficos.setFill(Color.BLACK);
        graficos.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        pintarimagencubriendo(imginicio, 0, 0, canvas.getWidth(), canvas.getHeight());
    }

    private void pintarpantallacomojugar() {
        graficos.setFill(Color.BLACK);
        graficos.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        graficos.setFill(Color.WHITE);
        graficos.setFont(Font.font(26));
        graficos.fillText("CÓMO JUGAR", 60, 65);
        graficos.setFont(Font.font(19));
        String[] reglas = {"WASD: movimiento en ocho direcciones", "ENTER: disparar hacia arriba", "Avanza hacia el norte; no puedes regresar a zonas fuera de pantalla.", "Evita paredes y obstáculos: el contacto termina la partida.", "Recoge munición, botiquines y suministros.", "Derrota al jefe del helipuerto para completar la extracción.", "F3: mostrar colisiones | ESC: salir | R: reiniciar tras finalizar", "Pulsa una tecla para comenzar."};
        for (int i=0;i<reglas.length;i++) graficos.fillText(reglas[i],60,115+i*43);
    }

    private void pintarimagencubriendo(Image imagen, double x, double y, double ancho, double alto) {
        double escala = Math.max(ancho / imagen.getWidth(), alto / imagen.getHeight());
        double anchoOrigen = ancho / escala;
        double altoOrigen = alto / escala;
        double origenX = (imagen.getWidth() - anchoOrigen) / 2.0;
        double origenY = (imagen.getHeight() - altoOrigen) / 2.0;

        graficos.drawImage(imagen, origenX, origenY, anchoOrigen, altoOrigen, x, y, ancho, alto);
    }

    private void pintarimagencompleta(Image imagen, double x, double y, double ancho, double alto) {
        double escala = Math.min(ancho / imagen.getWidth(), alto / imagen.getHeight());
        double anchoDestino = imagen.getWidth() * escala;
        double altoDestino = imagen.getHeight() * escala;
        double destinoX = x + (ancho - anchoDestino) / 2.0;
        double destinoY = y + (alto - altoDestino) / 2.0;

        graficos.drawImage(imagen, destinoX, destinoY, anchoDestino, altoDestino);
    }

    private void pintarhud() {
        Image interfaz = imagenes.get("interfaz");
        double destinoX = -48;
        double destinoY = -49;
        double destinoAncho = 260;
        double destinoAlto = 173;

        graficos.drawImage(interfaz, destinoX, destinoY, destinoAncho, destinoAlto);

        graficos.setFont(Font.font("Georgia", FontWeight.BOLD, 12));
        graficos.setTextAlign(TextAlignment.RIGHT);

        pintarnumerohud(String.valueOf(vidas), destinoX + 205, destinoY + 63);
        pintarnumerohud(String.valueOf(puntuacion), destinoX + 205, destinoY + 81);
        pintarnumerohud(enemigosmuertos + " / " + totalenemigos, destinoX + 211, destinoY + 103);

        graficos.setTextAlign(TextAlignment.LEFT);

        graficos.setFont(Font.font("Georgia", FontWeight.BOLD, 15));
        pintarnumerohud("MUNICION: " + municion + " / 100", 16, 115);
        if (jugador.tieneDisparoRapido()) {
            graficos.setFont(Font.font("Georgia", FontWeight.BOLD, 13));
            pintarnumerohud("DISPARO RAPIDO ACTIVO", 16, 135);
        }
    }

    private void pintarnumerohud(String texto, double x, double y) {
        graficos.setFill(Color.color(0, 0, 0, 0.8));
        graficos.fillText(texto, x + 2, y + 2);
        graficos.setFill(Color.web("#fff2b8"));
        graficos.fillText(texto, x, y);
    }

    private void pintarpantallafinal() {
        graficos.setFill(Color.BLACK);
        graficos.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        pintarimagencubriendo(imgfinal, 0, 0, canvas.getWidth(), canvas.getHeight());

        graficos.setFill(Color.color(0, 0, 0, 0.68));
        graficos.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        double panelX = 270;
        double panelY = 45;
        double panelAncho = 460;
        double panelAlto = 410;
        graficos.setFill(Color.color(0.05, 0.04, 0.03, 0.84));
        graficos.fillRoundRect(panelX, panelY, panelAncho, panelAlto, 14, 14);
        graficos.setStroke(Color.web("#e7d29b"));
        graficos.setLineWidth(2);
        graficos.strokeRoundRect(panelX, panelY, panelAncho, panelAlto, 14, 14);

        graficos.setTextAlign(TextAlignment.CENTER);
        graficos.setFill(Color.WHITE);
        graficos.setFont(Font.font("Georgia", FontWeight.BOLD, 28));
        graficos.fillText(gano ? "EXTRACCION COMPLETADA" : "INFECTADO - GAME OVER", canvas.getWidth() / 2.0, 85);

        graficos.setFont(Font.font("Georgia", FontWeight.BOLD, 18));
        graficos.fillText("Puntaje: " + puntuacion + "   |   Zombies: " + enemigosmuertos + " / " + totalenemigos,
                canvas.getWidth() / 2.0, 118);

        graficos.setFont(Font.font("Georgia", FontWeight.BOLD, 15));
        graficos.setFill(Color.web("#fff2b8"));
        graficos.fillText("TOP 10 SOBREVIVIENTES", canvas.getWidth() / 2.0, 150);

        graficos.setFont(Font.font("Monospaced", FontWeight.BOLD, 13));
        graficos.setFill(Color.WHITE);
        int limite = Math.min(10, top.size());
        for (int i = 0; i < limite; i++) {
            Puntaje p = top.get(i);
            String linea = String.format("%2d. %-16s %6d", (i + 1), p.nombre, p.puntaje);
            graficos.fillText(linea, canvas.getWidth() / 2.0, 174 + (i * 20));
        }

        graficos.setFont(Font.font("Georgia", FontWeight.NORMAL, 15));
        graficos.fillText("Presione R para volver a jugar  |  ESC para salir", canvas.getWidth() / 2.0, 415);

        graficos.setTextAlign(TextAlignment.LEFT);
    }

    private Tile tileEscenario(int id,int c,int f) {
        int i=id-1; return new Tile(c*50,f*50,50,50,(i%10)*50,(i/10)*50,"escenario"+niveles.getIndiceActual(),0);
    }
    public void cargartiles() {
        tilesfondo = new ArrayList<>(); tilessuelo = new ArrayList<>(); tilesobjetos = new ArrayList<>();
        Mapa m = niveles.getMapaActual();
        for(int f=0; f<m.getFilas(); f++) for(int c=0;c<m.getColumnas();c++) {
            tilesfondo.add(tileEscenario(m.getSuelo()[f][c],c,f));
            if(mapa[f][c]!=0) tilesobjetos.add(tileEscenario(mapa[f][c],c,f));
            if(m.getDecoracion()[f][c]!=0) tilesobjetos.add(tileEscenario(m.getDecoracion()[f][c],c,f));
        }
    }

    public void cargarzonascolision() {
        zonascolision = GestorColisiones.desdeMatriz(niveles.getMapaActual().getColisiones(), tilesize);
    }

    public void gestionarEventos() {
        gestionareventos();
    }

    
public void gestionareventos() {
    escena.setOnKeyPressed((KeyEvent evento) -> {
        if (pantalla < 2) {
            if ("ESCAPE".equals(evento.getCode().toString())) {
                cerrarventana();
            } else {
                pantalla++;
            }
            return;
        }

        if (juegoTerminado) {
            if ("R".equals(evento.getCode().toString())) {
                reiniciarjuego();
            } else if ("ESCAPE".equals(evento.getCode().toString())) {
                cerrarventana();
            }
            return;
        }

        switch (evento.getCode().toString()) {
            case "ESCAPE":
                cerrarventana();
                break;

            case "D":
                derecha = true;
                break;

            case "A":
                izquierda = true;
                break;

            case "W":
                arriba = true;
                break;

            case "S":
                abajo = true;
                break;

            case "F3":
                mostrarcolisiones = !mostrarcolisiones; break;
            case "ENTER":
                long ahora = System.currentTimeMillis();

                if (municion > 0 && ahora - ultimodisparo >= jugador.getCooldownDisparoActual()) {
                    int dx = 0, dy = -1;

                    int disparoX = jugador.getX() + 21 + dx * 24;
                    int disparoY = jugador.getY() + 25 + dy * 24;

                    disparos.add(new Disparo(disparoX, disparoY, 8, dx, dy));
                    ultimodisparo = ahora;
                    municion--;
                }
                break;

            default:
                break;
        }
    });

    escena.setOnKeyReleased((KeyEvent evento) -> {
        switch (evento.getCode().toString()) {
            case "D":
                derecha = false;
                break;

            case "A":
                izquierda = false;
                break;

            case "W":
                arriba = false;
                break;

            case "S":
                abajo = false;
                break;

            default:
                break;
        }
    });

    escena.setOnMousePressed(evento -> {
        if (!juegoTerminado) {
            return;
        }

        if (botonreiniciar.contains(evento.getX(), evento.getY())) {
            reiniciarjuego();
        }
    });
}


    private void cerrarventana() {
        if (ventanaPrincipal != null) {
            ventanaPrincipal.close();
        }
    }

    public void ciclojuego() {
        long tiempoInicial = System.nanoTime();

        AnimationTimer animationTimer = new AnimationTimer() {
            @Override
            public void handle(long tiempoActualNanoSegundos) {
                double t = (tiempoActualNanoSegundos - tiempoInicial) / 1000000000.0;
                pintar();
                actualizar(t);
            }
        };

        animationTimer.start();
    }

    public void actualizar(double t) {
        if (pantalla < 2) {
            return;
        }

        if (juegoTerminado) {
            return;
        }

        double limiteInferiorCamara = camaray + altoventana;
        jugador.actualizarAnimacion(t);
        if (jugador.mover(zonascolision, limiteInferiorCamara)) {
            vidas = 0;
            finalizarjuego(false);
            return;
        }
        verificaritems();
        actualizarcamara();
        actualizarObstaculos();
        if (juegoTerminado) return;

        for (Disparo disparo : disparos) {
            disparo.mover();
            if (disparo.estaFueraDelMapa(anchomapa, altomapa) || disparo.estaFueraDePantalla(camarax, camaray, anchoventana, altoventana) || disparochoca(disparo)) {
                disparo.setActivo(false);
            }
        }

        for (double[] p : particulas) { p[0] += p[2]; p[1] += p[3]; p[4]--; }
        particulas.removeIf(p -> p[4] <= 0);
        for (EnemigoAnimado enemigo : enemigos) {
            enemigo.actualizarAnimacion(t);
            ArrayList<Rectangle> bloqueos = new ArrayList<>(zonascolision);
            Rectangle j = jugador.obtenerRectangulo();
            bloqueos.add(new Rectangle(j.getX()-8, j.getY()-12, j.getWidth()+16, j.getHeight()+24));
            for (EnemigoAnimado otro : enemigos) {
                if (otro != enemigo && otro.isActivo()) {
                    bloqueos.add(new Rectangle(otro.getX()+18, otro.getY()+44, 16, 10));
                }
            }
            enemigo.moverHaciaJugador(jugador.getX(), jugador.getY(), bloqueos);
            double[] anterior = heridos.get(enemigo);
            double ex = enemigo.getX()+23, ey = enemigo.getY()+53;
            if (anterior != null && Math.hypot(ex-anterior[0], ey-anterior[1]) >= 18) {
                agregarMancha(ex, ey, 7);
                heridos.put(enemigo, new double[]{ex, ey});
            }
        }

        for (Disparo disparo : disparos) {
            for (EnemigoAnimado enemigo : enemigos) {
                if (disparo.isActivo() && enemigo.isActivo() && disparogolpea(disparo, enemigo)) {
                    disparo.setActivo(false);
                    double ex = enemigo.getX()+23, ey = enemigo.getY()+53;
                    agregarMancha(ex, ey, 10);
                    for (int i=0; i<8; i++) {
                        double a = Math.random()*Math.PI*2;
                        particulas.add(new double[]{ex, ey-18, Math.cos(a)*2, Math.sin(a)*2, 18});
                    }
                    if (enemigo.recibirDisparo()) {
                        agregarMancha(ex, ey, 24);
                        heridos.remove(enemigo);
                        estado.cuerpos.add(new double[]{enemigo.getX(), enemigo.getY()});
                        enemigosmuertos++;
                        puntuacion += enemigo.getPuntosOtorgados();
                    } else {
                        heridos.put(enemigo, new double[]{ex, ey});
                    }
                }
            }
        }

        for (EnemigoAnimado enemigo : enemigos) {
            if (enemigo.isActivo()
                    && new Rectangle(jugador.obtenerRectangulo().getX()-12, jugador.obtenerRectangulo().getY()-16, jugador.obtenerRectangulo().getWidth()+24, jugador.obtenerRectangulo().getHeight()+32).intersects(enemigo.obtenerRectangulo().getBoundsInLocal())) {
                daniojugador();
            }
        }

        disparos.removeIf(d -> !d.isActivo());
        enemigos.removeIf(e -> !e.isActivo());

        if(System.currentTimeMillis()-ultimaPuerta>800) {
            Rectangle pies = jugador.obtenerRectangulo();
            if(pies.intersects(450,50,100,50) && (niveles.getIndiceActual()<3 || enemigos.stream().noneMatch(e -> e instanceof com.proyecto.clases.ZombieJefe))) {
                if(niveles.avanzarMapa()) cargarNivel(false); else finalizarjuego(true);
            }
        }
    }

    private void daniojugador() {
        if (esinvulnerable()) {
            return;
        }

        vidas--;
        ultimodano = System.currentTimeMillis();

        if (vidas <= 0) {
            vidas = 0;
            finalizarjuego(false);
        }
    }

    private boolean esinvulnerable() {
        return System.currentTimeMillis() - ultimodano < invulnerabilidad;
    }

    private void finalizarjuego(boolean ganoPartida) {
        if (juegoTerminado) {
            return;
        }

        juegoTerminado = true;
        gano = ganoPartida;
        derecha = false;
        izquierda = false;
        arriba = false;
        abajo = false;
        guardarpuntajefinal();
    }

    private void reiniciarjuego() {
        puntuacion = 0;
        municion = 60;
        manchas.clear();
        particulas.clear();
        heridos.clear();
        vidas = vidasiniciales;
        enemigosmuertos = 0;
        ultimodisparo = 0;
        ultimodano = -invulnerabilidad;
        juegoTerminado = false;
        gano = false;
        puntajeGuardado = false;

        derecha = false;
        izquierda = false;
        arriba = false;
        abajo = false;

        estados.clear(); niveles.reiniciar(); cargarNivel(false);
        top = leertoppuntajes();

        camarayminima = Math.max(0, altomapa - canvas.getHeight());
        camaray = camarayminima;
        actualizarcamara();
    }

    private void cargaritems() {
        for(int y : new int[]{1250,950,650,350,150}) {
            items.add(new MunicionRapida(480,y));
        }
        items.add(new Botiquin(530,950)); items.add(new Botiquin(530,350));
        items.add(new Suministro(420,650));
    }

    private boolean puedeponeritem(int x, int y) {
        Rectangle rectItem = new Rectangle(x, y, itemsize, itemsize);
        Rectangle rectItemConMargen = new Rectangle(x - 12, y - 12, itemsize + 24, itemsize + 24);

        if (enzonacentro(x, y)) {
            return false;
        }

        if (rectItemConMargen.getX() < 0 || rectItemConMargen.getY() < 0
                || rectItemConMargen.getX() + rectItemConMargen.getWidth() >= anchomapa
                || rectItemConMargen.getY() + rectItemConMargen.getHeight() >= altomapa) {
            return false;
        }

        for (Rectangle zona : zonascolision) {
            if (rectItemConMargen.intersects(zona.getBoundsInLocal())) {
                return false;
            }
        }

        for (Item itemMapa : items) {
            if (rectItem.intersects(itemMapa.obtenerRectangulo().getBoundsInLocal())) {
                return false;
            }
        }

        return true;
    }

    private void verificaritems() {
        Rectangle rectJugador = jugador.obtenerRectangulo();

        for (Item itemMapa : items) {
            if (!itemMapa.isCapturado()
                    && rectJugador.intersects(itemMapa.obtenerRectangulo().getBoundsInLocal())) {
                if (itemMapa instanceof MunicionRapida) municion = Math.min(100, municion + 20);
                itemMapa.aplicarEfecto(this, jugador);
            }
        }
    }

    private void agregarMancha(double x, double y, double tam) {
        if (manchas.size() < 2000) manchas.add(new double[]{x,y,tam});
    }

    public void incrementarVidas(int cantidad) {
        vidas = Math.min(vidasmaximas, vidas + cantidad);
    }

    public void sumarPuntuacion(int puntos) {
        puntuacion += puntos;
    }

    private boolean disparochoca(Disparo disparo) {
        Rectangle rectDisparo = disparo.obtenerRectangulo();

        return GestorColisiones.choca(rectDisparo, zonascolision) || obstaculos.choca(rectDisparo);
    }

    private void cargarenemigos() {
        int n = niveles.getIndiceActual();
        int[][] cantidades = {{3,2,0},{3,3,2},{4,5,3},{4,7,5}};
        int[] mezcla = cantidades[n];
        int total = mezcla[0]+mezcla[1]+mezcla[2];
        int[] restantes = mezcla.clone();
        for (int i=0; i<total; i++) {
            int x=350+(i%4)*95, y=240+(i/4)*250;
            int tipo=i%3;
            while(restantes[tipo]==0) tipo=(tipo+1)%3;
            restantes[tipo]--;
            EnemigoAnimado enemigo = tipo==0 ? new ZombieWalker(x,y,420+n*90)
                : tipo==1 ? new ZombieRunner(x,y,420+n*90) : new ZombieBrute(x,y,420+n*90);
            enemigo.ajustarDificultad(n);
            enemigos.add(enemigo);
        }
        if(n==3) enemigos.add(new com.proyecto.clases.ZombieJefe(480,110));
    }

    private void agregarposenemigoEnTile(ArrayList<int[]> posicionesbuenas, int columna, int fila) {
        int x = columna * tilesize + 7;
        int y = fila * tilesize + 2;
        agregarposenemigo(posicionesbuenas, x, y);
    }

    private void agregarposenemigo(ArrayList<int[]> posicionesbuenas, int x, int y) {
        if (!puedeponerenemigo(posicionesbuenas, x, y)) {
            return;
        }
        posicionesbuenas.add(new int[] {x, y});
    }

    private boolean puedeponerenemigo(ArrayList<int[]> posicionesbuenas, int x, int y) {
        if (enzonacentro(x, y)) {
            return false;
        }

        Rectangle rectEnemigo = new Rectangle(x + 6, y + 28, 34, 28);
        if (rectEnemigo.getX() + rectEnemigo.getWidth() >= anchomapa
                || rectEnemigo.getY() + rectEnemigo.getHeight() >= altomapa) {
            return false;
        }

        for (Rectangle zona : zonascolision) {
            if (rectEnemigo.intersects(zona.getBoundsInLocal())) {
                return false;
            }
        }

        double distanciaJugador = Math.hypot(x - jugadoriniciox, y - jugadorinicioy);
        if (distanciaJugador < 180) {
            return false;
        }

        for (int[] posicion : posicionesbuenas) {
            double distanciaEnemigo = Math.hypot(x - posicion[0], y - posicion[1]);
            if (distanciaEnemigo < 85) {
                return false;
            }
        }

        return true;
    }

    private boolean enzonacentro(int x, int y) {
        int columna = x / tilesize;
        int fila = y / tilesize;
        return fila >= 13 && fila <= 15 && columna >= 2 && columna <= 14;
    }

    private boolean disparogolpea(Disparo disparo, EnemigoAnimado enemigo) {
        Rectangle rectDisparo = disparo.obtenerRectangulo();
        Rectangle rectEnemigo = enemigo.obtenerRectangulo();
        Rectangle rectEnemigoGrande = new Rectangle(
                rectEnemigo.getX() - 12,
                rectEnemigo.getY() - 12,
                rectEnemigo.getWidth() + 24,
                rectEnemigo.getHeight() + 24
        );
        return rectDisparo.intersects(rectEnemigoGrande.getBoundsInLocal());
    }

    private void guardarpuntajefinal() {
        if (puntajeGuardado) {
            return;
        }

        top = leertoppuntajes();
        if (!entraaltop()) {
            puntajeGuardado = true;
            return;
        }

        String nombreJugador = pedirnombretop();
        nombrejugador = nombreJugador;
        top.add(new Puntaje(nombreJugador, puntuacion));
        ordenartop();

        Path archivo = obtenerrutapuntajes();

        try {
            guardarcsv(archivo);
            puntajeGuardado = true;
        } catch (IOException e) {
            throw new RuntimeException("No se pudo guardar el puntaje final", e);
        }
    }

    private boolean entraaltop() {
        if (top.size() < 10) {
            return true;
        }

        int puntajeMasBajo = top.get(top.size() - 1).puntaje;
        return puntuacion > puntajeMasBajo;
    }

    private String pedirnombreinicio() {
        return pedirnombre("Ingresa tu nombre para guardar tus puntuaciones:");
    }

    private String pedirnombretop() {
        return pedirnombre("Entraste al top 10 con " + puntuacion + " puntos.\nIngresa tu nombre:");
    }

    private String pedirnombre(String mensaje) {
        String nombre = "";
        while (nombre.isEmpty()) {
            nombre = JOptionPane.showInputDialog(null, mensaje, nombrejugador);
            if (nombre == null) return "Jugador";
            nombre = limpiarnombre(nombre);

            if (nombre.isEmpty()) {
                JOptionPane.showMessageDialog(null, "El nombre es obligatorio.");
            }
        }
        return nombre;
    }

    private String limpiarnombre(String nombre) {
        return nombre.trim().replace(",", "").replace("\n", " ").replace("\r", " ");
    }

    private List<Puntaje> leertoppuntajes() {
        Path archivo = obtenerrutapuntajes();
        ArrayList<Puntaje> puntajes = new ArrayList<>();

        if (!Files.exists(archivo)) {
            return puntajes;
        }

        try {
            BufferedReader lector = new BufferedReader(new FileReader(archivo.toFile()));
            String linea;
            while ((linea = lector.readLine()) != null) {
                if (!linea.trim().isEmpty()) {
                    String[] datos = linea.split(",");
                    if (datos.length == 2) {
                        puntajes.add(new Puntaje(limpiarnombre(datos[0]), Integer.parseInt(datos[1])));
                    } else {
                        puntajes.add(new Puntaje("Jugador", Integer.parseInt(linea.trim())));
                    }
                }
            }
            lector.close();
        } catch (IOException | NumberFormatException e) {
            return new ArrayList<>();
        }

        puntajes.sort((a, b) -> Integer.compare(b.puntaje, a.puntaje));
        if (puntajes.size() > 10) {
            return new ArrayList<>(puntajes.subList(0, 10));
        }
        return puntajes;
    }

    private void guardarcsv(Path archivo) throws IOException {
        PrintWriter escritor = new PrintWriter(new FileWriter(archivo.toFile()));
        for (Puntaje registro : top) {
            escritor.println(registro.nombre + "," + registro.puntaje);
        }
        escritor.close();
    }

    private void ordenartop() {
        top.sort((a, b) -> Integer.compare(b.puntaje, a.puntaje));

        if (top.size() > 10) {
            top = new ArrayList<>(top.subList(0, 10));
        }
    }

    private Path obtenerrutapuntajes() {
        Path[] rutasPosibles = new Path[] {
            Paths.get("demo", "puntajes.txt"),
            Paths.get("puntajes.txt")
        };

        for (Path ruta : rutasPosibles) {
            Path padre = ruta.toAbsolutePath().getParent();
            if (padre != null && Files.exists(padre)) {
                return ruta;
            }
        }

        return Paths.get("puntajes.txt");
    }

    private void actualizarcamara() {
        camarax = 0;
        camaray = Math.max(0, Math.min(camaray, jugador.getY() - 220));
    }

    private void actualizarObstaculos() {
        obstaculos.actualizar(camaray, altomapa, altoventana, zonascolision, niveles.getIndiceActual());
        if (obstaculos.choca(jugador.obtenerRectangulo())) {
            vidas=0;
            finalizarjuego(false);
        }
    }
}
