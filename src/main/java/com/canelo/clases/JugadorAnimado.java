package com.canelo.clases;

import com.canelo.App;
import com.canelo.juego.Config;
import com.canelo.juego.Mundo;

import javafx.scene.canvas.GraphicsContext;

public class JugadorAnimado extends ObjetoAnimado {
    public static final double VELOCIDAD = 3.4;
    private static final int RECARGA = 11;

    private int vidas = Config.VIDAS_INICIALES;
    private int invulnerable;
    private int recarga;
    private int pasos;

    public JugadorAnimado(double x, double y) {
        super(x, y, 48, 56, "canelo", 14, 22, 20, 28);
        velocidad = VELOCIDAD;
        inicializarAnimaciones();
    }

    private void inicializarAnimaciones() {
        animaciones.put("quieto", new Animacion(0, 0, 1, ancho, alto, 1));
        animaciones.put("arriba", new Animacion(0, 1, 2, ancho, alto, 10 / 60.0));
        animaciones.put("abajo", new Animacion(1, 1, 2, ancho, alto, 10 / 60.0));
        animaciones.put("derrotado", new Animacion(2, 0, 1, ancho, alto, 1));
        animacionActual = "quieto";
    }

    @Override
    public void mover(Mundo mundo) {
        if (invulnerable > 0) {
            invulnerable--;
        }
        if (recarga > 0) {
            recarga--;
        }

        int ejeX = (App.derecha ? 1 : 0) - (App.izquierda ? 1 : 0);
        int ejeY = (App.abajo ? 1 : 0) - (App.arriba ? 1 : 0);
        double dx = ejeX * velocidad;
        double dy = ejeY * velocidad;
        if (ejeX != 0 && ejeY != 0) {
            dx /= Math.sqrt(2);
            dy /= Math.sqrt(2);
        }
        if (ejeX == 0 && ejeY == 0) {
            animacionActual = "quieto";
        } else {
            animacionActual = ejeY > 0 ? "abajo" : "arriba";
            pasos++;
        }
        moverSinAtravesar(dx, dy, mundo.getMapa());
        limitar(mundo);

        if (App.disparando && recarga == 0) {
            mundo.agregar(new Disparo(centroX() - 7, getY() - 4));
            recarga = RECARGA;
        }
    }

    private void limitar(Mundo mundo) {
        double margenSuperior = obtenerRectangulo().getY() - y;
        double minY = mundo.getCamara().getY() + Config.ALTO_MARCADOR - margenSuperior + 2;
        double maxY = mundo.getCamara().getBordeInferior() - alto - 2;
        setPosicion(x, Math.max(minY, Math.min(maxY, y)));
    }

    public boolean recibirDanio() {
        if (invulnerable > 0 || animacionActual.equals("derrotado")) {
            return false;
        }
        vidas = Math.max(0, vidas - 1);
        invulnerable = Config.CUADROS_INVULNERABLE;
        return true;
    }

    public boolean ganarVida() {
        if (vidas >= Config.VIDAS_MAXIMAS) {
            return false;
        }
        vidas++;
        return true;
    }

    public void derrotar() {
        animacionActual = "derrotado";
    }

    public int getVidas() {
        return vidas;
    }

    public boolean esInvulnerable() {
        return invulnerable > 0;
    }

    @Override
    public int capa() {
        return 4;
    }

    @Override
    public void pintar(GraphicsContext graficos) {
        boolean derrotado = animacionActual.equals("derrotado");
        if (!derrotado && invulnerable > 0 && (invulnerable / 5) % 2 == 0) {
            return;
        }
        pintarFrame(graficos, pasos / 60.0, 0, y);
    }
}
