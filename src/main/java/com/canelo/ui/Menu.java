package com.canelo.ui;

import com.canelo.graficos.FuentePixel;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class Menu {
    private static final Color ELEGIDA = Color.web("#f0bc3c");

    private final String[] opciones;
    private final Rectangle[] botones;
    private int seleccion;

    public Menu(double centroX, double y, String... opciones) {
        this.opciones = opciones.clone();
        this.botones = new Rectangle[opciones.length];
        double ancho = 300;
        for (String opcion : opciones) {
            ancho = Math.max(ancho, FuentePixel.ancho(opcion, 3) + 90);
        }
        double x = Math.round(centroX - ancho / 2);
        for (int i = 0; i < opciones.length; i++) {
            botones[i] = new Rectangle(x, y + i * 50, ancho, 44);
        }
    }

    public void subir() {
        seleccion = (seleccion + opciones.length - 1) % opciones.length;
    }

    public void bajar() {
        seleccion = (seleccion + 1) % opciones.length;
    }

    public String elegida() {
        return opciones[seleccion];
    }

    public boolean apuntar(double x, double y) {
        for (int i = 0; i < botones.length; i++) {
            if (botones[i].contains(x, y)) {
                seleccion = i;
                return true;
            }
        }
        return false;
    }

    public void pintar(GraphicsContext g) {
        for (int i = 0; i < opciones.length; i++) {
            Rectangle b = botones[i];
            double centro = b.getX() + b.getWidth() / 2;
            boolean activa = i == seleccion;
            Color color = activa ? ELEGIDA : Color.WHITE;
            FuentePixel.centrado(g, opciones[i], centro, b.getY() + 11, 3, color);
            if (activa) {
                double izquierda = centro - FuentePixel.ancho(opciones[i], 3) / 2 - 33;
                FuentePixel.dibujar(g, ">", izquierda, b.getY() + 11, 3, color);
            }
        }
    }
}
