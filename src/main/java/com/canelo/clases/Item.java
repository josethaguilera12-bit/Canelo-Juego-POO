package com.canelo.clases;

import com.canelo.graficos.Imagenes;
import com.canelo.juego.Mundo;

import javafx.scene.canvas.GraphicsContext;

public abstract class Item extends ObjetoJuego {
    protected int reloj;
    private boolean capturado;

    protected Item(double x, double y, int ancho, int alto, String nombreImagen) {
        super(x, y, ancho, alto, nombreImagen, 4, 4, ancho - 8, alto - 8);
    }

    protected abstract void premiar(Mundo mundo);

    public void recoger(Mundo mundo) {
        if (capturado || !isActivo()) {
            return;
        }
        capturado = true;
        desactivar();
        premiar(mundo);
    }

    public boolean isCapturado() {
        return capturado;
    }

    @Override
    public void mover(Mundo mundo) {
        reloj++;
        if (getY() > mundo.getCamara().getBordeInferior()) {
            desactivar();
        }
    }

    @Override
    public void alTocarJugador(Mundo mundo) {
        recoger(mundo);
    }

    @Override
    public int capa() {
        return 1;
    }

    @Override
    public void pintar(GraphicsContext graficos) {
        Imagenes.pintar(graficos, nombreImagen, x, y);
    }
}
