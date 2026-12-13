package com.canelo.persistencia;

public class Puntaje {
    public static final int LARGO_NOMBRE = 12;
    private static final String ANONIMO = "Anónimo";

    private final String nombre;
    private final int puntos;

    public Puntaje(String nombre, int puntos) {
        this.nombre = limpiar(nombre);
        this.puntos = Math.max(0, puntos);
    }

    public static String limpiar(String texto) {
        if (texto == null) {
            return ANONIMO;
        }
        String limpio = texto.replaceAll("[;\\p{Cntrl}�﻿]", "").trim();
        if (limpio.length() > LARGO_NOMBRE) {
            limpio = limpio.substring(0, LARGO_NOMBRE).trim();
        }
        return limpio.isEmpty() ? ANONIMO : limpio;
    }

    public static Puntaje desdeLinea(String linea) {
        if (linea == null) {
            return null;
        }
        String texto = linea.replace("﻿", "").trim();
        int separador = texto.lastIndexOf(';');
        if (texto.startsWith("#") || separador <= 0) {
            return null;
        }
        try {
            int puntos = Integer.parseInt(texto.substring(separador + 1).trim());
            return puntos < 0 ? null : new Puntaje(texto.substring(0, separador), puntos);
        } catch (NumberFormatException error) {
            return null;
        }
    }

    public String aLinea() {
        return nombre + ";" + puntos;
    }

    public String getNombre() {
        return nombre;
    }

    public int getPuntos() {
        return puntos;
    }
}
