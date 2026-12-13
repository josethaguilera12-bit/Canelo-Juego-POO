package com.canelo.clases;

import com.canelo.graficos.Imagenes;
import com.canelo.juego.Mundo;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.shape.Rectangle;

public class Sello extends ObjetoJuego {
    private final int puerta;
    private final Animacion brillo;
    private boolean usado;
    private int reloj;

    public Sello(double x, double y, int puerta) {
        super(x, y, 48, 48, "sello", 6, 16, 36, 42);
        this.puerta = puerta;
        this.brillo = new Animacion(0, 0, 2, ancho, alto, 24 / 60.0);
    }

    @Override
    public void mover(Mundo mundo) {
        reloj++;
    }

    @Override
    public boolean alRecibirDisparo(Mundo mundo) {
        if (!usado) {
            usado = true;
            mundo.abrirPuerta(puerta, centroX(), getY());
        }
        return true;
    }

    public boolean isUsado() {
        return usado;
    }

    public int getPuerta() {
        return puerta;
    }

    @Override
    public int capa() {
        return 1;
    }

    @Override
    public void pintar(GraphicsContext graficos) {
        Rectangle frame = usado ? new Rectangle(2 * ancho, 0, ancho, alto)
                : brillo.calcularFrame(reloj / 60.0);
        Imagenes.pintar(graficos, nombreImagen, frame, x, y);
    }
}
