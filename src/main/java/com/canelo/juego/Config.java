package com.canelo.juego;

public final class Config {
    public static final int TILE = 48;

    public static final int COLUMNAS_VISTA = 24;
    public static final int FILAS_VISTA = 14;
    public static final int ANCHO = COLUMNAS_VISTA * TILE;
    public static final int ALTO = FILAS_VISTA * TILE;

    public static final int COLUMNAS_MAPA = 40;
    public static final int FILAS_MAPA = 150;
    public static final int ANCHO_MUNDO = COLUMNAS_MAPA * TILE;
    public static final int ALTO_MUNDO = FILAS_MAPA * TILE;

    public static final int LINEA_AVANCE = 370;

    public static final int ALTO_MARCADOR = 40;

    public static final int VIDAS_INICIALES = 3;
    public static final int VIDAS_MAXIMAS = 5;
    public static final int GLIFOS_TOTALES = 3;
    public static final int CUADROS_POR_SEGUNDO = 60;
    public static final int CUADROS_INVULNERABLE = 110;

    private Config() {
    }
}
