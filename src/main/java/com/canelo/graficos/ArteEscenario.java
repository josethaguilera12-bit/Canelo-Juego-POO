package com.canelo.graficos;

import static com.canelo.graficos.Lienzo.dibujo;
import static com.canelo.graficos.Lienzo.espejo;
import static com.canelo.graficos.Paleta.color;

import java.util.Map;

final class ArteEscenario {
    private static final int[][] ZONAS = {
        {0xFF3C2800, 0xFF6C5020, 0xFF5C8C3C, 0xFFA8D478, 0xFF1C3410},
        {0xFF34080C, 0xFF6C2018, 0xFFB83020, 0xFFF87858, 0xFF500400},
        {0xFF10102C, 0xFF303060, 0xFF4858D8, 0xFF98A8F8, 0xFF182068}
    };

    private ArteEscenario() {
    }

    static void crear(Map<String, Lienzo> sprites) {
        Lienzo[][] baldosas = new Lienzo[4][7];
        for (int zona = 0; zona < 3; zona++) {
            baldosas[zona][0] = zona(piso(), zona);
            baldosas[zona][1] = zona(pisoB(), zona);
            baldosas[zona][2] = zona(pisoConRestos(zona), zona);
            baldosas[zona][3] = zona(techo(), zona);
            baldosas[zona][4] = zona(ladrillos(), zona);
            baldosas[zona][5] = zona(ladrillosConRostro(), zona);
            baldosas[zona][6] = zona(ladrillosAdornados(zona), zona);
        }
        baldosas[3][0] = compuerta().ampliar(3);
        for (int zona = 0; zona < 3; zona++) {
            baldosas[3][1 + zona] = zona(puertaSecreta(), zona);
        }
        baldosas[3][4] = mosaico().ampliar(3);
        baldosas[3][5] = mosaico().ampliar(3);
        baldosas[3][6] = zona(techo(), 2);
        sprites.put("tilemap", Lienzo.hoja(baldosas));

        sprites.put("roca", roca().enCuadro(3, 48, 48));
        sprites.put("estacas", estacas().enCuadro(3, 48, 48));
        sprites.put("estela", estela().enCuadro(3, 48, 60));
        sprites.put("pozo", Lienzo.hoja(new Lienzo[] {pozo(false).enCuadro(3, 48, 48),
                pozo(true).enCuadro(3, 48, 48)}));
        sprites.put("columna", columna().enCuadro(3, 96, 40));

        sprites.put("cacao", cacao().enCuadro(3, 32, 36));
        sprites.put("jade", cuentaDeJade().enCuadro(3, 32, 36));
        sprites.put("vasija", vasija().enCuadro(3, 48, 48));
        sprites.put("corazon", corazon().enCuadro(3, 36, 36));
        sprites.put("corazon_hud", corazonPequeno().enCuadro(3, 26, 24));
        Lienzo glifo = glifo();
        sprites.put("glifo", Lienzo.hoja(new Lienzo[] {glifo.enCuadro(3, 40, 40),
                glifo.recolorear(color('y'), color('w')).enCuadro(3, 40, 40)}));
        sprites.put("glifo_hud", glifoPequeno().enCuadro(3, 24, 24));
        Lienzo sello = sello();
        sprites.put("sello", Lienzo.hoja(new Lienzo[] {sello.ampliar(3),
                sello.recolorear(color('j'), color('w')).ampliar(3),
                sello.recolorear(color('j'), color('A')).recolorear(color('J'), color('k'))
                        .ampliar(3)}));
        sprites.put("antorcha", Lienzo.hoja(new Lienzo[] {antorcha(false).enCuadro(3, 24, 40),
                antorcha(true).enCuadro(3, 24, 40)}));
        Lienzo semilla = semilla();
        sprites.put("semilla", Lienzo.hoja(new Lienzo[] {semilla.enCuadro(3, 14, 22),
                semilla.recolorear(color('y'), color('G')).enCuadro(3, 14, 22)}));
        sprites.put("polvo", Lienzo.hoja(new Lienzo[] {explosion(false).enCuadro(3, 32, 32),
                explosion(true).enCuadro(3, 32, 32)}));
    }

    private static Lienzo zona(Lienzo baldosa, int zona) {
        Lienzo l = baldosa;
        for (int i = 0; i < ZONAS[zona].length; i++) {
            l = l.recolorear(color((char) ('1' + i)), ZONAS[zona][i]);
        }
        return l.ampliar(3);
    }

    private static Lienzo lisa(char letra) {
        return new Lienzo(16, 16).rect(0, 0, 16, 16, color(letra));
    }

    private static Lienzo piso() {
        return lisa('1').rect(3, 4, 1, 1, color('2')).rect(11, 9, 2, 1, color('2'))
                .rect(6, 13, 1, 1, color('2'));
    }

    private static Lienzo pisoB() {
        return lisa('1').rect(9, 2, 1, 1, color('2')).rect(2, 10, 2, 1, color('2'))
                .rect(13, 14, 1, 1, color('2'));
    }

    private static Lienzo pisoConRestos(int zona) {
        Lienzo l = piso();
        if (zona == 0) {
            l.pegar(dibujo(".g..g.", "gg.gg.", ".gggg."), 6, 7);
        } else if (zona == 1) {
            l.pegar(dibujo("33...", "3....", "...44"), 6, 6);
        } else {
            l.pegar(dibujo(".aaaa.", "aakaka", "aaaaaa", ".akak."), 5, 6);
        }
        return l;
    }

    private static Lienzo techo() {
        return lisa('k').rect(4, 4, 1, 1, color('5')).rect(12, 11, 1, 1, color('5'));
    }

    private static Lienzo ladrillos() {
        return dibujo(
                "4444444444444444",
                "4444444444444444",
                "kkkkkkkkkkkkkkkk",
                "3333333533333335",
                "3333333533333335",
                "3333333533333335",
                "5555555555555555",
                "3335333333353333",
                "3335333333353333",
                "3335333333353333",
                "5555555555555555",
                "3333333533333335",
                "3333333533333335",
                "3333333533333335",
                "5555555555555555",
                "kkkkkkkkkkkkkkkk");
    }

    private static Lienzo ladrillosConRostro() {
        return ladrillos().pegar(espejo(
                "kkkkk",
                "k4444",
                "k4kk4",
                "k4kk4",
                "k4444",
                "k44kk",
                "k4kkk",
                "kkkkk"), 3, 4);
    }

    private static Lienzo ladrillosAdornados(int zona) {
        Lienzo l = ladrillos();
        if (zona == 0) {
            return l.pegar(dibujo("g..g", "g..g", "gg.g", ".g.g", ".g..", "gg.."), 4, 0);
        }
        if (zona == 1) {
            return l.rect(0, 6, 16, 2, color('c')).rect(0, 8, 16, 1, color('g'));
        }
        return l.pegar(espejo(
                "y.....",
                "yy...y",
                "yyy.yy",
                "yyyyky",
                "y.yyyy",
                ".....y"), 2, 5);
    }

    private static Lienzo puertaSecreta() {
        return ladrillos().pegar(dibujo(
                "..k.", "..k.", ".k..", ".k..", "..k.", "...k", "..kj", ".k..", ".k..",
                "k..."), 6, 3);
    }

    private static Lienzo compuerta() {
        Lienzo l = lisa('k');
        l.rect(0, 1, 16, 2, color('a'));
        for (int x = 1; x < 16; x += 4) {
            l.rect(x, 4, 2, 11, color('A'));
        }
        return l.pegar(espejo(
                ".kkk",
                "kJJJ",
                "kJkJ",
                "kJkJ",
                "kJJJ",
                "kJkk",
                ".kkk"), 4, 6);
    }

    private static Lienzo mosaico() {
        Lienzo l = lisa('k');
        for (int y = 0; y < 2; y++) {
            for (int x = 0; x < 2; x++) {
                l.rect(x * 8, y * 8, 7, 7, color((x + y) % 2 == 0 ? 'J' : 't'));
            }
        }
        return l.rect(7, 7, 1, 1, color('y'));
    }

    private static Lienzo roca() {
        return dibujo(
                ".......rr.......",
                "..r...kwwk...r..",
                "..wk..kwwk..kw..",
                "..kwkkkwwkkkwk..",
                "...kwaaaaaawk...",
                "..kaaaaaaaaaAk..",
                ".kaawaaaaaaaAAk.",
                "kaawaaaaaaaaAAAk",
                "kaaaaaaakaaaAAAk",
                "kaaaaaakaaaAAAAk",
                "kaaaaaaaaaaAAAAk",
                "kAaaaaaaAAAAAAAk",
                ".kAAAAAAAAAAAAk.",
                "..kkAAAAAAAAkk..",
                "....kkkkkkkk....");
    }

    private static Lienzo estacas() {
        return dibujo(
                "..r.....r....r..",
                ".krk...krk..krk.",
                ".kwk...kwk..kwk.",
                ".kok...kok..kok.",
                "kooOk.kooOkkooOk",
                "kooOk.kooOkkooOk",
                ".kkkrkkkkrkkkkk.",
                "....kwk....kwk..",
                "....kok....kok..",
                "...kooOk..kooOk.",
                "...kooOk..kooOk.",
                ".kkkkkkkkkkkkkk.",
                "kNNNNNNNNNNNNNNk",
                ".kkkkkkkkkkkkkk.");
    }

    private static Lienzo estela() {
        return espejo(
                ".....kkk",
                "....kaaa",
                "...kaaAA",
                "...kaAaa",
                "..kkkkkk",
                "..kaaaaa",
                "..kakrka",
                "..kakkka",
                "..kaaaaA",
                "..kaaaaA",
                "..kaakkk",
                "..kaakwk",
                "..kaakkk",
                "..kaaaaa",
                "..kaAaAA",
                "..kaaaaa",
                "..kgAaaa",
                ".kggkaaa",
                ".kAAAAAA",
                ".kkkkkkk");
    }

    private static Lienzo pozo(boolean burbuja) {
        Lienzo l = espejo(
                "....kkkk",
                "..kkaaaa",
                ".kaaAAkk",
                ".kaAkkkk",
                "kaAkkkkk",
                "kaAkkkkk",
                "kaAkkkkk",
                "kaAkkkkk",
                ".kAkkkkk",
                ".kaAkkrk",
                "..kaAAkk",
                "...kkaaa",
                ".....kkk");
        Lienzo gota = dibujo(".p.", "ppp", ".p.");
        return burbuja ? l.pegar(gota, 8, 3).pegar(gota, 4, 6)
                : l.pegar(gota, 4, 4).pegar(gota, 9, 6);
    }

    private static Lienzo columna() {
        return espejo(
                "....r......r....",
                "...kwk....kwk...",
                "kkkkwkkkkkkwkkkk",
                "kaakaaaaaaaaaaaa",
                "kaakaaaaaaaaaaaa",
                "kaakkkkkkkkkkkkk",
                "kaakAAAAAAAAAAAA",
                "kaakaaaaaaaaaaak",
                "kaakkkkkkkkkkkkk",
                "kaakAAAAAAAAAAAA",
                "kaakAAAAAAAAAAAA",
                "kkkkkkkkkkkkkkkk");
    }

    private static Lienzo cacao() {
        return dibujo(
                ".....kk...",
                "....kgk...",
                "...kkgkk..",
                "..koOookk.",
                ".koOoRoook",
                ".koOoRoook",
                ".koOoRoook",
                ".koooRoook",
                ".koooRoook",
                "..kooRook.",
                "...koook..",
                "....kkk...");
    }

    private static Lienzo cuentaDeJade() {
        return dibujo(
                "....kk....",
                "...kjjk...",
                "..kjwjJk..",
                ".kjwjjjJk.",
                "kjjjjjjJJk",
                "kjjjjjjJJk",
                "kjjjjjJJJk",
                ".kjjjjJJk.",
                ".kjjjJJJk.",
                "..kjJJJk..",
                "...kJJk...",
                "....kk....");
    }

    private static Lienzo vasija() {
        return espejo(
                "....kkkk",
                "....kOOO",
                ".....koo",
                "....kooo",
                "..kkOooo",
                ".kOooooo",
                ".kcccccc",
                ".kcRcRcR",
                ".kcccccc",
                ".koooooo",
                "..kooooo",
                "...koooo",
                "....kkRR",
                "......kk");
    }

    private static Lienzo corazon() {
        return dibujo(
                "..kk....kk..",
                ".krrk..krrk.",
                "krwrrkkrrrrk",
                "krwrrrrrrrrk",
                "krrrrrrrrrrk",
                "krrrrrrrrrrk",
                ".krrrrrrrrk.",
                "..krrrrrrk..",
                "...krrrrk...",
                "....krrk....",
                ".....kk.....");
    }

    private static Lienzo corazonPequeno() {
        return dibujo(
                ".rr..rr.",
                "rwrrrrrr",
                "rrrrrrrr",
                "rrrrrrrr",
                ".rrrrrr.",
                "..rrrr..",
                "...rr...");
    }

    private static Lienzo glifo() {
        return dibujo(
                "....kkkkk....",
                "..kkyyyyykk..",
                ".kyyjjjjjyyk.",
                ".kyjjjjjjjyk.",
                "kyjJJjjjJJjyk",
                "kyjJJjjjJJjyk",
                "kyjjjjJjjjjyk",
                "kyjjjjJjjjjyk",
                "kyjjJJJJJjjyk",
                ".kyjJwJwJjyk.",
                ".kyyjjjjjyyk.",
                "..kkyyyyykk..",
                "....kkkkk....");
    }

    private static Lienzo glifoPequeno() {
        return espejo(
                "..kk",
                ".kyy",
                "kyjj",
                "kyJj",
                "kyjj",
                "kyjJ",
                ".kyy",
                "..kk");
    }

    private static Lienzo sello() {
        return espejo(
                "........",
                "..kkkkkk",
                ".kaaaaaa",
                ".kaAAAAA",
                ".kaAkkkk",
                ".kaAkjjj",
                ".kaAkjJj",
                ".kaAkjJj",
                ".kaAkjjj",
                ".kaAkjJJ",
                ".kaAkjjj",
                ".kaAkkkk",
                ".kaAAAAA",
                ".kAAAAAA",
                "..kkkkkk",
                "........");
    }

    private static Lienzo antorcha(boolean otra) {
        Lienzo palo = dibujo(
                ".kkkkkk.",
                "..knnk..",
                "..knnk..",
                "..knnk..",
                "..knnk..",
                "..knnk..",
                "...kk...");
        Lienzo llama = otra
                ? dibujo("....r...", "...rrr..", "..rryr..", ".ryyyyr.", ".rywyyr.", "..ryyr..")
                : dibujo("...rr...", "..rrr...", "..ryyr..", ".ryyyyr.", ".ryywyr.", "..ryyr..");
        return new Lienzo(8, 13).pegar(llama, 0, 0).pegar(palo, 0, 6);
    }

    private static Lienzo semilla() {
        return dibujo(
                ".kk.",
                "kyyk",
                "kywk",
                "kyyk",
                "kyyk",
                ".kk.",
                ".oo.");
    }

    private static Lienzo explosion(boolean abierta) {
        if (abierta) {
            return dibujo(
                    "w........w",
                    ".y..w...y.",
                    "..........",
                    "..........",
                    "w...r...w.",
                    "..........",
                    "..........",
                    "..........",
                    ".y..w...y.",
                    "w........w");
        }
        return dibujo(
                "..........",
                "....w.....",
                ".w..y..w..",
                "..yyyyy...",
                "...yrry...",
                ".wyyrryyw.",
                "...yyyy...",
                "..y.y..y..",
                ".w..w...w.",
                "..........");
    }
}
