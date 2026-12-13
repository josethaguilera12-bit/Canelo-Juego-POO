package com.canelo.ui;

import java.util.List;

import com.canelo.graficos.FuentePixel;
import com.canelo.clases.Tile;
import com.canelo.graficos.Imagenes;
import com.canelo.juego.Config;
import com.canelo.juego.Mundo;
import com.canelo.juego.ResultadoPartida;
import com.canelo.mapa.MapaTiles;
import com.canelo.persistencia.Puntaje;
import com.canelo.persistencia.TablaPuntajes;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class Pantallas {
    private static final Color TEXTO = Color.web("#fcfcfc");
    private static final Color DORADO = Color.web("#f0bc3c");
    private static final Color TURQUESA = Color.web("#58f898");
    private static final Color ROJO = Color.web("#d82800");
    private static final double CENTRO = Config.ANCHO / 2.0;

    private void fondo(GraphicsContext g, int reloj) {
        g.setFill(Color.BLACK);
        g.fillRect(0, 0, Config.ANCHO, Config.ALTO);
        for (int columna = 0; columna < Config.COLUMNAS_VISTA; columna++) {
            Tile.pintarTipo(g, 4, columna * Config.TILE, Config.ALTO - Config.TILE);
        }
        Rectangle llama = new Rectangle((reloj / 16 % 2) * 24, 0, 24, 40);
        for (int i = 0; i < 4; i++) {
            Imagenes.pintar(g, "antorcha", llama, 48 + i * 344, Config.ALTO - Config.TILE - 40);
        }
    }

    private void panel(GraphicsContext g, double x, double y, double ancho, double alto) {
        g.setFill(Color.BLACK);
        g.fillRect(x, y, ancho, alto);
        g.setFill(TEXTO);
        g.fillRect(x + 6, y + 6, ancho - 12, 4);
        g.fillRect(x + 6, y + alto - 10, ancho - 12, 4);
        g.fillRect(x + 6, y + 6, 4, alto - 12);
        g.fillRect(x + ancho - 10, y + 6, 4, alto - 12);
    }

    private void texto(GraphicsContext g, String linea, double x, double y) {
        FuentePixel.centrado(g, linea, x, y, 2, TEXTO);
    }

    public void menu(GraphicsContext g, Menu menu, int reloj) {
        fondo(g, reloj);
        FuentePixel.titulo(g, "CANELO", CENTRO, 48, 14, DORADO, ROJO);
        FuentePixel.centrado(g, "EN LOS TÚNELES DE COPÁN", CENTRO, 178, 4, TURQUESA);
        Imagenes.pintar(g, "canelo_retrato", 130, 246);
        Imagenes.pintar(g, "vainilla_retrato", Config.ANCHO - 322, 246);
        FuentePixel.centrado(g, "CANELO", 226, 456, 3, TEXTO);
        FuentePixel.centrado(g, "SU HERMANA VAINILLA", Config.ANCHO - 226, 456, 3, TEXTO);
        menu.pintar(g);
        texto(g, "FLECHAS Y ENTER, O EL RATÓN", CENTRO, 500);
    }

    public void instrucciones(GraphicsContext g, int reloj) {
        fondo(g, reloj);
        panel(g, 24, 16, Config.ANCHO - 48, 640);
        FuentePixel.centrado(g, "CÓMO JUGAR", CENTRO, 40, 4, DORADO);
        texto(g, "CAMAZOTZ, EL SEÑOR MURCIÉLAGO, SE LLEVÓ A VAINILLA", CENTRO, 86);
        texto(g, "A LOS TÚNELES QUE HAY BAJO COPÁN. ¡BAJA A RESCATARLA!", CENTRO, 106);

        double izquierda = 306;
        FuentePixel.centrado(g, "CONTROLES", izquierda, 148, 3, DORADO);
        texto(g, "MOVER: FLECHAS O WASD", izquierda, 186);
        texto(g, "DISPARAR: ESPACIO O J", izquierda, 208);
        texto(g, "PAUSA: P O ESC", izquierda, 230);
        texto(g, "VER COLISIONES: F3", izquierda, 252);

        FuentePixel.centrado(g, "PUERTAS SECRETAS", izquierda, 296, 3, DORADO);
        Imagenes.pintar(g, "sello", new Rectangle(0, 0, 48, 48), izquierda - 100, 330);
        Imagenes.pintar(g, "glifo", new Rectangle(0, 0, 40, 40), izquierda + 60, 334);
        FuentePixel.centrado(g, ">>>", izquierda, 346, 3, TEXTO);
        texto(g, "DISPARA A UN SELLO TALLADO Y SE", izquierda, 396);
        texto(g, "ABRIRÁ UNA PUERTA A UN LADO.", izquierda, 416);
        texto(g, "DENTRO HAY UN GLIFO DE JADE QUE", izquierda, 436);
        texto(g, "ABRE LA COMPUERTA. SON TRES.", izquierda, 456);

        double derecha = 846;
        FuentePixel.centrado(g, "¡TOCAR UN OBSTÁCULO ES PERDER!", derecha, 148, 2,
                ROJO);
        Imagenes.pintar(g, "roca", derecha - 190, 172);
        Imagenes.pintar(g, "estacas", derecha - 118, 172);
        Imagenes.pintar(g, "estela", derecha - 46, 166);
        Imagenes.pintar(g, "pozo", new Rectangle(0, 0, 48, 48), derecha + 26, 172);
        Imagenes.pintar(g, "columna", derecha + 98, 176);

        FuentePixel.centrado(g, "ENEMIGOS: CADA GOLPE QUITA 1 VIDA", derecha, 244, 2, DORADO);
        Imagenes.pintar(g, "murcielago", new Rectangle(0, 0, 44, 44), derecha - 176, 274);
        Imagenes.pintar(g, "alacran", new Rectangle(0, 0, 48, 40), derecha - 24, 276);
        Imagenes.pintar(g, "mono", new Rectangle(0, 0, 52, 48), derecha + 128, 270);
        texto(g, "MURCIÉLAGO", derecha - 154, 326);
        texto(g, "ALACRÁN", derecha, 326);
        texto(g, "MONO", derecha + 154, 326);

        FuentePixel.centrado(g, "PREMIOS", derecha, 368, 2, DORADO);
        Imagenes.pintar(g, "cacao", derecha - 160, 396);
        Imagenes.pintar(g, "jade", derecha - 62, 396);
        Imagenes.pintar(g, "vasija", derecha + 30, 388);
        Imagenes.pintar(g, "corazon", derecha + 130, 396);
        texto(g, "50", derecha - 144, 444);
        texto(g, "150", derecha - 46, 444);
        texto(g, "100", derecha + 54, 444);
        texto(g, "+1 VIDA", derecha + 148, 444);

        texto(g, "EMPIEZAS CON 3 VIDAS (MÁXIMO 5). TRAS UN GOLPE QUEDAS PROTEGIDO.",
                CENTRO, 532);
        texto(g, "NO SE PUEDE RETROCEDER: LA PANTALLA SOLO SUBE Y SE MUEVE DE LADO.",
                CENTRO, 554);
        FuentePixel.centrado(g, "ENTER O ESC PARA VOLVER", CENTRO, 614, 2, TURQUESA);
    }

    public void top10(GraphicsContext g, TablaPuntajes tabla, int reloj) {
        fondo(g, reloj);
        panel(g, CENTRO - 240, 40, 480, 590);
        FuentePixel.centrado(g, "TOP 10", CENTRO, 68, 6, DORADO);
        List<Puntaje> registros = tabla.getRegistros();
        if (registros.isEmpty()) {
            texto(g, "TODAVÍA NO HAY PUNTUACIONES.", CENTRO, 270);
            texto(g, "¡SÉ EL PRIMERO!", CENTRO, 300);
        }
        for (int i = 0; i < registros.size(); i++) {
            double y = 148 + i * 40;
            Color color = i == 0 ? TURQUESA : TEXTO;
            FuentePixel.dibujar(g, String.format("%2d.", i + 1), CENTRO - 206, y, 3, color);
            FuentePixel.dibujar(g, registros.get(i).getNombre(), CENTRO - 140, y, 3, color);
            String puntos = String.valueOf(registros.get(i).getPuntos());
            FuentePixel.dibujar(g, puntos, CENTRO + 206 - FuentePixel.ancho(puntos, 3), y, 3,
                    color);
        }
        String ruta = tabla.getArchivo().toString();
        if (ruta.length() > 70) {
            ruta = "..." + ruta.substring(ruta.length() - 67);
        }
        FuentePixel.centrado(g, ruta, CENTRO, 562, 1, Color.web("#bcbcbc"));
        FuentePixel.centrado(g, "ENTER O ESC PARA VOLVER", CENTRO, 592, 2, TURQUESA);
    }

    public void pausa(GraphicsContext g) {
        panel(g, CENTRO - 190, 220, 380, 210);
        FuentePixel.centrado(g, "PAUSA", CENTRO, 248, 6, DORADO);
        texto(g, "P O ESC: CONTINUAR", CENTRO, 320);
        texto(g, "R: REINICIAR", CENTRO, 348);
        texto(g, "M: MENÚ PRINCIPAL", CENTRO, 376);
    }

    public void fin(GraphicsContext g, Mundo mundo, TablaPuntajes tabla, String aviso,
            Menu botones, int reloj) {
        boolean victoria = mundo.getResultado() == ResultadoPartida.VICTORIA;
        fondo(g, reloj);
        panel(g, 40, 22, Config.ANCHO - 80, 630);
        double izquierda = 364;
        double derecha = 848;
        if (victoria) {
            FuentePixel.titulo(g, "¡VICTORIA!", izquierda, 50, 8, DORADO, ROJO);
            Imagenes.pintar(g, "canelo_retrato", izquierda - 196, 126);
            Imagenes.pintar(g, "vainilla_retrato", izquierda + 4, 126);
            texto(g, "¡VAINILLA ESTÁ A SALVO!", izquierda, 338);
        } else {
            FuentePixel.centrado(g, "GAME OVER", izquierda, 54, 8, ROJO);
            Imagenes.pintar(g, "canelo_derrotado_grande", izquierda - 72, 140);
            texto(g, mundo.getCausaDerrota(), izquierda, 338);
        }
        FuentePixel.centrado(g, "PUNTOS: " + mundo.getPuntuacion(), izquierda, 376, 4, Color.WHITE);
        texto(g, "ENEMIGOS DERROTADOS: " + mundo.getEnemigosDerrotados() + " DE "
                + mundo.getTotalEnemigos(), izquierda, 426);
        texto(g, "GLIFOS DE JADE: " + mundo.getGlifos() + " DE " + Config.GLIFOS_TOTALES,
                izquierda, 450);
        List<Puntaje> registros = tabla.getRegistros();
        if (!registros.isEmpty()) {
            texto(g, "MEJOR: " + registros.get(0).getNombre() + " - "
                    + registros.get(0).getPuntos(), izquierda, 474);
        }
        if (!aviso.isEmpty()) {
            FuentePixel.centrado(g, aviso, izquierda, 508, 2, TURQUESA);
        }

        FuentePixel.centrado(g, "TOP 10", derecha, 62, 5, DORADO);
        for (int i = 0; i < registros.size(); i++) {
            double y = 132 + i * 38;
            String puntos = String.valueOf(registros.get(i).getPuntos());
            FuentePixel.dibujar(g, String.format("%2d.", i + 1), derecha - 190, y, 3, TEXTO);
            FuentePixel.dibujar(g, registros.get(i).getNombre(), derecha - 124, y, 3, TEXTO);
            FuentePixel.dibujar(g, puntos, derecha + 200 - FuentePixel.ancho(puntos, 3), y, 3,
                    TEXTO);
        }

        botones.pintar(g);
        FuentePixel.centrado(g, "ENTER O R: REPETIR   M O ESC: MENÚ", CENTRO, 622, 2, TURQUESA);
    }
}
