package com.canelo.clases;

public class Murcielago extends Enemigo {

    public Murcielago(double x, double y) {
        super(x, y, 44, 44, "murcielago", 7, 8, 30, 30, 1, 100);
        animaciones.put("caminar", new Animacion(0, 0, 2, ancho, alto, 6 / 60.0));
    }

    @Override
    protected void perseguir(double metaX, double metaY) {
        double dx = metaX - centroX();
        double dy = metaY - centroY();
        double distancia = Math.hypot(dx, dy);
        if (distancia < 1) {
            return;
        }
        double haciaX = dx / distancia;
        double haciaY = dy / distancia;
        double vaiven = Math.sin(reloj * 0.14) * 1.1;
        desplazar(haciaX * 1.6 - haciaY * vaiven, haciaY * 1.6 + haciaX * vaiven);
    }

    @Override
    protected double elevacion() {
        return (reloj / 16) % 2 == 0 ? 3 : 9;
    }
}
