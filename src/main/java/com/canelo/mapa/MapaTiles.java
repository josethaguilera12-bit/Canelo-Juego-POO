package com.canelo.mapa;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.canelo.clases.Tile;
import com.canelo.juego.Config;

import javafx.scene.shape.Rectangle;

public class MapaTiles {
    public static final int PISO = 0;
    public static final int PARED = 1;
    public static final int PUERTA = 2;
    public static final int COMPUERTA = 3;

    private static final String RECURSO = "/com/canelo/mapas/tuneles.txt";
    private static final String SIGNOS = ":.,;PKHVJXYZabcdef123456ABC";

    public static class Marca {
        private final char signo;
        private final int columna;
        private final int fila;

        Marca(char signo, int columna, int fila) {
            this.signo = signo;
            this.columna = columna;
            this.fila = fila;
        }

        public char getSigno() {
            return signo;
        }

        public int getColumna() {
            return columna;
        }

        public int getFila() {
            return fila;
        }
    }

    private final List<String> lineas;
    private final int[][] celdas = new int[Config.FILAS_MAPA][Config.COLUMNAS_MAPA];
    private final int[][] grupos = new int[Config.FILAS_MAPA][Config.COLUMNAS_MAPA];
    private final boolean[][] sinObstaculos =
            new boolean[Config.FILAS_MAPA][Config.COLUMNAS_MAPA];
    private final List<Marca> marcas = new ArrayList<>();
    private final ArrayList<Tile> tiles = new ArrayList<>();

    public MapaTiles() {
        this(cargar());
    }

    public MapaTiles(List<String> lineas) {
        this.lineas = lineas;
        for (int fila = 0; fila < Config.FILAS_MAPA; fila++) {
            for (int columna = 0; columna < Config.COLUMNAS_MAPA; columna++) {
                leerCasilla(lineas.get(fila).charAt(columna), columna, fila);
            }
        }
        crearTiles();
    }

    public MapaTiles copia() {
        return new MapaTiles(lineas);
    }

    private void leerCasilla(char signo, int columna, int fila) {
        if (signo >= '1' && signo <= '6') {
            celdas[fila][columna] = PUERTA;
            grupos[fila][columna] = signo - '0';
        } else if (signo >= 'A' && signo <= 'C') {
            celdas[fila][columna] = COMPUERTA;
            grupos[fila][columna] = signo - 'A' + 1;
        } else if (signo == ':' || (signo >= 'a' && signo <= 'f')) {
            celdas[fila][columna] = PARED;
        } else {
            celdas[fila][columna] = PISO;
        }
        sinObstaculos[fila][columna] = signo != '.';
        if (":.,;123456ABC".indexOf(signo) < 0) {
            marcas.add(new Marca(signo, columna, fila));
        }
    }

    private static List<String> cargar() {
        try (InputStream entrada = MapaTiles.class.getResourceAsStream(RECURSO)) {
            if (entrada == null) {
                throw new IOException("No se encontró " + RECURSO);
            }
            BufferedReader lector = new BufferedReader(
                    new InputStreamReader(entrada, StandardCharsets.UTF_8));
            List<String> filas = new ArrayList<>();
            String linea;
            while ((linea = lector.readLine()) != null) {
                String texto = linea.trim();
                if (!texto.isEmpty() && !texto.startsWith("#")) {
                    filas.add(texto);
                }
            }
            validar(filas);
            return filas;
        } catch (IOException error) {
            System.err.println("Mapa no válido, se usa uno de reserva: " + error.getMessage());
            return mapaDeReserva();
        }
    }

    private static void validar(List<String> filas) throws IOException {
        if (filas.size() != Config.FILAS_MAPA) {
            throw new IOException("El mapa tiene " + filas.size() + " filas");
        }
        boolean inicio = false;
        boolean jaula = false;
        for (int fila = 0; fila < filas.size(); fila++) {
            String linea = filas.get(fila);
            if (linea.length() != Config.COLUMNAS_MAPA) {
                throw new IOException("Fila " + fila + " con " + linea.length() + " columnas");
            }
            for (char signo : linea.toCharArray()) {
                if (SIGNOS.indexOf(signo) < 0) {
                    throw new IOException("Signo desconocido en la fila " + fila + ": " + signo);
                }
            }
            inicio = inicio || linea.indexOf('P') >= 0;
            jaula = jaula || linea.indexOf('K') >= 0;
        }
        if (!inicio || !jaula) {
            throw new IOException("Falta el inicio (P) o la jaula (K)");
        }
    }

    private static List<String> mapaDeReserva() {
        char[] pared = new char[Config.COLUMNAS_MAPA];
        Arrays.fill(pared, ':');
        List<String> filas = new ArrayList<>();
        for (int fila = 0; fila < Config.FILAS_MAPA; fila++) {
            char[] linea = pared.clone();
            if (fila > 0 && fila < Config.FILAS_MAPA - 1) {
                Arrays.fill(linea, 12, 28, '.');
            }
            if (fila == 2) {
                linea[19] = 'K';
            }
            if (fila == Config.FILAS_MAPA - 5) {
                linea[19] = 'P';
            }
            filas.add(new String(linea));
        }
        return filas;
    }

    private void crearTiles() {
        for (int fila = 0; fila < Config.FILAS_MAPA; fila++) {
            for (int columna = 0; columna < Config.COLUMNAS_MAPA; columna++) {
                tiles.add(new Tile(0, columna, fila));
            }
        }
        for (int fila = 0; fila < Config.FILAS_MAPA; fila++) {
            for (int columna = 0; columna < Config.COLUMNAS_MAPA; columna++) {
                vestir(columna, fila);
            }
        }
    }

    public static int zona(int fila) {
        return fila >= 101 ? 0 : (fila >= 57 ? 1 : 2);
    }

    private void vestir(int columna, int fila) {
        int zona = zona(fila);
        int azar = mezclar(columna, fila);
        int tipo;
        if (celdas[fila][columna] == PARED) {
            if (esSolida(columna, fila + 1)) {
                tipo = zona * 7 + 3;
            } else {
                int cara = azar % 7 == 0 ? 5 : (azar % 5 == 0 ? 6 : 4);
                tipo = zona * 7 + cara;
            }
        } else if (celdas[fila][columna] == PUERTA) {
            tipo = 22 + zona;
        } else if (celdas[fila][columna] == COMPUERTA) {
            tipo = 21;
        } else if (enCamara(columna, fila)) {
            tipo = 25;
        } else {
            int piso = azar < 7 ? 2 : (azar < 30 ? 1 : 0);
            tipo = zona * 7 + piso;
        }
        Tile tile = getTile(columna, fila);
        tile.setTipoTile(tipo);
        boolean roca = celdas[fila][columna] == PARED && esSolida(columna, fila + 1);
        tile.setBordes(roca && !esSolida(columna - 1, fila),
                roca && !esSolida(columna + 1, fila),
                roca && !esSolida(columna, fila - 1));
    }

    public static int mezclar(int columna, int fila) {
        int h = columna * 374761393 + fila * 668265263;
        h = (h ^ (h >>> 13)) * 1274126177;
        return Math.floorMod(h ^ (h >>> 16), 97);
    }

    private boolean enCamara(int columna, int fila) {
        char signo = lineas.get(fila).charAt(columna);
        if (signo == ';') {
            return true;
        }
        return "HVJXYZ".indexOf(signo) >= 0
                && (lineas.get(fila).charAt(columna - 1) == ';'
                || lineas.get(fila).charAt(columna + 1) == ';');
    }

    public Tile getTile(int columna, int fila) {
        return tiles.get(fila * Config.COLUMNAS_MAPA + columna);
    }

    public boolean esSolida(int columna, int fila) {
        if (columna < 0 || fila < 0 || columna >= Config.COLUMNAS_MAPA
                || fila >= Config.FILAS_MAPA) {
            return true;
        }
        return celdas[fila][columna] != PISO;
    }

    public int getCelda(int columna, int fila) {
        return celdas[fila][columna];
    }

    public int getGrupo(int columna, int fila) {
        return grupos[fila][columna];
    }

    public boolean sinObstaculos(int columna, int fila) {
        return sinObstaculos[fila][columna];
    }

    public List<Marca> getMarcas() {
        return marcas;
    }

    public boolean chocaCon(Rectangle r) {
        int desdeColumna = (int) Math.floor(r.getX() / Config.TILE);
        int hastaColumna = (int) Math.floor((r.getX() + r.getWidth() - 0.001) / Config.TILE);
        int desdeFila = (int) Math.floor(r.getY() / Config.TILE);
        int hastaFila = (int) Math.floor((r.getY() + r.getHeight() - 0.001) / Config.TILE);
        for (int fila = desdeFila; fila <= hastaFila; fila++) {
            for (int columna = desdeColumna; columna <= hastaColumna; columna++) {
                if (esSolida(columna, fila)) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean lineaLibre(double x1, double y1, double x2, double y2, double margen) {
        double largo = Math.hypot(x2 - x1, y2 - y1);
        if (largo < 1) {
            return true;
        }
        double nx = -(y2 - y1) / largo * margen;
        double ny = (x2 - x1) / largo * margen;
        int pasos = (int) (largo / 12) + 1;
        for (int i = 0; i <= pasos; i++) {
            double x = x1 + (x2 - x1) * i / pasos;
            double y = y1 + (y2 - y1) * i / pasos;
            if (esSolidaEn(x + nx, y + ny) || esSolidaEn(x - nx, y - ny)) {
                return false;
            }
        }
        return true;
    }

    private boolean esSolidaEn(double x, double y) {
        return esSolida((int) Math.floor(x / Config.TILE), (int) Math.floor(y / Config.TILE));
    }

    public List<int[]> abrirPuerta(int grupo) {
        return abrir(PUERTA, grupo);
    }

    public List<int[]> abrirCompuerta(int grupo) {
        return abrir(COMPUERTA, grupo);
    }

    private List<int[]> abrir(int tipo, int grupo) {
        List<int[]> abiertas = new ArrayList<>();
        for (int fila = 0; fila < Config.FILAS_MAPA; fila++) {
            for (int columna = 0; columna < Config.COLUMNAS_MAPA; columna++) {
                if (celdas[fila][columna] == tipo && grupos[fila][columna] == grupo) {
                    celdas[fila][columna] = PISO;
                    abiertas.add(new int[] {columna, fila});
                }
            }
        }
        for (int[] casilla : abiertas) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dx = -1; dx <= 1; dx++) {
                    int columna = casilla[0] + dx;
                    int fila = casilla[1] + dy;
                    if (columna >= 0 && fila >= 0 && columna < Config.COLUMNAS_MAPA
                            && fila < Config.FILAS_MAPA) {
                        vestir(columna, fila);
                    }
                }
            }
        }
        return abiertas;
    }
}
