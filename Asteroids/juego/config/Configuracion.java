package juego.config;

import gamelab.graphics.Color;
import java.util.List;

/**
 * Centraliza las constantes y configuraciones generales del juego.
 */
public final class Configuracion {

    // Dimensiones de la pantalla.
    public static final int ANCHO_PANTALLA = 800;
    public static final int ALTO_PANTALLA = 600;

    // Configuración de las vidas y del movimiento.
    public static final int VIDAS_MAXIMAS = 5;
    public static final double VELOCIDAD_POR_DEFECTO = 5.0;

    // Configuración de radios.
    public static final double RADIO_POR_DEFECTO = 20.0;
    public static final double RADIO_MINIMO = 5.0;
    public static final double RADIO_MAXIMO = 300.0;
    public static final double RADIO_DISPARO = 3.0;
    public static final double RADIO_ESTRELLA = 2.0;

    // Velocidad predeterminada de los elementos decorativos.
    public static final double VELOCIDAD_ESTRELLA = 0.2;

    // List.of() impide agregar, quitar o sustituir elementos.
    public static final List<Color> COLORES_DISPONIBLES = List.of(
        Color.BLUE,
        Color.GREEN,
        Color.YELLOW,
        Color.WHITE
    );

    /** Esta clase solo ofrece configuración; no debe instanciarse. */
    private Configuracion() {
    }
}
