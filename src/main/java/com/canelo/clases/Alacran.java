package com.canelo.clases;

public class Alacran extends Enemigo {

    public Alacran(double x, double y) {
        super(x, y, 48, 40, "alacran", 8, 9, 32, 26, 2, 150);
        animaciones.put("caminar", new Animacion(0, 0, 2, ancho, alto, 8 / 60.0));
    }

    @Override
    protected void perseguir(double metaX, double metaY) {
        if (reloj % 68 < 50) {
            avanzarHacia(metaX, metaY, 1.6);
        }
    }
}
