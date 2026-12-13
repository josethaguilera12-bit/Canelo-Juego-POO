package com.canelo.clases;

public enum TipoObstaculo {
    ROCA("roca",          48,  48,         9,  14,   30,  28,  true),
    ESTACAS("estacas",    48,  48,        10,  13,   28,  28,  false),
    ESTELA("estela",      48,  60,        11,  20,   26,  34,  true),
    POZO("pozo",          48,  48,         9,  15,   30,  24,  false),
    COLUMNA("columna",    96,  40,         8,  10,   80,  22,  true);

    private final String imagen;
    private final int ancho;
    private final int alto;
    private final int golpeX;
    private final int golpeY;
    private final int golpeAncho;
    private final int golpeAlto;
    private final boolean detieneDisparos;

    TipoObstaculo(String imagen, int ancho, int alto, int golpeX, int golpeY,
            int golpeAncho, int golpeAlto, boolean detieneDisparos) {
        this.imagen = imagen;
        this.ancho = ancho;
        this.alto = alto;
        this.golpeX = golpeX;
        this.golpeY = golpeY;
        this.golpeAncho = golpeAncho;
        this.golpeAlto = golpeAlto;
        this.detieneDisparos = detieneDisparos;
    }

    public String getImagen() {
        return imagen;
    }

    public int getAncho() {
        return ancho;
    }

    public int getAlto() {
        return alto;
    }

    public int getGolpeX() {
        return golpeX;
    }

    public int getGolpeY() {
        return golpeY;
    }

    public int getGolpeAncho() {
        return golpeAncho;
    }

    public int getGolpeAlto() {
        return golpeAlto;
    }

    public boolean detieneDisparos() {
        return detieneDisparos;
    }

    public int columnas() {
        return ancho > 48 ? 2 : 1;
    }
}
