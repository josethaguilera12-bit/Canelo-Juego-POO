package com.canelo.clases;

import com.canelo.juego.Mundo;

public class Cacao extends Item {

    public Cacao(double x, double y) {
        super(x, y, 32, 36, "cacao");
    }

    @Override
    protected void premiar(Mundo mundo) {
        mundo.sumarPuntos(50, centroX(), getY());
    }
}
