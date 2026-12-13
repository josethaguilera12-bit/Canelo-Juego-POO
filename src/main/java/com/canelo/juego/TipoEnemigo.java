package com.canelo.juego;

import com.canelo.clases.Alacran;
import com.canelo.clases.Enemigo;
import com.canelo.clases.Mono;
import com.canelo.clases.Murcielago;

public enum TipoEnemigo {
    MURCIELAGO,
    ALACRAN,
    MONO;

    public Enemigo crear(double x, double y) {
        switch (this) {
            case MURCIELAGO:
                return new Murcielago(x, y);
            case ALACRAN:
                return new Alacran(x, y);
            default:
                return new Mono(x, y);
        }
    }
}
