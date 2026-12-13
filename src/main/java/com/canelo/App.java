package com.canelo;

import java.io.IOException;
import java.util.HashMap;
import java.util.Optional;

import com.canelo.graficos.Imagenes;
import com.canelo.juego.Config;
import com.canelo.juego.EstadoJuego;
import com.canelo.juego.Mundo;
import com.canelo.juego.ResultadoPartida;
import com.canelo.mapa.MapaTiles;
import com.canelo.persistencia.Puntaje;
import com.canelo.persistencia.TablaPuntajes;
import com.canelo.ui.Hud;
import com.canelo.ui.Menu;
import com.canelo.ui.Pantallas;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Alert;
import javafx.scene.control.TextInputDialog;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.stage.Screen;
import javafx.stage.Stage;

public class App extends Application {
    private static final long PASO = 1_000_000_000L / Config.CUADROS_POR_SEGUNDO;
    private static final int ESPERA_FINAL = 40;

    public static HashMap<String, Image> imagenes = new HashMap<>();

    public static boolean arriba;
    public static boolean abajo;
    public static boolean izquierda;
    public static boolean derecha;
    public static boolean disparando;
    public static boolean mostrarColisiones;

    private final Menu menu = new Menu(Config.ANCHO / 2.0, 250, "JUGAR", "INSTRUCCIONES",
            "TOP 10", "SALIR");
    private final Menu botonesFin = new Menu(Config.ANCHO / 2.0, 556, "JUGAR DE NUEVO");

    private Stage ventana;
    private Scene escena;
    private GraphicsContext graficos;
    private double escala = 1;
    private MapaTiles mapa;
    private TablaPuntajes tabla;
    private Pantallas pantallas;
    private Hud hud;
    private Mundo mundo;
    private EstadoJuego estado = EstadoJuego.MENU;
    private int reloj;
    private int cuadrosEnEstado;
    private String aviso = "";
    private boolean pidiendoNombre;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage escenario) {
        ventana = escenario;
        inicializarComponentes();
        gestionarEventos();
        ventana.setTitle("Canelo en los túneles de Copán");
        ventana.setScene(escena);
        ventana.setResizable(false);
        ventana.show();
        cicloJuego();
    }

    private void inicializarComponentes() {
        cargarImagenes();
        mapa = new MapaTiles();
        tabla = new TablaPuntajes();
        pantallas = new Pantallas();
        hud = new Hud();

        double altoLibre = Screen.getPrimary().getVisualBounds().getHeight() - 40;
        double anchoLibre = Screen.getPrimary().getVisualBounds().getWidth() - 16;
        double ajuste = Math.min(altoLibre / Config.ALTO, anchoLibre / Config.ANCHO);
        escala = Math.min(1.0, Math.floor(ajuste * 48) / 48);

        Canvas canvas = new Canvas(Config.ANCHO * escala, Config.ALTO * escala);
        graficos = canvas.getGraphicsContext2D();
        escena = new Scene(new Group(canvas), canvas.getWidth(), canvas.getHeight(), Color.BLACK);
    }

    public static void cargarImagenes() {
        String[] nombres = {
            "tilemap",
            "canelo", "canelo_retrato", "canelo_derrotado_grande", "vainilla_retrato", "jaula",
            "murcielago", "alacran", "mono", "camazotz",
            "semilla", "polvo", "antorcha", "sello",
            "roca", "estacas", "estela", "pozo", "columna",
            "cacao", "jade", "vasija", "corazon", "corazon_hud", "glifo", "glifo_hud"
        };
        for (String nombre : nombres) {
            imagenes.put(nombre, Imagenes.cargar(nombre));
        }
    }

    private void cicloJuego() {
        new AnimationTimer() {
            private long anterior;
            private long acumulado;

            @Override
            public void handle(long ahora) {
                if (anterior == 0) {
                    anterior = ahora - PASO;
                }
                acumulado += Math.min(ahora - anterior, 6 * PASO);
                anterior = ahora;
                while (acumulado >= PASO - PASO / 8) {
                    actualizar();
                    acumulado -= PASO;
                }
               pintar(); 
            }
        }.start();
    }

    private void actualizar() {
        reloj++;
        cuadrosEnEstado++;
        if (estado == EstadoJuego.JUGANDO) {
            mundo.actualizar();
            if (mundo.terminada()) {
                terminarPartida();
            }
        }
    }

    private void pintar() {
        graficos.save();
        graficos.scale(escala, escala);
        switch (estado) {
            case MENU:
                pantallas.menu(graficos, menu, reloj);
                break;
            case INSTRUCCIONES:
                pantallas.instrucciones(graficos, reloj);
                break;
            case TOP10:
                pantallas.top10(graficos, tabla, reloj);
                break;
            case JUGANDO:
                mundo.pintar(graficos);
                hud.pintar(graficos, mundo);
                break;
            case PAUSA:
                mundo.pintar(graficos);
                hud.pintar(graficos, mundo);
                pantallas.pausa(graficos);
                break;
            default:
                pantallas.fin(graficos, mundo, tabla, aviso, botonesFin, reloj);
                break;
        }
        graficos.restore();
    }

    private void cambiarA(EstadoJuego nuevo) {
        estado = nuevo;
        cuadrosEnEstado = 0;
        soltarTeclas();
    }

    public static void soltarTeclas() {
        arriba = false;
        abajo = false;
        izquierda = false;
        derecha = false;
        disparando = false;
    }

    private void nuevaPartida() {
        mundo = new Mundo(mapa);
        aviso = "";
        cambiarA(EstadoJuego.JUGANDO);
    }

    private void terminarPartida() {
        boolean victoria = mundo.getResultado() == ResultadoPartida.VICTORIA;
        cambiarA(victoria ? EstadoJuego.VICTORIA : EstadoJuego.GAME_OVER);
        tabla.cargar();
        if (tabla.califica(mundo.getPuntuacion())) {
            pidiendoNombre = true;
            Platform.runLater(this::pedirNombre);
        }
    }

    private void pedirNombre() {
        TextInputDialog dialogo = new TextInputDialog();
        dialogo.initOwner(ventana);
        dialogo.setTitle("¡Entraste al Top 10!");
        dialogo.setHeaderText("Lograste " + mundo.getPuntuacion() + " puntos.");
        dialogo.setContentText("Tu nombre (máx. " + Puntaje.LARGO_NOMBRE + "):");
        Optional<String> respuesta = dialogo.showAndWait();

        tabla.agregar(respuesta.orElse(""), mundo.getPuntuacion());
        try {
            tabla.guardar();
            aviso = "PUNTUACIÓN GUARDADA";
        } catch (IOException error) {
            aviso = "NO SE PUDO GUARDAR";
            Alert alerta = new Alert(Alert.AlertType.WARNING,
                    "No se pudo escribir " + tabla.getArchivo() + "\n" + error.getMessage());
            alerta.initOwner(ventana);
            alerta.showAndWait();
        }
        soltarTeclas();
        cuadrosEnEstado = 0;
        pidiendoNombre = false;
    }

    private void gestionarEventos() {
        escena.setOnKeyPressed(evento -> teclaPresionada(evento.getCode()));
        escena.setOnKeyReleased(evento -> cambiarTecla(evento.getCode(), false));
        escena.setOnMouseMoved(evento -> {
            if (estado == EstadoJuego.MENU) {
                menu.apuntar(evento.getX() / escala, evento.getY() / escala);
            }
        });
        escena.setOnMouseClicked(evento -> {
            double x = evento.getX() / escala;
            double y = evento.getY() / escala;
            boolean pantallaFinal = estado == EstadoJuego.GAME_OVER || estado == EstadoJuego.VICTORIA;
            if (estado == EstadoJuego.MENU && menu.apuntar(x, y)) {
                elegirOpcion();
            } else if (estado == EstadoJuego.INSTRUCCIONES || estado == EstadoJuego.TOP10) {
                cambiarA(EstadoJuego.MENU);
            } else if (pantallaFinal && !pidiendoNombre && botonesFin.apuntar(x, y)) {
                nuevaPartida();
            }
        });
        ventana.focusedProperty().addListener((observable, antes, conFoco) -> {
            if (!conFoco) {
                soltarTeclas();
                if (estado == EstadoJuego.JUGANDO) {
                    cambiarA(EstadoJuego.PAUSA);
                }
            }
        });
    }

    private static void cambiarTecla(KeyCode tecla, boolean presionada) {
        switch (tecla) {
            case UP:
            case W:
                arriba = presionada;
                break;
            case DOWN:
            case S:
                abajo = presionada;
                break;
            case LEFT:
            case A:
                izquierda = presionada;
                break;
            case RIGHT:
            case D:
                derecha = presionada;
                break;
            case SPACE:
            case J:
                disparando = presionada;
                break;
            default:
                break;
        }
    }

    private void teclaPresionada(KeyCode tecla) {
        if (pidiendoNombre) {
            return;
        }
        if (tecla == KeyCode.F3) {
            mostrarColisiones = !mostrarColisiones;
            return;
        }
        boolean aceptar = tecla == KeyCode.ENTER;
        boolean salir = tecla == KeyCode.ESCAPE;
        switch (estado) {
            case MENU:
                if (tecla == KeyCode.UP || tecla == KeyCode.W) {
                    menu.subir();
                } else if (tecla == KeyCode.DOWN || tecla == KeyCode.S) {
                    menu.bajar();
                } else if (aceptar || tecla == KeyCode.SPACE) {
                    elegirOpcion();
                }
                break;
            case INSTRUCCIONES:
            case TOP10:
                if (aceptar || salir) {
                    cambiarA(EstadoJuego.MENU);
                }
                break;
            case JUGANDO:
                if (salir || tecla == KeyCode.P) {
                    cambiarA(EstadoJuego.PAUSA);
                } else {
                    cambiarTecla(tecla, true);
                }
                break;
            case PAUSA:
                if (salir || tecla == KeyCode.P) {
                    cambiarA(EstadoJuego.JUGANDO);
                } else if (tecla == KeyCode.R) {
                    nuevaPartida();
                } else if (tecla == KeyCode.M) {
                    cambiarA(EstadoJuego.MENU);
                }
                break;
            default:
                if (cuadrosEnEstado < ESPERA_FINAL) {
                    break;
                }
                if (aceptar || tecla == KeyCode.R) {
                    nuevaPartida();
                } else if (salir || tecla == KeyCode.M) {
                    cambiarA(EstadoJuego.MENU);
                }
                break;
        }
    }

    private void elegirOpcion() {
        switch (menu.elegida()) {
            case "JUGAR":
                nuevaPartida();
                break;
            case "INSTRUCCIONES":
                cambiarA(EstadoJuego.INSTRUCCIONES);
                break;
            case "TOP 10":
                tabla.cargar();
                cambiarA(EstadoJuego.TOP10);
                break;
            default:
                Platform.exit();
                break;
        }
    }
}
