package com.canelo.clases;

import com.canelo.graficos.Imagenes;
import com.canelo.juego.Mundo;

import javafx.scene.canvas.GraphicsContext;

public class Obstaculo extends ObjetoJuego {
    private static final Animacion BURBUJAS = new Animacion(0, 0, 2, 48, 48, 30 / 60.0);

    private final TipoObstaculo tipo;
    private int reloj;

    public Obstaculo(TipoObstaculo tipo, double x, double y) {
        super(x, y, tipo.getAncho(), tipo.getAlto(), tipo.getImagen(),
                tipo.getGolpeX(), tipo.getGolpeY(), tipo.getGolpeAncho(), tipo.getGolpeAlto());
        this.tipo = tipo;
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
        mundo.derrotar("¡Chocaste con un obstáculo!");
    }

    @Override
    public boolean alRecibirDisparo(Mundo mundo) {
        if (tipo.detieneDisparos()) {
            mundo.agregar(new Efecto(centroX() - 16, obtenerRectangulo().getY() + obtenerRectangulo().getHeight() - 16));
            return true;
        }
        return false;
    }

    public TipoObstaculo getTipo() {
        return tipo;
    }

    @Override
    public int capa() {
        return tipo == TipoObstaculo.POZO ? 0 : 2;
    }

    @Override
    public void pintar(GraphicsContext graficos) {
        if (tipo == TipoObstaculo.POZO) {
            Imagenes.pintar(graficos, nombreImagen, BURBUJAS.calcularFrame(reloj / 60.0), x, y);
        } else {
            Imagenes.pintar(graficos, nombreImagen, x, y);
        }
    }
}
