package com.canelo.graficos;

import java.util.LinkedHashMap;
import java.util.Map;

public final class FabricaSprites {
    private FabricaSprites() {
    }

    public static Map<String, Lienzo> crearTodos() {
        Map<String, Lienzo> sprites = new LinkedHashMap<>();
        ArtePersonajes.crear(sprites);
        ArteEscenario.crear(sprites);
        return sprites;
    }
}
