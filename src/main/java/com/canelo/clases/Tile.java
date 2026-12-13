package com.canelo.clases;

import com.canelo.App;
import com.canelo.juego.Config;
import com.canelo.juego.Mundo;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Tile extends ObjetoJuego {
    public static final int COLUMNAS_HOJA = 7;

    private static final Color[] BORDES = {
        Color.web("#5c8c3c"), Color.web("#b83020"), Color.web("#4858d8")
    };
    private static final int GROSOR = 6;

    private int tipoTile;
    private boolean bordeIzquierdo;
    private boolean bordeDerecho;
    private boolean bordeSuperior;

    public Tile(int tipoTile, int columna, int fila) {
        super(columna * Config.TILE, fila * Config.TILE, Config.TILE, Config.TILE, "tilemap");
        this.tipoTile = tipoTile;
    }

    @Override
    public void mover(Mundo mundo) {
    }

    @Override
    public void pintar(GraphicsContext graficos) {
        pintarTipo(graficos, tipoTile, x, y);
        if (bordeIzquierdo || bordeDerecho || bordeSuperior) {
            graficos.setFill(BORDES[tipoTile / COLUMNAS_HOJA]);
        }
        if (bordeIzquierdo) {
            graficos.fillRect(x, y, GROSOR, Config.TILE);
        }
        if (bordeDerecho) {
            graficos.fillRect(x + Config.TILE - GROSOR, y, GROSOR, Config.TILE);
        }
        if (bordeSuperior) {
            graficos.fillRect(x, y, Config.TILE, GROSOR);
        }
    }

    public static void pintarTipo(GraphicsContext graficos, int tipoTile, double x, double y) {
        int xImagen = (tipoTile % COLUMNAS_HOJA) * Config.TILE;
        int yImagen = (tipoTile / COLUMNAS_HOJA) * Config.TILE;
        graficos.drawImage(App.imagenes.get("tilemap"), xImagen, yImagen, Config.TILE, Config.TILE,
                x, y, Config.TILE + 1, Config.TILE + 1);
    }

    public int getTipoTile() {
        return tipoTile;
    }

    public void setTipoTile(int tipoTile) {
        this.tipoTile = tipoTile;
    }

    public void setBordes(boolean izquierdo, boolean derecho, boolean superior) {
        this.bordeIzquierdo = izquierdo;
        this.bordeDerecho = derecho;
        this.bordeSuperior = superior;
    }
}
