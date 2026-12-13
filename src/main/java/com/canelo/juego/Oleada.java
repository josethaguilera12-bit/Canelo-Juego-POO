package com.canelo.juego;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class Oleada {
    private final int filaCamara;
    private final List<Aparicion> apariciones;

    public Oleada(int filaCamara, Aparicion... apariciones) {
        this.filaCamara = filaCamara;
        this.apariciones = Collections.unmodifiableList(Arrays.asList(apariciones));
    }

    public int getFilaCamara() {
        return filaCamara;
    }

    public List<Aparicion> getApariciones() {
        return apariciones;
    }
}
