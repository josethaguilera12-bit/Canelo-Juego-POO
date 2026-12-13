package com.canelo.clases;

import com.canelo.juego.Mundo;

public class Vasija extends Item {

    public Vasija(double x, double y) {
        super(x, y, 48, 48, "vasija");
    }

    @Override
    protected void premiar(Mundo mundo) {
        mundo.agregar(new Efecto(centroX() - 16, centroY() - 16));
        mundo.sumarPuntos(100, centroX(), getY());
    }

    @Override
    public boolean alRecibirDisparo(Mundo mundo) {
        recoger(mundo);
        return true;
    }
}
