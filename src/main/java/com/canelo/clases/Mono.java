package com.canelo.clases;

public class Mono extends Enemigo {
    private static final int ESPERA = 46;
    private static final int SALTO = 26;

    private double destinoX;
    private double destinoY;
    private int fase;

    public Mono(double x, double y) {
        super(x, y, 52, 48, "mono", 11, 13, 30, 28, 3, 200);
        animaciones.put("caminar", new Animacion(0, 0, 1, ancho, alto, 1));
        animaciones.put("saltar", new Animacion(0, 1, 1, ancho, alto, 1));
    }

    @Override
    protected void perseguir(double metaX, double metaY) {
        fase = (fase + 1) % (ESPERA + SALTO);
        if (fase == ESPERA) {
            destinoX = metaX;
            destinoY = metaY;
        }
        if (fase >= ESPERA) {
            avanzarHacia(destinoX, destinoY, 3.6);
        } else {
            avanzarHacia(metaX, metaY, 0.5);
        }
    }

    @Override
    public void aturdir(int cuadros) {
        super.aturdir(cuadros);
        fase = 0;
    }

    @Override
    protected String elegirAnimacion() {
        return saltando() ? "saltar" : "caminar";
    }

    private boolean saltando() {
        return fase >= ESPERA;
    }

    @Override
    protected double elevacion() {
        return saltando() ? Math.sin(Math.PI * (fase - ESPERA) / SALTO) * 20 : 0;
    }
}
