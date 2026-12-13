package com.canelo.graficos;

import javafx.scene.image.Image;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;

public class Lienzo {
    private final int ancho;
    private final int alto;
    private final int[] pixeles;

    public Lienzo(int ancho, int alto) {
        this.ancho = ancho;
        this.alto = alto;
        this.pixeles = new int[ancho * alto];
    }

    static Lienzo dibujo(String... filas) {
        Lienzo lienzo = new Lienzo(filas[0].length(), filas.length);
        for (int y = 0; y < filas.length; y++) {
            if (filas[y].length() != lienzo.ancho) {
                throw new IllegalArgumentException("Fila de otro ancho: " + filas[y]);
            }
            for (int x = 0; x < lienzo.ancho; x++) {
                lienzo.punto(x, y, Paleta.color(filas[y].charAt(x)));
            }
        }
        return lienzo;
    }

    static Lienzo espejo(String... mitades) {
        String[] filas = new String[mitades.length];
        for (int i = 0; i < mitades.length; i++) {
            filas[i] = mitades[i] + new StringBuilder(mitades[i]).reverse();
        }
        return dibujo(filas);
    }

    public int getAncho() {
        return ancho;
    }

    public int getAlto() {
        return alto;
    }

    public int leer(int x, int y) {
        if (x < 0 || y < 0 || x >= ancho || y >= alto) {
            return 0;
        }
        return pixeles[y * ancho + x];
    }

    public static Lienzo hoja(Lienzo[]... filas) {
        int w = filas[0][0].ancho;
        int h = filas[0][0].alto;
        int columnas = 0;
        for (Lienzo[] fila : filas) {
            columnas = Math.max(columnas, fila.length);
        }
        Lienzo hoja = new Lienzo(columnas * w, filas.length * h);
        for (int f = 0; f < filas.length; f++) {
            for (int c = 0; c < filas[f].length; c++) {
                hoja.pegar(filas[f][c], c * w, f * h);
            }
        }
        return hoja;
    }

    public Lienzo punto(int x, int y, int color) {
        if (x >= 0 && y >= 0 && x < ancho && y < alto) {
            pixeles[y * ancho + x] = color;
        }
        return this;
    }

    public Lienzo rect(int x, int y, int w, int h, int color) {
        for (int j = y; j < y + h; j++) {
            for (int i = x; i < x + w; i++) {
                punto(i, j, color);
            }
        }
        return this;
    }

    public Lienzo pegar(Lienzo otro, int x, int y) {
        for (int j = 0; j < otro.alto; j++) {
            for (int i = 0; i < otro.ancho; i++) {
                if (otro.leer(i, j) != 0) {
                    punto(x + i, y + j, otro.leer(i, j));
                }
            }
        }
        return this;
    }

    public Lienzo copia() {
        return new Lienzo(ancho, alto).pegar(this, 0, 0);
    }

    public Lienzo recolorear(int de, int a) {
        Lienzo nuevo = copia();
        for (int i = 0; i < pixeles.length; i++) {
            if (nuevo.pixeles[i] == de) {
                nuevo.pixeles[i] = a;
            }
        }
        return nuevo;
    }

    public Lienzo silueta(int color) {
        Lienzo nuevo = new Lienzo(ancho, alto);
        for (int i = 0; i < pixeles.length; i++) {
            nuevo.pixeles[i] = pixeles[i] == 0 ? 0 : color;
        }
        return nuevo;
    }

    public Lienzo ampliar(int factor) {
        Lienzo grande = new Lienzo(ancho * factor, alto * factor);
        for (int y = 0; y < grande.alto; y++) {
            for (int x = 0; x < grande.ancho; x++) {
                grande.pixeles[y * grande.ancho + x] = pixeles[(y / factor) * ancho + x / factor];
            }
        }
        return grande;
    }

    public Lienzo enCuadro(int factor, int anchoCuadro, int altoCuadro) {
        return new Lienzo(anchoCuadro, altoCuadro).pegar(ampliar(factor),
                (anchoCuadro - ancho * factor) / 2, altoCuadro - alto * factor);
    }

    public Image aImagen() {
        WritableImage imagen = new WritableImage(ancho, alto);
        imagen.getPixelWriter().setPixels(0, 0, ancho, alto, PixelFormat.getIntArgbInstance(),
                pixeles, 0, ancho);
        return imagen;
    }
}
