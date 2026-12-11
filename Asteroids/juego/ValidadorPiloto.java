package juego;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Validación y extracción de información de pilotos
 * mediante expresiones regulares precompiladas.
 */
public final class ValidadorPiloto {

    private static final Pattern PATRON_CALLSIGN =
            Pattern.compile("^[A-Z]{3}-\\d{2}$");

    private static final Pattern PATRON_REGISTRO =
            Pattern.compile(
                    "^([A-Z]{3}-\\d{2})\\s*;\\s*(\\d+)\\s*;\\s*(\\d+)$");

    private ValidadorPiloto() {
    }

    /**
     * Comprueba el formato AAA-99.
     */
    public static boolean esCallsignValido(String texto) {

        return texto != null
                && PATRON_CALLSIGN.matcher(texto).matches();
    }

    /**
     * Interpreta una línea con el formato:
     *
     * CALLSIGN ; PUNTOS ; ASTEROIDES_DESTRUIDOS
     *
     * Ejemplo:
     * HAL-99 ; 12500 ; 42
     *
     * Los tres grupos de captura corresponden a los tres campos.
     */
    public static RegistroPuntuacion parsearLineaSegura(
            String linea) {

        if (linea == null) {
            throw new IllegalArgumentException(
                    "La línea no puede ser null.");
        }

        Matcher matcher =
                PATRON_REGISTRO.matcher(linea.trim());

        if (!matcher.matches()) {
            throw new IllegalArgumentException(
                    "Formato de registro inválido: " + linea);
        }

        try {

            String callsign = matcher.group(1);

            int puntos = Integer.parseInt(
                    matcher.group(2));

            int asteroidesDestruidos = Integer.parseInt(
                    matcher.group(3));

            return new RegistroPuntuacion(
                    callsign,
                    puntos,
                    asteroidesDestruidos);

        } catch (NumberFormatException error) {

            throw new IllegalArgumentException(
                    "Los valores numéricos están fuera del rango permitido.",
                    error);
        }
    }
}