package com.canelo.graficos;

import java.util.HashMap;
import java.util.Map;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public final class FuentePixel {
    private static final Map<Character, String[]> LETRAS = new HashMap<>();
    private static final Color SOMBRA = Color.web("#2a1a18");

    static {
        letra('A', ".###. #...# #...# ##### #...# #...# #...#");
        letra('B', "####. #...# #...# ####. #...# #...# ####.");
        letra('C', ".###. #...# #.... #.... #.... #...# .###.");
        letra('D', "####. #...# #...# #...# #...# #...# ####.");
        letra('E', "##### #.... #.... ####. #.... #.... #####");
        letra('F', "##### #.... #.... ####. #.... #.... #....");
        letra('G', ".###. #...# #.... #.### #...# #...# .###.");
        letra('H', "#...# #...# #...# ##### #...# #...# #...#");
        letra('I', ".###. ..#.. ..#.. ..#.. ..#.. ..#.. .###.");
        letra('J', "..### ...#. ...#. ...#. ...#. #..#. .##..");
        letra('K', "#...# #..#. #.#.. ##... #.#.. #..#. #...#");
        letra('L', "#.... #.... #.... #.... #.... #.... #####");
        letra('M', "#...# ##.## #.#.# #.#.# #...# #...# #...#");
        letra('N', "#...# ##..# ##..# #.#.# #..## #..## #...#");
        letra('O', ".###. #...# #...# #...# #...# #...# .###.");
        letra('P', "####. #...# #...# ####. #.... #.... #....");
        letra('Q', ".###. #...# #...# #...# #.#.# #..#. .##.#");
        letra('R', "####. #...# #...# ####. #.#.. #..#. #...#");
        letra('S', ".#### #.... #.... .###. ....# ....# ####.");
        letra('T', "##### ..#.. ..#.. ..#.. ..#.. ..#.. ..#..");
        letra('U', "#...# #...# #...# #...# #...# #...# .###.");
        letra('V', "#...# #...# #...# #...# #...# .#.#. ..#..");
        letra('W', "#...# #...# #...# #.#.# #.#.# #.#.# .#.#.");
        letra('X', "#...# #...# .#.#. ..#.. .#.#. #...# #...#");
        letra('Y', "#...# #...# .#.#. ..#.. ..#.. ..#.. ..#..");
        letra('Z', "##### ....# ...#. ..#.. .#... #.... #####");
        letra('0', ".###. #...# #..## #.#.# ##..# #...# .###.");
        letra('1', "..#.. .##.. ..#.. ..#.. ..#.. ..#.. .###.");
        letra('2', ".###. #...# ....# ...#. ..#.. .#... #####");
        letra('3', "####. ....# ....# .###. ....# ....# ####.");
        letra('4', "...#. ..##. .#.#. #..#. ##### ...#. ...#.");
        letra('5', "##### #.... ####. ....# ....# #...# .###.");
        letra('6', ".###. #.... #.... ####. #...# #...# .###.");
        letra('7', "##### ....# ...#. ..#.. .#... .#... .#...");
        letra('8', ".###. #...# #...# .###. #...# #...# .###.");
        letra('9', ".###. #...# #...# .#### ....# ....# .###.");
        letra(' ', "..... ..... ..... ..... ..... ..... .....");
        letra('.', "..... ..... ..... ..... ..... .##.. .##..");
        letra(',', "..... ..... ..... ..... .##.. ..#.. .#...");
        letra(':', "..... .##.. .##.. ..... .##.. .##.. .....");
        letra(';', "..... .##.. .##.. ..... .##.. ..#.. .#...");
        letra('!', "..#.. ..#.. ..#.. ..#.. ..#.. ..... ..#..");
        letra('¡', "..#.. ..... ..#.. ..#.. ..#.. ..#.. ..#..");
        letra('?', ".###. #...# ....# ...#. ..#.. ..... ..#..");
        letra('¿', "..#.. ..... ..#.. .#... #.... #...# .###.");
        letra('-', "..... ..... ..... .###. ..... ..... .....");
        letra('+', "..... ..#.. ..#.. ##### ..#.. ..#.. .....");
        letra('/', "..... ....# ...#. ..#.. .#... #.... .....");
        letra('\\', "..... #.... .#... ..#.. ...#. ....# .....");
        letra('(', "...#. ..#.. .#... .#... .#... ..#.. ...#.");
        letra(')', ".#... ..#.. ...#. ...#. ...#. ..#.. .#...");
        letra('%', "##..# ##..# ...#. ..#.. .#... #..## #..##");
        letra('_', "..... ..... ..... ..... ..... ..... #####");
        letra('>', ".#... ..#.. ...#. ....# ...#. ..#.. .#...");
        letra('<', "...#. ..#.. .#... #.... .#... ..#.. ...#.");
        letra('\'', "..#.. ..#.. ..... ..... ..... ..... .....");
        letra('"', ".#.#. .#.#. ..... ..... ..... ..... .....");
    }

    private FuentePixel() {
    }

    private static void letra(char caracter, String filas) {
        LETRAS.put(caracter, filas.split(" "));
    }

    public static double ancho(String texto, int escala) {
        return texto.isEmpty() ? 0 : (texto.length() * 6 - 1) * escala;
    }

    public static void dibujar(GraphicsContext g, String texto, double x, double y,
            int escala, Color color) {
        int desplazamiento = Math.max(1, escala / 2);
        trazar(g, texto, x + desplazamiento, y + desplazamiento, escala, SOMBRA);
        trazar(g, texto, x, y, escala, color);
    }

    public static void centrado(GraphicsContext g, String texto, double centroX, double y,
            int escala, Color color) {
        dibujar(g, texto, Math.round(centroX - ancho(texto, escala) / 2), y, escala, color);
    }

    public static void titulo(GraphicsContext g, String texto, double centroX, double y,
            int escala, Color color, Color borde) {
        double x = Math.round(centroX - ancho(texto, escala) / 2);
        int grosor = Math.max(2, escala / 2);
        for (int dx = -grosor; dx <= grosor; dx += grosor) {
            for (int dy = -grosor; dy <= grosor; dy += grosor) {
                trazar(g, texto, x + dx, y + dy, escala, borde);
            }
        }
        trazar(g, texto, x, y + grosor + 2, escala, borde);
        trazar(g, texto, x, y, escala, color);
    }

    private static void trazar(GraphicsContext g, String texto, double x, double y,
            int escala, Color color) {
        g.setFill(color);
        for (int i = 0; i < texto.length(); i++) {
            char original = Character.toUpperCase(texto.charAt(i));
            int acento = "ÁÉÍÓÚ".indexOf(original);
            char base = acento >= 0 ? "AEIOU".charAt(acento) : original;
            if (original == 'Ñ') {
                base = 'N';
            }
            String[] filas = LETRAS.getOrDefault(base, LETRAS.get('?'));
            double izquierda = x + i * 6 * escala;
            for (int fila = 0; fila < filas.length; fila++) {
                for (int columna = 0; columna < 5; columna++) {
                    if (filas[fila].charAt(columna) == '#') {
                        g.fillRect(izquierda + columna * escala, y + fila * escala, escala, escala);
                    }
                }
            }
            if (acento >= 0) {
                g.fillRect(izquierda + 2 * escala, y - 2 * escala, 2 * escala, escala);
            } else if (original == 'Ñ') {
                g.fillRect(izquierda + escala, y - 2 * escala, 3 * escala, escala);
            }
        }
    }
}
