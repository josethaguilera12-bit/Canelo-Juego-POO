package com.canelo.clases;

import com.canelo.graficos.FuentePixel;
import com.canelo.graficos.Imagenes;
import com.canelo.juego.Mundo;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Efecto extends ObjetoJuego {
    private static final Animacion POLVO = new Animacion(0, 0, 2, 32, 32, 8 / 60.0);

    private final String texto;
    private final int duracion;
    private int edad;

    public Efecto(double x, double y) {
        super(x, y, 32, 32, "polvo");
        this.texto = null;
        this.duracion = 16;
    }

    public Efecto(double x, double y, String texto) {
        super(x, y, 1, 1, "");
        this.texto = texto;
        this.duracion = 45;
    }

    @Override
    public void mover(Mundo mundo) {
        edad++;
        if (texto != null) {
            mover(0, -0.8);
        }
        if (edad >= duracion) {
            desactivar();
        }
    }

    @Override
    public int capa() {
        return 6;
    }

    @Override
    public void pintar(GraphicsContext graficos) {
        if (texto == null) {
            Imagenes.pintar(graficos, nombreImagen, POLVO.calcularFrame(edad / 60.0), x, y);
        } else {
            FuentePixel.centrado(graficos, texto, getX(), getY(), 2, Color.WHITE);
        }
    }
}
