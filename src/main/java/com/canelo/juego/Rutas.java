package com.canelo.juego;

import java.util.ArrayDeque;
import java.util.Arrays;

import com.canelo.mapa.MapaTiles;

public class Rutas {
    private static final int SIN_CAMINO = Integer.MAX_VALUE;
    private static final int[][] VECINOS = {{1, 0}, {-1, 0}, {0, -1}, {0, 1}};

    private final int[][] distancia = new int[Config.FILAS_MAPA][Config.COLUMNAS_MAPA];

    public void calcular(MapaTiles mapa, int columna, int fila, int filaMin, int filaMax) {
        for (int[] linea : distancia) {
            Arrays.fill(linea, SIN_CAMINO);
        }
        if (mapa.esSolida(columna, fila)) {
            return;
        }
        ArrayDeque<int[]> cola = new ArrayDeque<>();
        distancia[fila][columna] = 0;
        cola.add(new int[] {columna, fila});
        while (!cola.isEmpty()) {
            int[] actual = cola.poll();
            for (int[] paso : VECINOS) {
                int c = actual[0] + paso[0];
                int f = actual[1] + paso[1];
                if (f < filaMin || f > filaMax || mapa.esSolida(c, f)
                        || distancia[f][c] != SIN_CAMINO) {
                    continue;
                }
                distancia[f][c] = distancia[actual[1]][actual[0]] + 1;
                cola.add(new int[] {c, f});
            }
        }
    }

    public int[] siguiente(int columna, int fila) {
        int mejor = valor(columna, fila);
        int[] elegida = null;
        for (int[] paso : VECINOS) {
            int distanciaVecina = valor(columna + paso[0], fila + paso[1]);
            if (distanciaVecina < mejor) {
                mejor = distanciaVecina;
                elegida = new int[] {columna + paso[0], fila + paso[1]};
            }
        }
        return elegida;
    }

    private int valor(int columna, int fila) {
        if (columna < 0 || fila < 0 || columna >= Config.COLUMNAS_MAPA
                || fila >= Config.FILAS_MAPA) {
            return SIN_CAMINO;
        }
        return distancia[fila][columna];
    }

    public static boolean hayCamino(MapaTiles mapa, boolean[][] ocupada,
            int columna, int fila, int metaColumna, int metaFila) {
        boolean[][] visto = new boolean[Config.FILAS_MAPA][Config.COLUMNAS_MAPA];
        ArrayDeque<int[]> cola = new ArrayDeque<>();
        visto[fila][columna] = true;
        cola.add(new int[] {columna, fila});
        while (!cola.isEmpty()) {
            int[] actual = cola.poll();
            if (actual[0] == metaColumna && actual[1] == metaFila) {
                return true;
            }
            for (int i = 0; i < 3; i++) {
                int c = actual[0] + VECINOS[i][0];
                int f = actual[1] + VECINOS[i][1];
                if (c < 0 || f < 0 || c >= Config.COLUMNAS_MAPA || visto[f][c]
                        || mapa.getCelda(c, f) == MapaTiles.PARED || ocupada[f][c]) {
                    continue;
                }
                visto[f][c] = true;
                cola.add(new int[] {c, f});
            }
        }
        return false;
    }
}
