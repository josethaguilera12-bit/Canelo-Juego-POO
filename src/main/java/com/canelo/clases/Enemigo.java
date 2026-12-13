package com.canelo.clases;

import com.canelo.juego.Mundo;
import com.canelo.mapa.MapaTiles;

import javafx.scene.canvas.GraphicsContext;

public abstract class Enemigo extends ObjetoAnimado {
    private int salud;
    private final int saludMaxima;
    private final int puntos;
    private int destello;
    private int aturdido;
    protected int reloj;
    private MapaTiles mapa;

    protected Enemigo(double x, double y, int ancho, int alto, String nombreImagen,
            double margenX, double margenY, double anchoGolpe, double altoGolpe,
            int salud, int puntos) {
        super(x, y, ancho, alto, nombreImagen, margenX, margenY, anchoGolpe, altoGolpe);
        this.salud = salud;
        this.saludMaxima = salud;
        this.puntos = puntos;
        this.animacionActual = "caminar";
    }

    protected abstract void perseguir(double metaX, double metaY);

    protected String elegirAnimacion() {
        return "caminar";
    }

    @Override
    public void mover(Mundo mundo) {
        reloj++;
        if (destello > 0) {
            destello--;
        }
        mapa = mundo.getMapa();
        if (aturdido > 0) {
            aturdido--;
        } else {
            double[] meta = mundo.metaPara(this);
            perseguir(meta[0], meta[1]);
        }
        animacionActual = elegirAnimacion();
        if (getY() > mundo.getCamara().getBordeInferior() + 96) {
            desactivar();
        }
    }

    protected void desplazar(double dx, double dy) {
        if (mapa == null) {
            mover(dx, dy);
        } else {
            moverSinAtravesar(dx, dy, mapa);
        }
    }

    protected void avanzarHacia(double destinoX, double destinoY, double paso) {
        double dx = destinoX - centroX();
        double dy = destinoY - centroY();
        double distancia = Math.hypot(dx, dy);
        if (distancia < 0.001) {
            return;
        }
        double avance = Math.min(paso, distancia);
        desplazar(dx / distancia * avance, dy / distancia * avance);
    }

    public boolean recibirDisparo() {
        if (!isActivo()) {
            return false;
        }
        salud--;
        destello = duracionDestello();
        if (salud <= 0) {
            desactivar();
            return true;
        }
        return false;
    }

    protected int duracionDestello() {
        return 5;
    }

    public void aturdir(int cuadros) {
        aturdido = cuadros;
    }

    @Override
    public boolean alRecibirDisparo(Mundo mundo) {
        if (recibirDisparo()) {
            mundo.enemigoDestruido(this);
        }
        return true;
    }

    @Override
    public void alTocarJugador(Mundo mundo) {
        if (mundo.danarJugador()) {
            aturdir(80);
        }
    }

    public int getSalud() {
        return salud;
    }

    public int getSaludMaxima() {
        return saludMaxima;
    }

    public int getPuntos() {
        return puntos;
    }

    @Override
    public int capa() {
        return 3;
    }

    protected double elevacion() {
        return 0;
    }

    @Override
    public void pintar(GraphicsContext graficos) {
        pintarFrame(graficos, reloj / 60.0, destello > 0 ? 1 : 0, y - elevacion());
    }
}
