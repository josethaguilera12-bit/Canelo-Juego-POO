package com.canelo.graficos;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

import com.canelo.App;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.shape.Rectangle;

public final class Imagenes {
    private static final String CARPETA = "/com/canelo/imagenes/";
    private static Map<String, Lienzo> respaldo;

    private Imagenes() {
    }

    public static Image cargar(String nombre) {
        try (InputStream entrada = Imagenes.class.getResourceAsStream(CARPETA + nombre + ".png")) {
            if (entrada != null) {
                Image imagen = new Image(entrada);
                if (!imagen.isError()) {
                    return imagen;
                }
                System.err.println("PNG dañado, se usa el dibujo interno: " + nombre);
            }
        } catch (IOException error) {
            System.err.println("No se pudo leer " + nombre + ".png: " + error.getMessage());
        }
        if (respaldo == null) {
            respaldo = FabricaSprites.crearTodos();
        }
        Lienzo dibujo = respaldo.get(nombre);
        if (dibujo == null) {
            throw new IllegalArgumentException("Imagen desconocida: " + nombre);
        }
        return dibujo.aImagen();
    }

    public static void pintar(GraphicsContext graficos, String nombre, double x, double y) {
        graficos.drawImage(App.imagenes.get(nombre), Math.round(x), Math.round(y));
    }

    public static void pintar(GraphicsContext graficos, String nombre, Rectangle frame,
            double x, double y) {
        graficos.drawImage(App.imagenes.get(nombre),
                frame.getX(), frame.getY(), frame.getWidth(), frame.getHeight(),
                Math.round(x), Math.round(y), frame.getWidth(), frame.getHeight());
    }
}
