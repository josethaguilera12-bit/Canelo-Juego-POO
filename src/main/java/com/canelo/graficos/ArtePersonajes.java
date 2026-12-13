package com.canelo.graficos;

import static com.canelo.graficos.Lienzo.dibujo;
import static com.canelo.graficos.Lienzo.espejo;
import static com.canelo.graficos.Paleta.color;

import java.util.Map;

final class ArtePersonajes {

    private ArtePersonajes() {
    }

    static void crear(Map<String, Lienzo> sprites) {
        Lienzo espalda = caneloEspalda();
        Lienzo frente = caneloFrente();
        sprites.put("canelo", Lienzo.hoja(
                caminata(espalda), caminata(frente),
                new Lienzo[] {caneloDerrotado().enCuadro(3, 48, 56)}));
        sprites.put("canelo_derrotado_grande", caneloDerrotado().enCuadro(9, 144, 168));
        sprites.put("canelo_retrato", retrato(frente));
        sprites.put("vainilla_retrato", retrato(vainilla()));
        sprites.put("jaula", Lienzo.hoja(new Lienzo[] {jaula(false), jaula(true)}));

        sprites.put("murcielago", conDestello(murcielago(false).enCuadro(3, 44, 44),
                murcielago(true).enCuadro(3, 44, 44)));
        sprites.put("alacran", conDestello(alacran(false).enCuadro(3, 48, 40),
                alacran(true).enCuadro(3, 48, 40)));
        sprites.put("mono", conDestello(mono().enCuadro(3, 52, 48),
                monoSaltando().enCuadro(3, 52, 48)));
        Lienzo arriba = camazotzAlasArriba();
        Lienzo abajo = camazotzAlasAbajo();
        sprites.put("camazotz", conDestello(arriba.enCuadro(4, 128, 104),
                abajo.enCuadro(4, 128, 104), furioso(arriba).enCuadro(4, 128, 104),
                furioso(abajo).enCuadro(4, 128, 104)));
    }

    private static Lienzo conDestello(Lienzo... cuadros) {
        Lienzo[] golpe = new Lienzo[cuadros.length];
        for (int i = 0; i < cuadros.length; i++) {
            golpe[i] = cuadros[i].silueta(color('w'));
        }
        return Lienzo.hoja(cuadros, golpe);
    }

    private static Lienzo[] caminata(Lienzo quieto) {
        return new Lienzo[] {
            quieto.enCuadro(3, 48, 56),
            paso(quieto, 0).enCuadro(3, 48, 56),
            paso(quieto, 8).enCuadro(3, 48, 56)
        };
    }

    private static Lienzo paso(Lienzo quieto, int desde) {
        Lienzo l = quieto.copia();
        for (int x = desde; x < desde + 8; x++) {
            l.punto(x, 15, quieto.leer(x, 16));
            l.punto(x, 16, quieto.leer(x, 17));
            l.punto(x, 17, 0);
        }
        return l;
    }

    private static Lienzo caneloFrente() {
        return espejo(
                ".kk.....",
                ".kok....",
                ".komk...",
                ".komookk",
                "..kooooo",
                ".knyyynn",
                ".kyllynn",
                ".koyyyoo",
                ".koowkoo",
                ".koowkoo",
                ".kocccck",
                "..kcccRR",
                "..kktttt",
                ".kookktc",
                ".kk.kocc",
                "...kooco",
                "...krrk.",
                "..krrrk.");
    }

    private static Lienzo caneloEspalda() {
        Lienzo l = espejo(
                ".kk.....",
                ".kok....",
                ".kook...",
                ".kooookk",
                "..kooooo",
                ".kyooooo",
                ".kynnnnn",
                ".koooooo",
                ".koooOOO",
                "..kooooo",
                "...koooo",
                "..kktttt",
                ".kookttt",
                ".kk.knnn",
                "...kknyn",
                "...kooko",
                "...krrk.",
                "..krrrk.");
        l.pegar(dibujo("G", "y", "y", "y", "y", "y", "y", "y"), 14, 5);
        l.pegar(dibujo("k", "k", "k", "k", "k", "k", "k", "k"), 15, 5);
        return l;
    }

    private static Lienzo caneloDerrotado() {
        Lienzo l = espejo(
                "........",
                "........",
                "........",
                "....kkkk",
                "kk.koooo",
                "kokooooo",
                ".koooooo",
                ".kookoko",
                ".koookoo",
                ".kookoko",
                ".kocccck",
                "..kcccmm",
                "...ktttt",
                ".kookccc",
                "kooookcc",
                "krrrkooc",
                "krrrkkkk",
                ".kkk....");
        Lienzo estrella = dibujo(".y.", "yyy", ".y.");
        return l.pegar(estrella, 1, 0).pegar(estrella, 7, 0).pegar(estrella, 12, 0);
    }

    private static Lienzo retrato(Lienzo frente) {
        return new Lienzo(16, 16).pegar(frente, 0, 0).ampliar(12);
    }

    private static Lienzo vainilla() {
        Lienzo l = caneloFrente()
                .recolorear(color('c'), color('w'))
                .recolorear(color('o'), color('c'))
                .recolorear(color('n'), color('c'))
                .recolorear(color('y'), color('c'))
                .recolorear(color('l'), color('c'))
                .recolorear(color('t'), color('M'))
                .recolorear(color('r'), color('g'));
        return l.pegar(dibujo(".M.", "MyM", ".M."), 11, 3);
    }

    private static Lienzo jaula(boolean abierta) {
        Lienzo l = new Lienzo(32, 32);
        l.rect(2, 28, 28, 4, color('A')).rect(2, 28, 28, 1, color('a'));
        l.pegar(vainilla(), 8, 10);
        l.rect(2, 4, 28, 4, color('n')).rect(2, 4, 28, 1, color('y'));
        l.pegar(dibujo(".wwww.", "wkwwkw", "wwwwww", ".wkwk."), 13, 3);
        if (abierta) {
            l.rect(2, 8, 2, 20, color('y')).rect(28, 8, 2, 20, color('y'));
            Lienzo estrella = dibujo(".w.", "www", ".w.");
            l.pegar(estrella, 5, 11).pegar(estrella, 24, 10).pegar(estrella, 25, 20);
        } else {
            for (int x = 3; x <= 29; x += 5) {
                l.rect(x, 8, 1, 20, color('y'));
            }
            l.rect(14, 19, 4, 4, color('y')).rect(15, 20, 2, 2, color('k'));
        }
        return l.ampliar(3);
    }

    private static Lienzo murcielago(boolean alasAbajo) {
        if (alasAbajo) {
            return espejo(
                    ".......",
                    ".......",
                    ".....k.",
                    "....kpk",
                    "...kppp",
                    "..kpppp",
                    ".kppprp",
                    "kpppppp",
                    "kppkkpw",
                    "kpk..kp",
                    "kk....k",
                    "k......",
                    ".......",
                    ".......");
        }
        return espejo(
                "k......",
                "kk.....",
                "kpk....",
                "kppk.k.",
                "kpppkpk",
                "kpppppp",
                "kpppprp",
                ".kppppp",
                ".kpkkpw",
                "..k..kp",
                "......k",
                ".......",
                ".......",
                ".......");
    }

    private static Lienzo alacran(boolean segundoPaso) {
        if (segundoPaso) {
            return espejo(
                    "......ky",
                    ".....kyk",
                    ".....kok",
                    ".k....kr",
                    "..k..kkr",
                    "...kkrrr",
                    ".kk.krrr",
                    "k.kkrwkr",
                    "...kkrrr",
                    "..kk.krr",
                    ".krrk.kk",
                    ".k.rrk..",
                    "..kkk...");
        }
        return espejo(
                "......ky",
                ".....kyk",
                ".....kok",
                "......kr",
                "k....kkr",
                ".k..krrr",
                "..kkkrrr",
                "kk..krwk",
                "..kkkrrr",
                ".k...krr",
                "krrk..kk",
                "k.rrk...",
                ".kkk....");
    }

    private static Lienzo mono() {
        return espejo(
                "....kkkk",
                "...knnnn",
                "..knnnnn",
                "kkknnccc",
                "kcknckkc",
                "kcknckkc",
                "kkknnccc",
                "...knccR",
                "..kkkkkk",
                ".knnknnc",
                "knnk.knc",
                "knk..knn",
                "kck.knnk",
                "kk..knk.",
                "...knnk.",
                "..kccck.");
    }

    private static Lienzo monoSaltando() {
        return espejo(
                "kk..kkkk",
                "kck.knnn",
                "knk.knnn",
                "knkknccc",
                ".knknkkc",
                ".knknkkc",
                "..kknccc",
                "...knccR",
                "...kkRRR",
                "...knnnc",
                "...knncc",
                "..knnknn",
                ".knnk.kk",
                "kck.....",
                "kk......",
                "........");
    }

    private static Lienzo camazotzAlasArriba() {
        return espejo(
                "k............g.r",
                "kk...........ggr",
                "kpk......k...kgr",
                "kppk.....kk..kyy",
                "kpppk....kmk.kyy",
                "kppppk...kmmkkkk",
                "kpPpppk..kmpppPP",
                "kpPppppk.kpppppp",
                "kppPpppppkpPyypp",
                "kppPppppppkpPyrp",
                "kpppPppppppkppPP",
                "kppppPpppppkpPmm",
                "kpp.kppppppkpkkk",
                "kk...kpppppkkkwk",
                "......kppppkkwkk",
                ".......kpppykjjj",
                "........kkpyyyyy",
                "..........kpPjjP",
                "..........kpPPjj",
                "..........kpPPPP",
                "..........kpPPPP",
                "...........kpPPP",
                "...........kpPkk",
                "...........kpk..",
                "..........kwkwk.",
                "..........k.k.k.");
    }

    private static Lienzo camazotzAlasAbajo() {
        return espejo(
                ".............g.r",
                ".............ggr",
                ".........k...kgr",
                ".........kk..kyy",
                ".........kmk.kyy",
                ".........kmmkkkk",
                ".........kmpppPP",
                "........kkpppppp",
                "......kkpkpPyypp",
                "....kkpppPkpPyrp",
                "..kkpppPPppkppPP",
                ".kpppPPppppkpPmm",
                ".kppPPpppppkpkkk",
                "kppPPppppppkkkwk",
                "kpPPpppkpppkkwkk",
                "kpPppkk.kppykjjj",
                "kpPpk....kpyyyyy",
                "kppk......kpPjjP",
                "kpk.......kpPPjj",
                "kpk.......kpPPPP",
                "kk........kpPPPP",
                "k..........kpPPP",
                "...........kpPkk",
                "...........kpk..",
                "..........kwkwk.",
                "..........k.k.k.");
    }

    private static Lienzo furioso(Lienzo normal) {
        return normal.recolorear(color('p'), color('r'))
                .recolorear(color('P'), color('R'))
                .recolorear(color('m'), color('O'));
    }
}
