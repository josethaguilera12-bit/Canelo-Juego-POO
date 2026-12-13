package com.canelo.clases;

import com.canelo.graficos.Imagenes;
import com.canelo.juego.Mundo;

import javafx.scene.canvas.GraphicsContext;

public class Antorcha extends ObjetoJuego {
    private final Animacion llama;
    private int reloj;

    public Antorcha(double x, double y) {
        super(x, y, 24, 40, "antorcha", 0, 0, 0, 0);
        llama = new Animacion(0, 0, 2, ancho, alto, 16 / 60.0);
        reloj = (int) (x + y) % 21;
    }

    @Override
    public void mover(Mundo mundo) {
        reloj++;
    }

    @Override
    public int capa() {
        return 0;
    }

    @Override
    public void pintar(GraphicsContext graficos) {
        Imagenes.pintar(graficos, nombreImagen, llama.calcularFrame(reloj / 60.0), x, y);
    }
}
