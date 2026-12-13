package com.canelo.juego;

import static com.canelo.juego.TipoEnemigo.ALACRAN;
import static com.canelo.juego.TipoEnemigo.MONO;
import static com.canelo.juego.TipoEnemigo.MURCIELAGO;

import java.util.ArrayList;
import java.util.List;

public class PlanOleadas {
    private final List<Oleada> oleadas = new ArrayList<>();
    private int siguiente;

    public PlanOleadas() {
        agregar(133, a(ALACRAN, 18, 133), a(ALACRAN, 21, 132));
        agregar(126, a(MURCIELAGO, 7, 127), a(MURCIELAGO, 6, 130));
        agregar(117, a(MONO, 9, 117));
        agregar(110, a(ALACRAN, 18, 112));
        agregar(105, a(MONO, 28, 112));
        agregar(98, a(MURCIELAGO, 27, 104));
        agregar(90, a(ALACRAN, 27, 93), a(ALACRAN, 30, 92));
        agregar(83, a(MONO, 14, 90));
        agregar(73, a(ALACRAN, 13, 77), a(MURCIELAGO, 11, 78));
        agregar(66, a(MONO, 30, 73));
        agregar(58, a(MURCIELAGO, 28, 62));
        agregar(46, a(ALACRAN, 29, 49));
        agregar(39, a(MURCIELAGO, 10, 46), a(MONO, 12, 47));
        agregar(30, a(MONO, 10, 33));
        agregar(23, a(MURCIELAGO, 18, 29), a(MURCIELAGO, 23, 29));
        agregar(15, a(MURCIELAGO, 19, 20), a(ALACRAN, 21, 22), a(MONO, 20, 24));
    }

    private void agregar(int filaCamara, Aparicion... apariciones) {
        oleadas.add(new Oleada(filaCamara, apariciones));
    }

    private static Aparicion a(TipoEnemigo tipo, int columna, int fila) {
        return new Aparicion(tipo, columna, fila);
    }

    public void activar(Mundo mundo) {
        int filaActual = (int) (mundo.getCamara().getY() / Config.TILE);
        while (siguiente < oleadas.size() && filaActual <= oleadas.get(siguiente).getFilaCamara()) {
            for (Aparicion aparicion : oleadas.get(siguiente).getApariciones()) {
                mundo.aparecer(aparicion);
            }
            siguiente++;
        }
    }

    public int totalEnemigos() {
        int total = 0;
        for (Oleada oleada : oleadas) {
            total += oleada.getApariciones().size();
        }
        return total;
    }

    public List<Oleada> getOleadas() {
        return oleadas;
    }
}
