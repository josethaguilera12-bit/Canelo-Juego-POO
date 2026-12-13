package com.canelo.graficos;

final class Paleta {
    private Paleta() {
    }

    static int color(char letra) {
        switch (letra) {
            case '.': return 0;
            case 'k': return 0xFF000000;
            case 'w': return 0xFFFCFCFC;
            case 'a': return 0xFFBCBCBC;
            case 'A': return 0xFF747474;
            case 'r': return 0xFFD82800;
            case 'R': return 0xFF881400;
            case 'o': return 0xFFE45C10;
            case 'O': return 0xFFFC9838;
            case 'c': return 0xFFFCD8A8;
            case 'y': return 0xFFF0BC3C;
            case 'n': return 0xFF884418;
            case 'N': return 0xFF503000;
            case 't': return 0xFF00B8B8;
            case 'l': return 0xFFA4E4FC;
            case 'g': return 0xFF00A800;
            case 'G': return 0xFF58D854;
            case 'j': return 0xFF58F898;
            case 'J': return 0xFF008850;
            case 'p': return 0xFF6844FC;
            case 'P': return 0xFF4428BC;
            case 'm': return 0xFFF878F8;
            case 'M': return 0xFFD800CC;
            case '1': return 0xFF010101;
            case '2': return 0xFF020202;
            case '3': return 0xFF030303;
            case '4': return 0xFF040404;
            case '5': return 0xFF050505;
            default: throw new IllegalArgumentException("Color desconocido: " + letra);
        }
    }
}
