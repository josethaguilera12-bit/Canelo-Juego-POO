package com.canelo.clases;

import javafx.scene.shape.Rectangle;

public class Animacion {
    private final Rectangle[] frames;
    private final double duracion;

    public Animacion(Rectangle[] frames, double duracion) {
        this.frames = frames;
        this.duracion = duracion;
    }

    public Animacion(int fila, int primeraColumna, int cantidad, int ancho, int alto, double duracion) {
        this(new Rectangle[cantidad], duracion);
        for (int i = 0; i < cantidad; i++) {
            frames[i] = new Rectangle((primeraColumna + i) * ancho, fila * alto, ancho, alto);
        }
    }

    public Rectangle calcularFrame(double t) {
        int frame = (int) ((t % (frames.length * duracion)) / duracion);
        return frames[Math.min(frame, frames.length - 1)];
    }
}
