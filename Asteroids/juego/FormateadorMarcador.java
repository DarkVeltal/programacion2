package juego;

import java.util.Locale;

/**
 * Formatea estadísticas del videojuego utilizando
 * un Locale explícito.
 */
public final class FormateadorMarcador {

    private FormateadorMarcador() {
    }

    public static String formatearResumen(
            Locale locale,
            String callsign,
            int puntos,
            double precisionPorcentaje) {

        Locale localeSeguro =
                locale != null
                        ? locale
                        : Locale.US;

        return String.format(
                localeSeguro,
                "PILOTO %s | PUNTOS %,d | PRECISION %.1f%%",
                callsign,
                puntos,
                precisionPorcentaje);
    }
}