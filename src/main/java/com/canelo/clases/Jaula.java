package com.canelo.clases;

import com.canelo.graficos.Imagenes;
import com.canelo.juego.Mundo;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.shape.Rectangle;

public class Jaula extends ObjetoJuego {
    private boolean abierta;

    public Jaula(double x, double y) {
        super(x, y, 96, 96, "jaula", 8, 8, 80, 84);
    }

    public void abrir() {
        abierta = true;
    }

    public boolean isAbierta() {
        return abierta;
    }

    @Override
    public void mover(Mundo mundo) {
    }

    @Override
    public void alTocarJugador(Mundo mundo) {
        if (abierta) {
            mundo.ganar();
        }
    }

    @Override
    public int capa() {
        return 2;
    }

    @Override
    public void pintar(GraphicsContext graficos) {
        Imagenes.pintar(graficos, nombreImagen,
                new Rectangle(abierta ? ancho : 0, 0, ancho, alto), x, y);
    }
}
