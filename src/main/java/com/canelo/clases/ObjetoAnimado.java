package com.canelo.clases;

import java.util.HashMap;

import com.canelo.App;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.shape.Rectangle;

public abstract class ObjetoAnimado extends ObjetoJuego {
    protected final HashMap<String, Animacion> animaciones = new HashMap<>();
    protected String animacionActual;

    protected ObjetoAnimado(double x, double y, int ancho, int alto, String nombreImagen,
            double margenX, double margenY, double anchoGolpe, double altoGolpe) {
        super(x, y, ancho, alto, nombreImagen, margenX, margenY, anchoGolpe, altoGolpe);
    }

    protected void pintarFrame(GraphicsContext graficos, double t, int filaExtra, double dibujoY) {
        Rectangle frame = animaciones.get(animacionActual).calcularFrame(t);
        graficos.drawImage(App.imagenes.get(nombreImagen),
                frame.getX(), frame.getY() + filaExtra * frame.getHeight(),
                frame.getWidth(), frame.getHeight(),
                Math.round(x), Math.round(dibujoY), ancho, alto);
    }

    public String getAnimacionActual() {
        return animacionActual;
    }
}
