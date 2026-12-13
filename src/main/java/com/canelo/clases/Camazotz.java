package com.canelo.clases;

public class Camazotz extends Enemigo {
    public static final int SALUD = 30;
    public static final int ANCHO = 128;
    public static final int ALTO = 104;

    private static final int CICLO_PICADA = 230;
    private static final int CICLO_FURIOSO = 160;
    private static final int AVISO = 36;
    private static final int DURACION_PICADA = 40;
    private static final int ENTRADA = 70;
    private static final double VELOCIDAD_CALMA = 0.6;
    private static final double VELOCIDAD_FURIA = 0.9;
    private static final double VELOCIDAD_PICADA = 4.2;
    private static final double VELOCIDAD_PICADA_FURIA = 5.0;

    private double picadaX;
    private double picadaY;
    private int momento;

    public Camazotz(double x, double y) {
        super(x, y, ANCHO, ALTO, "camazotz", 34, 26, 60, 58, SALUD, 3000);
        animaciones.put("caminar", new Animacion(0, 0, 2, ancho, alto, 16 / 60.0));
        animaciones.put("furia", new Animacion(0, 2, 2, ancho, alto, 8 / 60.0));
    }

    public boolean enfurecido() {
        return getSalud() <= getSaludMaxima() / 2;
    }

    @Override
    protected String elegirAnimacion() {
        return enfurecido() ? "furia" : "caminar";
    }

    @Override
    protected void perseguir(double metaX, double metaY) {
        if (reloj < ENTRADA) {
            return;
        }
        int ciclo = enfurecido() ? CICLO_FURIOSO : CICLO_PICADA;
        momento = (momento + 1) % ciclo;
        int inicioPicada = ciclo - DURACION_PICADA;
        if (momento >= inicioPicada) {
            if (momento == inicioPicada) {
                picadaX = metaX;
                picadaY = metaY;
            }
            avanzarHacia(picadaX, picadaY, enfurecido() ? VELOCIDAD_PICADA_FURIA
                    : VELOCIDAD_PICADA);
        } else if (momento < inicioPicada - AVISO) {
            avanzarHacia(metaX, metaY, enfurecido() ? VELOCIDAD_FURIA : VELOCIDAD_CALMA);
        }
    }

    @Override
    protected int duracionDestello() {
        return 2;
    }

    @Override
    public void aturdir(int cuadros) {
        super.aturdir(cuadros + 20);
        momento = 0;
    }

    @Override
    protected double elevacion() {
        return (reloj / 32) % 2 == 0 ? 6 : 12;
    }
}
