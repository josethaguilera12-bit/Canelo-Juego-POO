package com.canelo.clases;

import com.canelo.graficos.Imagenes;
import com.canelo.juego.Mundo;

import javafx.scene.canvas.GraphicsContext;

public class Disparo extends ObjetoJuego {
    private final Animacion animacion;
    private int reloj;

    public Disparo(double x, double y) {
        super(x, y, 14, 22, "semilla", -2, 2, 18, 18);
        velocidad = 9;
        animacion = new Animacion(0, 0, 2, ancho, alto, 4 / 60.0);
    }

    @Override
    public void mover(Mundo mundo) {
        reloj++;
        mover(0, -velocidad);
        if (getY() + getAlto() < mundo.getCamara().getY()) {
            desactivar();
        }
    }

    @Override
    public int capa() {
        return 5;
    }

    @Override
    public void pintar(GraphicsContext graficos) {
        Imagenes.pintar(graficos, nombreImagen, animacion.calcularFrame(reloj / 60.0), x, y);
    }
}
