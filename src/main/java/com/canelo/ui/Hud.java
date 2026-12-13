package com.canelo.ui;

import com.canelo.clases.Camazotz;
import com.canelo.clases.Glifo;
import com.canelo.clases.ObjetoJuego;
import com.canelo.graficos.FuentePixel;
import com.canelo.graficos.Imagenes;
import com.canelo.juego.Config;
import com.canelo.juego.Mundo;
import com.canelo.mapa.MapaTiles;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Hud {
    private static final Color TEXTO = Color.web("#fcfcfc");
    private static final Color ROTULO = Color.web("#f0bc3c");
    private static final double CENTRO = Config.ANCHO / 2.0;
    private static final int CELDA = 4;
    private static final int FILAS_MINIMAPA = 24;

    public void pintar(GraphicsContext g, Mundo mundo) {
        g.setFill(Color.BLACK);
        g.fillRect(0, 0, Config.ANCHO, Config.ALTO_MARCADOR);

        FuentePixel.dibujar(g, "PUNTOS", 14, 10, 3, ROTULO);
        FuentePixel.dibujar(g, String.format("%06d", mundo.getPuntuacion()), 140, 10, 3, TEXTO);

        FuentePixel.dibujar(g, "VIDAS", 300, 10, 3, ROTULO);
        for (int i = 0; i < mundo.getJugador().getVidas(); i++) {
            Imagenes.pintar(g, "corazon_hud", 402 + i * 30, 8);
        }

        FuentePixel.dibujar(g, "JADE", 580, 10, 3, ROTULO);
        for (int i = 0; i < Config.GLIFOS_TOTALES; i++) {
            if (i < mundo.getGlifos()) {
                Imagenes.pintar(g, "glifo_hud", 664 + i * 30, 8);
            } else {
                g.setFill(Color.web("#747474"));
                g.fillRect(673 + i * 30, 17, 6, 6);
            }
        }

        FuentePixel.dibujar(g, "ENEMIGOS", 766, 10, 3, ROTULO);
        FuentePixel.dibujar(g, mundo.getEnemigosDerrotados() + "/" + mundo.getTotalEnemigos(),
                922, 10, 3, TEXTO);

        int zona = 1 + MapaTiles.zona((int) (mundo.getJugador().centroY() / Config.TILE));
        FuentePixel.dibujar(g, "ZONA " + zona, 1036, 10, 3, TEXTO);

        jefe(g, mundo);
        minimapa(g, mundo);

        String anuncio = mundo.getAnuncio();
        if (!anuncio.isEmpty()) {
            int escala = anuncio.length() > 30 ? 2 : 3;
            double ancho = FuentePixel.ancho(anuncio, escala) + 24;
            g.setFill(Color.BLACK);
            g.fillRect(Math.round(CENTRO - ancho / 2), 136, ancho, 7 * escala + 22);
            FuentePixel.centrado(g, anuncio, CENTRO, 147, escala, TEXTO);
        }
    }

    private void jefe(GraphicsContext g, Mundo mundo) {
        Camazotz jefe = mundo.getJefe();
        if (jefe == null || !jefe.isActivo()) {
            return;
        }
        double ancho = jefe.getSaludMaxima() * 12;
        double x = CENTRO - ancho / 2;
        double y = Config.ALTO - 52;
        g.setFill(Color.BLACK);
        g.fillRect(x - 10, y, ancho + 18, 46);
        FuentePixel.centrado(g, "CAMAZOTZ", CENTRO, y + 6, 2, TEXTO);
        g.setFill(Color.web(jefe.enfurecido() ? "#d82800" : "#6844fc"));
        for (int i = 0; i < jefe.getSalud(); i++) {
            g.fillRect(x + i * 12, y + 26, 10, 14);
        }
    }

    private void minimapa(GraphicsContext g, Mundo mundo) {
        MapaTiles mapa = mundo.getMapa();
        double ancho = Config.COLUMNAS_MAPA * CELDA;
        double alto = FILAS_MINIMAPA * CELDA;
        double x = Config.ANCHO - ancho - 14;
        double y = Config.ALTO - alto - 14;
        int filaJugador = (int) (mundo.getJugador().centroY() / Config.TILE);
        int primera = Math.max(0, Math.min(Config.FILAS_MAPA - FILAS_MINIMAPA,
                filaJugador - FILAS_MINIMAPA * 2 / 3));

        g.setFill(TEXTO);
        g.fillRect(x - 6, y - 6, ancho + 12, alto + 12);
        g.setFill(Color.BLACK);
        g.fillRect(x - 4, y - 4, ancho + 8, alto + 8);
        for (int fila = 0; fila < FILAS_MINIMAPA; fila++) {
            for (int columna = 0; columna < Config.COLUMNAS_MAPA; columna++) {
                int celda = mapa.getCelda(columna, primera + fila);
                if (celda == MapaTiles.PARED) {
                    continue;
                }
                g.setFill(Color.web(celda == MapaTiles.PUERTA ? "#884418"
                        : celda == MapaTiles.COMPUERTA ? "#00b8b8" : "#747474"));
                g.fillRect(x + columna * CELDA, y + fila * CELDA, CELDA, CELDA);
            }
        }
        for (ObjetoJuego objeto : mundo.getObjetos()) {
            if (objeto instanceof Glifo) {
                punto(g, objeto, x, y, primera, Color.web("#58f898"));
            }
        }
        punto(g, mundo.getJugador(), x, y, primera, Color.web("#fc9838"));
    }

    private void punto(GraphicsContext g, ObjetoJuego objeto, double x, double y, int primera,
            Color color) {
        double columna = objeto.centroX() / Config.TILE;
        double fila = objeto.centroY() / Config.TILE - primera;
        if (fila >= 0 && fila < FILAS_MINIMAPA) {
            g.setFill(color);
            g.fillRect(x + columna * CELDA - 3, y + fila * CELDA - 3, 8, 8);
        }
    }
}
