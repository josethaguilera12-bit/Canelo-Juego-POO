package com.canelo.clases;

import com.canelo.juego.Mundo;

public class Corazon extends Item {

    public Corazon(double x, double y) {
        super(x, y, 36, 36, "corazon");
    }

    @Override
    protected void premiar(Mundo mundo) {
        if (mundo.getJugador().ganarVida()) {
            mundo.agregar(new Efecto(centroX(), getY(), "+1 VIDA"));
        } else {
            mundo.sumarPuntos(200, centroX(), getY());
        }
    }
}
