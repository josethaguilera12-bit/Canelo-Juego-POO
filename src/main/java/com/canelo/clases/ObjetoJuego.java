package com.canelo.clases;

import com.canelo.juego.Mundo;
import com.canelo.mapa.MapaTiles;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.shape.Rectangle;

public abstract class ObjetoJuego {
    protected double x;
    protected double y;
    protected final int ancho;
    protected final int alto;
    protected double velocidad;
    protected String nombreImagen;

    private final double margenX;
    private final double margenY;
    private final Rectangle rectangulo;
    private boolean activo = true;

    protected ObjetoJuego(double x, double y, int ancho, int alto, String nombreImagen) {
        this(x, y, ancho, alto, nombreImagen, 0, 0, ancho, alto);
    }

    protected ObjetoJuego(double x, double y, int ancho, int alto, String nombreImagen,
            double margenX, double margenY, double anchoGolpe, double altoGolpe) {
        this.x = x;
        this.y = y;
        this.ancho = ancho;
        this.alto = alto;
        this.nombreImagen = nombreImagen;
        this.margenX = margenX;
        this.margenY = margenY;
        this.rectangulo = new Rectangle(x + margenX, y + margenY, anchoGolpe, altoGolpe);
    }

    public abstract void mover(Mundo mundo);

    public abstract void pintar(GraphicsContext graficos);

    public void mover(double dx, double dy) {
        setPosicion(x + dx, y + dy);
    }

    protected void moverSinAtravesar(double dx, double dy, MapaTiles mapa) {
        mover(dx, 0);
        if (mapa.chocaCon(rectangulo)) {
            mover(-dx, 0);
        }
        mover(0, dy);
        if (mapa.chocaCon(rectangulo)) {
            mover(0, -dy);
        }
    }

    public void setPosicion(double nuevaX, double nuevaY) {
        this.x = nuevaX;
        this.y = nuevaY;
        rectangulo.setX(x + margenX);
        rectangulo.setY(y + margenY);
    }

    public int capa() {
        return 2;
    }

    public void alTocarJugador(Mundo mundo) {
    }

    public boolean alRecibirDisparo(Mundo mundo) {
        return false;
    }

    public boolean colisionaCon(ObjetoJuego otro) {
        return activo && otro.activo
                && rectangulo.getBoundsInLocal().intersects(otro.rectangulo.getBoundsInLocal());
    }

    public Rectangle obtenerRectangulo() {
        return rectangulo;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public int getAncho() {
        return ancho;
    }

    public int getAlto() {
        return alto;
    }

    public double centroX() {
        return x + ancho / 2.0;
    }

    public double centroY() {
        return y + alto / 2.0;
    }

    public boolean isActivo() {
        return activo;
    }

    public void desactivar() {
        activo = false;
    }
}
