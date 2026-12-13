package com.canelo.clases;

import com.canelo.graficos.Imagenes;
import com.canelo.juego.Mundo;

import javafx.scene.canvas.GraphicsContext;

public class Glifo extends Item {
    private final int compuerta;
    private final Animacion animacion;

    public Glifo(double x, double y, int compuerta) {
        super(x, y, 40, 40, "glifo");
        this.compuerta = compuerta;
        this.animacion = new Animacion(0, 0, 2, ancho, alto, 18 / 60.0);
    }

    @Override
    protected void premiar(Mundo mundo) {
        mundo.recogerGlifo(compuerta, centroX(), getY());
    }

    @Override
    public void mover(Mundo mundo) {
        reloj++;
    }

    @Override
    public void pintar(GraphicsContext graficos) {
        Imagenes.pintar(graficos, nombreImagen, animacion.calcularFrame(reloj / 60.0), x, y);
    }
}
