package com.canelo.juego;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

import com.canelo.App;
import com.canelo.clases.Antorcha;
import com.canelo.clases.Camazotz;
import com.canelo.clases.Corazon;
import com.canelo.clases.Disparo;
import com.canelo.clases.Efecto;
import com.canelo.clases.Enemigo;
import com.canelo.clases.Glifo;
import com.canelo.clases.Jade;
import com.canelo.clases.Jaula;
import com.canelo.clases.JugadorAnimado;
import com.canelo.clases.ObjetoJuego;
import com.canelo.clases.Sello;
import com.canelo.clases.Vasija;
import com.canelo.mapa.MapaTiles;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class Mundo {
    private static final int PUNTOS_VICTORIA = 1000;
    private static final int PUNTOS_POR_VIDA = 500;
    private static final int PUNTOS_GLIFO = 500;
    private static final int PUNTOS_PUERTA = 100;
    private static final int PAUSA_FINAL = 75;

    private final ArrayList<ObjetoJuego> objetos = new ArrayList<>();
    private final ArrayList<ObjetoJuego> nuevas = new ArrayList<>();

    private final MapaTiles mapa;
    private final Camara camara = new Camara();
    private final JugadorAnimado jugador;
    private final GeneradorNivel generador;
    private final PlanOleadas plan = new PlanOleadas();
    private final Rutas rutas = new Rutas();

    private ResultadoPartida resultado = ResultadoPartida.EN_CURSO;
    private String causaDerrota = "";
    private Camazotz jefe;
    private Jaula jaula;
    private int puntuacion;
    private int enemigosDerrotados;
    private int glifos;
    private int cuadrosDesdeElFinal;
    private String anuncio = "";
    private int cuadrosAnuncio;
    private int zona = -1;
    private int compuertasAvisadas;

    public Mundo(MapaTiles plantilla) {
        this(plantilla, new Random());
    }

    public Mundo(MapaTiles plantilla, Random azar) {
        this.mapa = plantilla.copia();
        this.generador = new GeneradorNivel(mapa, azar);
        this.jugador = poblar();
        camara.centrar(jugador);
        generador.generarHasta(this, camara.getY());
        unirNuevas();
        revisarZona();
    }

    private JugadorAnimado poblar() {
        JugadorAnimado canelo = null;
        for (MapaTiles.Marca marca : mapa.getMarcas()) {
            double x = marca.getColumna() * Config.TILE;
            double y = marca.getFila() * Config.TILE;
            char signo = marca.getSigno();
            if (signo == 'P') {
                canelo = new JugadorAnimado(x, y);
            } else if (signo >= 'a' && signo <= 'f') {
                agregar(new Sello(x, y, signo - 'a' + 1));
            } else if (signo >= 'X' && signo <= 'Z') {
                agregar(new Glifo(x + 4, y + 4, signo - 'X' + 1));
            } else if (signo == 'H') {
                agregar(new Corazon(x + 6, y + 6));
            } else if (signo == 'J') {
                agregar(new Jade(x + 8, y + 6));
            } else if (signo == 'V') {
                agregar(new Vasija(x, y));
            } else if (signo == 'K') {
                jaula = new Jaula(x - 24, y - 24);
                agregar(jaula);
            }
        }
        objetos.add(canelo);
        ponerAntorchas();
        return canelo;
    }

    private void ponerAntorchas() {
        for (int fila = 0; fila < Config.FILAS_MAPA - 1; fila++) {
            for (int columna = 0; columna < Config.COLUMNAS_MAPA; columna++) {
                if ((columna + fila) % 5 == 2 && esFrente(columna, fila) && !haySello(columna, fila)) {
                    agregar(new Antorcha(columna * Config.TILE + 12, fila * Config.TILE + 4));
                }
            }
        }
    }

    private boolean esFrente(int columna, int fila) {
        return mapa.getCelda(columna, fila) == MapaTiles.PARED && !mapa.esSolida(columna, fila + 1);
    }

    private boolean haySello(int columna, int fila) {
        for (MapaTiles.Marca marca : mapa.getMarcas()) {
            if (marca.getColumna() == columna && marca.getFila() == fila) {
                return true;
            }
        }
        return false;
    }

    public void actualizar() {
        if (cuadrosAnuncio > 0) {
            cuadrosAnuncio--;
        }
        if (resultado != ResultadoPartida.EN_CURSO) {
            cuadrosDesdeElFinal++;
            return;
        }

        jugador.mover(this);
        camara.seguir(jugador);
        generador.generarHasta(this, camara.getY());
        plan.activar(this);
        revisarZona();
        revisarCompuertas();
        invocarJefe();
        calcularRutas();

        for (ObjetoJuego objeto : objetos) {
            if (objeto != jugador && objeto.isActivo()) {
                objeto.mover(this);
            }
        }

        revisarDisparos();
        revisarContactos();

        objetos.removeIf(e -> !e.isActivo());
        unirNuevas();
    }

    private void calcularRutas() {
        Rectangle r = jugador.obtenerRectangulo();
        int filaCamara = (int) (camara.getY() / Config.TILE);
        rutas.calcular(mapa, casilla(r.getX() + r.getWidth() / 2),
                casilla(r.getY() + r.getHeight() / 2),
                filaCamara - 8, filaCamara + Config.FILAS_VISTA + 4);
    }

    private static int casilla(double posicion) {
        return (int) Math.floor(posicion / Config.TILE);
    }

    public double[] metaPara(Enemigo enemigo) {
        Rectangle yo = enemigo.obtenerRectangulo();
        Rectangle el = jugador.obtenerRectangulo();
        double x = yo.getX() + yo.getWidth() / 2;
        double y = yo.getY() + yo.getHeight() / 2;
        double[] meta = {el.getX() + el.getWidth() / 2, el.getY() + el.getHeight() / 2};
        if (!mapa.lineaLibre(x, y, meta[0], meta[1], 14)) {
            int[] paso = rutas.siguiente(casilla(x), casilla(y));
            if (paso != null) {
                meta[0] = (paso[0] + 0.5) * Config.TILE;
                meta[1] = (paso[1] + 0.5) * Config.TILE;
            }
        }
        return meta;
    }

    private void revisarDisparos() {
        for (ObjetoJuego disparo : objetos) {
            if (!(disparo instanceof Disparo) || !disparo.isActivo()) {
                continue;
            }
            for (ObjetoJuego objetivo : objetos) {
                if (objetivo != disparo && disparo.colisionaCon(objetivo)
                        && objetivo.alRecibirDisparo(this)) {
                    disparo.desactivar();
                    break;
                }
            }
            if (disparo.isActivo() && mapa.chocaCon(disparo.obtenerRectangulo())) {
                disparo.desactivar();
                agregar(new Efecto(disparo.centroX() - 16, disparo.getY() - 6));
            }
        }
    }

    private void revisarContactos() {
        for (ObjetoJuego objeto : objetos) {
            if (resultado != ResultadoPartida.EN_CURSO) {
                return;
            }
            if (objeto != jugador && jugador.colisionaCon(objeto)) {
                objeto.alTocarJugador(this);
            }
        }
    }

    private void unirNuevas() {
        objetos.addAll(nuevas);
        nuevas.clear();
    }

    private void revisarZona() {
        int fila = (int) (camara.getY() / Config.TILE);
        int nueva = fila >= 100 ? 0 : (fila >= 56 ? 1 : (fila >= 8 ? 2 : 3));
        if (nueva != zona) {
            zona = nueva;
            String[] nombres = {"Túnel de las Estelas", "Templo Rosalila",
                "Galería del Murciélago", "¡Camazotz despierta!"};
            anunciar(nombres[zona]);
        }
    }

    private void revisarCompuertas() {
        int[] filas = {103, 60, 19};
        if (compuertasAvisadas < filas.length
                && camara.getY() <= (filas[compuertasAvisadas] - 1) * Config.TILE) {
            compuertasAvisadas++;
            if (glifos < compuertasAvisadas) {
                anunciar("Dispara al sello: abre una puerta secreta");
            }
        }
    }

    private void invocarJefe() {
        if (jefe == null && camara.getY() <= Config.TILE) {
            jefe = new Camazotz(jaula.centroX() - Camazotz.ANCHO / 2.0, Config.TILE + 36);
            agregar(jefe);
            agregar(new Efecto(jefe.centroX() - 16, jefe.centroY() - 16));
        }
    }

    public void aparecer(Aparicion aparicion) {
        double x = aparicion.getColumna() * Config.TILE;
        double y = aparicion.getFila() * Config.TILE;
        agregar(aparicion.getTipo().crear(x, y));
        agregar(new Efecto(x + 8, y + 8));
    }

    public void agregar(ObjetoJuego objeto) {
        nuevas.add(objeto);
    }

    public void sumarPuntos(int puntos) {
        puntuacion += puntos;
    }

    public void sumarPuntos(int puntos, double x, double y) {
        sumarPuntos(puntos);
        agregar(new Efecto(x, y, "+" + puntos));
    }

    public void abrirPuerta(int puerta, double x, double y) {
        polvoEn(mapa.abrirPuerta(puerta));
        sumarPuntos(PUNTOS_PUERTA, x, y);
        anunciar("¡Puerta secreta!");
    }

    public void recogerGlifo(int compuerta, double x, double y) {
        glifos++;
        polvoEn(mapa.abrirCompuerta(compuerta));
        sumarPuntos(PUNTOS_GLIFO, x, y);
        anunciar("¡La compuerta se abrió!");
    }

    private void polvoEn(List<int[]> casillas) {
        for (int[] casilla : casillas) {
            agregar(new Efecto(casilla[0] * Config.TILE + 8, casilla[1] * Config.TILE + 8));
        }
    }

    public void enemigoDestruido(Enemigo enemigo) {
        enemigosDerrotados++;
        sumarPuntos(enemigo.getPuntos(), enemigo.centroX(), enemigo.getY());
        agregar(new Efecto(enemigo.centroX() - 16, enemigo.centroY() - 16));
        if (enemigo == jefe) {
            jaula.abrir();
            anunciar("¡Libera a Vainilla!");
        }
    }

    public boolean danarJugador() {
        if (!jugador.recibirDanio()) {
            return false;
        }
        if (jugador.getVidas() == 0) {
            derrotar("¡Te quedaste sin vidas!");
        }
        return true;
    }

    public void derrotar(String causa) {
        if (resultado == ResultadoPartida.EN_CURSO) {
            resultado = ResultadoPartida.DERROTA;
            causaDerrota = causa;
            jugador.derrotar();
        }
    }

    public void ganar() {
        if (resultado == ResultadoPartida.EN_CURSO) {
            resultado = ResultadoPartida.VICTORIA;
            sumarPuntos(PUNTOS_VICTORIA + PUNTOS_POR_VIDA * jugador.getVidas());
        }
    }

    public void anunciar(String texto) {
        anuncio = texto;
        cuadrosAnuncio = 170;
    }

    public boolean terminada() {
        return resultado != ResultadoPartida.EN_CURSO && cuadrosDesdeElFinal >= PAUSA_FINAL;
    }

    public void pintar(GraphicsContext graficos) {
        double camaraX = Math.round(camara.getX());
        double camaraY = Math.round(camara.getY());
        graficos.save();
        graficos.translate(-camaraX, -camaraY);
        pintarBaldosas(graficos, camaraX, camaraY);

        List<ObjetoJuego> visibles = new ArrayList<>();
        for (ObjetoJuego objeto : objetos) {
            if (objeto.getX() + objeto.getAncho() < camaraX - 60
                    || objeto.getX() > camaraX + Config.ANCHO + 60
                    || objeto.getY() + objeto.getAlto() < camaraY - 60
                    || objeto.getY() > camaraY + Config.ALTO + 60) {
                continue;
            }
            visibles.add(objeto);
        }
        visibles.sort(Comparator.<ObjetoJuego>comparingInt(ObjetoJuego::capa)
                .thenComparingDouble(ObjetoJuego::getY));
        for (ObjetoJuego objeto : visibles) {
            objeto.pintar(graficos);
        }
        if (App.mostrarColisiones) {
            pintarColisiones(graficos);
        }
        graficos.restore();
    }

    private void pintarBaldosas(GraphicsContext graficos, double camaraX, double camaraY) {
        int primeraColumna = Math.max(0, casilla(camaraX));
        int ultimaColumna = Math.min(Config.COLUMNAS_MAPA - 1, casilla(camaraX + Config.ANCHO));
        int primeraFila = Math.max(0, casilla(camaraY));
        int ultimaFila = Math.min(Config.FILAS_MAPA - 1, casilla(camaraY + Config.ALTO));
        for (int fila = primeraFila; fila <= ultimaFila; fila++) {
            for (int columna = primeraColumna; columna <= ultimaColumna; columna++) {
                mapa.getTile(columna, fila).pintar(graficos);
            }
        }
    }

    private void pintarColisiones(GraphicsContext graficos) {
        graficos.setStroke(Color.RED);
        graficos.setLineWidth(1);
        for (ObjetoJuego objeto : objetos) {
            if (!(objeto instanceof Efecto)) {
                Rectangle r = objeto.obtenerRectangulo();
                graficos.strokeRect(r.getX(), r.getY(), r.getWidth(), r.getHeight());
            }
        }
    }

    public double progreso() {
        return 1 - camara.getY() / (Config.ALTO_MUNDO - Config.ALTO);
    }

    public List<ObjetoJuego> getObjetos() {
        return Collections.unmodifiableList(objetos);
    }

    public MapaTiles getMapa() {
        return mapa;
    }

    public GeneradorNivel getGenerador() {
        return generador;
    }

    public JugadorAnimado getJugador() {
        return jugador;
    }

    public Camara getCamara() {
        return camara;
    }

    public int getPuntuacion() {
        return puntuacion;
    }

    public int getGlifos() {
        return glifos;
    }

    public int getEnemigosDerrotados() {
        return enemigosDerrotados;
    }

    public int getTotalEnemigos() {
        return plan.totalEnemigos() + 1;
    }

    public ResultadoPartida getResultado() {
        return resultado;
    }

    public String getCausaDerrota() {
        return causaDerrota;
    }

    public Camazotz getJefe() {
        return jefe;
    }

    public String getAnuncio() {
        return cuadrosAnuncio > 0 ? anuncio : "";
    }
}
