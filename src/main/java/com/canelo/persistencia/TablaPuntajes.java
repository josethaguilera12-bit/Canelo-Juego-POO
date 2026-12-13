package com.canelo.persistencia;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class TablaPuntajes {
    public static final int MAXIMO = 10;
    private static final String ARCHIVO = "top10.txt";

    private final List<Puntaje> registros = new ArrayList<>();
    private Path archivo;

    public TablaPuntajes() {
        this(rutaPredeterminada());
    }

    public TablaPuntajes(Path archivo) {
        this.archivo = archivo.toAbsolutePath();
        cargar();
    }

    private static Path rutaPredeterminada() {
        Path local = Paths.get(ARCHIVO).toAbsolutePath();
        Path comprobar = Files.exists(local) ? local : local.getParent();
        if (Files.isWritable(comprobar)) {
            return local;
        }
        return Paths.get(System.getProperty("user.home"), ARCHIVO);
    }

    public final void cargar() {
        registros.clear();
        if (!Files.isRegularFile(archivo)) {
            return;
        }
        try {
            String contenido = new String(Files.readAllBytes(archivo), StandardCharsets.UTF_8);
            for (String linea : contenido.split("\\R")) {
                Puntaje puntaje = Puntaje.desdeLinea(linea);
                if (puntaje != null) {
                    registros.add(puntaje);
                }
            }
        } catch (IOException error) {
            System.err.println("No se pudo leer " + archivo + ": " + error.getMessage());
        }
        ordenarYRecortar();
    }

    public boolean califica(int puntos) {
        if (puntos <= 0) {
            return false;
        }
        return registros.size() < MAXIMO || puntos > registros.get(registros.size() - 1).getPuntos();
    }

    public void agregar(String nombre, int puntos) {
        registros.add(new Puntaje(nombre, puntos));
        ordenarYRecortar();
    }

    private void ordenarYRecortar() {
        registros.sort(Comparator.comparingInt(Puntaje::getPuntos).reversed());
        while (registros.size() > MAXIMO) {
            registros.remove(registros.size() - 1);
        }
    }

    public void guardar() throws IOException {
        List<String> lineas = new ArrayList<>();
        lineas.add("# Top 10 de Canelo - formato: nombre;puntos");
        for (Puntaje puntaje : registros) {
            lineas.add(puntaje.aLinea());
        }
        Path temporal = archivo.resolveSibling(ARCHIVO + ".tmp");
        Files.write(temporal, lineas, StandardCharsets.UTF_8);
        Files.move(temporal, archivo, StandardCopyOption.REPLACE_EXISTING);
    }

    public List<Puntaje> getRegistros() {
        return Collections.unmodifiableList(registros);
    }

    public Path getArchivo() {
        return archivo;
    }
}
