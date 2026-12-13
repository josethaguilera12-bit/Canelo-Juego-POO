package com.canelo.clases;

import com.canelo.juego.Mundo;

public class Jade extends Item {

    public Jade(double x, double y) {
        super(x, y, 32, 36, "jade");
    }

    @Override
    protected void premiar(Mundo mundo) {
        mundo.sumarPuntos(150, centroX(), getY());
    }
}
