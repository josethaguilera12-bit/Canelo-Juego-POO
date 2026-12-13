package com.canelo.juego;

import com.canelo.clases.JugadorAnimado;

public class Camara {
    private double x;
    private double y = Config.ALTO_MUNDO - Config.ALTO;

    public void centrar(JugadorAnimado jugador) {
        x = limiteX(jugador.centroX() - Config.ANCHO / 2.0);
        subir(jugador);
    }

    public void seguir(JugadorAnimado jugador) {
        double destino = limiteX(jugador.centroX() - Config.ANCHO / 2.0);
        x += (destino - x) * 0.12;
        if (Math.abs(destino - x) < 0.5) {
            x = destino;
        }
        subir(jugador);
    }

    private void subir(JugadorAnimado jugador) {
        double deseada = jugador.getY() - Config.LINEA_AVANCE;
        if (deseada < y) {
            y = Math.max(0, deseada);
        }
    }

    private static double limiteX(double valor) {
        return Math.max(0, Math.min(Config.ANCHO_MUNDO - Config.ANCHO, valor));
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getBordeInferior() {
        return y + Config.ALTO;
    }
}
