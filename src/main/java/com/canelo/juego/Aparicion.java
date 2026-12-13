package com.canelo.juego;

public class Aparicion {
    private final TipoEnemigo tipo;
    private final int columna;
    private final int fila;

    public Aparicion(TipoEnemigo tipo, int columna, int fila) {
        this.tipo = tipo;
        this.columna = columna;
        this.fila = fila;
    }

    public TipoEnemigo getTipo() {
        return tipo;
    }

    public int getColumna() {
        return columna;
    }

    public int getFila() {
        return fila;
    }
}
