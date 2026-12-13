package com.canelo.juego;

import java.util.Random;

import com.canelo.clases.Cacao;
import com.canelo.clases.Corazon;
import com.canelo.clases.Jade;
import com.canelo.clases.Obstaculo;
import com.canelo.clases.TipoObstaculo;
import com.canelo.clases.Vasija;
import com.canelo.mapa.MapaTiles;

public class GeneradorNivel {
    public static final int SEPARACION = 4;
    private static final int PRIMERA_FILA = 137;
    private static final int ULTIMA_FILA = 14;

    private final MapaTiles mapa;
    private final Random azar;
    private final boolean[][] ocupada = new boolean[Config.FILAS_MAPA][Config.COLUMNAS_MAPA];
    private final int inicioColumna;
    private final int inicioFila;
    private final int metaColumna;
    private final int metaFila;
    private int siguienteFila = PRIMERA_FILA;
    private int filasGeneradas;

    public GeneradorNivel(MapaTiles mapa, Random azar) {
        this.mapa = mapa;
        this.azar = azar;
        MapaTiles.Marca inicio = null;
        MapaTiles.Marca meta = null;
        for (MapaTiles.Marca marca : mapa.getMarcas()) {
            if (marca.getSigno() == 'P') {
                inicio = marca;
            } else if (marca.getSigno() == 'K') {
                meta = marca;
            }
        }
        this.inicioColumna = inicio.getColumna();
        this.inicioFila = inicio.getFila();
        this.metaColumna = meta.getColumna();
        this.metaFila = meta.getFila();
    }

    public void generarHasta(Mundo mundo, double camaraY) {
        while (siguienteFila >= ULTIMA_FILA
                && siguienteFila * Config.TILE >= camaraY - 3 * Config.TILE) {
            recorrerTramos(mundo, siguienteFila, true);
            recorrerTramos(mundo, siguienteFila - 2, false);
            siguienteFila -= SEPARACION;
            filasGeneradas++;
        }
    }

    private void recorrerTramos(Mundo mundo, int fila, boolean obstaculos) {
        int desde = -1;
        for (int columna = 0; columna <= Config.COLUMNAS_MAPA; columna++) {
            boolean libre = columna < Config.COLUMNAS_MAPA && !mapa.sinObstaculos(columna, fila);
            if (libre && desde < 0) {
                desde = columna;
            } else if (!libre && desde >= 0) {
                int ancho = columna - desde;
                if (obstaculos && ancho >= 5) {
                    generarObstaculos(mundo, fila, desde, ancho);
                } else if (!obstaculos && ancho >= 4) {
                    generarPremios(mundo, fila, desde, ancho);
                }
                desde = -1;
            }
        }
    }

    private void generarObstaculos(Mundo mundo, int fila, int desde, int ancho) {
        int cantidad = ancho / 6 + azar.nextInt(2) + (fila < 57 ? 1 : 0);
        TipoObstaculo[] tipos = TipoObstaculo.values();
        for (int puestos = 0, intento = 0; puestos < cantidad && intento < 40; intento++) {
            TipoObstaculo tipo = tipos[azar.nextInt(tipos.length)];
            int columna = desde + azar.nextInt(ancho - tipo.columnas() + 1);
            if (!hayHueco(fila, columna, tipo.columnas())) {
                continue;
            }
            marcar(fila, columna, tipo.columnas(), true);
            if (!Rutas.hayCamino(mapa, ocupada, inicioColumna, inicioFila,
                    metaColumna, metaFila)) {
                marcar(fila, columna, tipo.columnas(), false);
                continue;
            }
            mundo.agregar(new Obstaculo(tipo, columna * Config.TILE, fila * Config.TILE));
            puestos++;
        }
    }

    private boolean hayHueco(int fila, int columna, int ancho) {
        for (int c = columna - 1; c <= columna + ancho; c++) {
            if (c >= 0 && c < Config.COLUMNAS_MAPA && ocupada[fila][c]) {
                return false;
            }
        }
        return true;
    }

    private void marcar(int fila, int columna, int ancho, boolean valor) {
        for (int i = 0; i < ancho; i++) {
            ocupada[fila][columna + i] = valor;
        }
    }

    private void generarPremios(Mundo mundo, int fila, int desde, int ancho) {
        int columna = desde + azar.nextInt(ancho - 1);
        double y = fila * Config.TILE + 6;
        if (azar.nextInt(100) < 25) {
            mundo.agregar(new Jade(columna * Config.TILE + 8, y));
        } else {
            mundo.agregar(new Cacao(columna * Config.TILE + 8, y));
            mundo.agregar(new Cacao((columna + 1) * Config.TILE + 8, y));
        }
        int otra = desde + azar.nextInt(ancho);
        if (Math.abs(otra - columna) < 2) {
            return;
        }
        if (filasGeneradas % 9 == 7) {
            mundo.agregar(new Corazon(otra * Config.TILE + 6, y));
        } else if (azar.nextInt(100) < 30) {
            mundo.agregar(new Vasija(otra * Config.TILE, y - 6));
        }
    }

    public boolean estaOcupada(int columna, int fila) {
        return ocupada[fila][columna];
    }
}
