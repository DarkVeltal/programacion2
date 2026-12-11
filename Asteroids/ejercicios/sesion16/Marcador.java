package ejercicios.sesion16;

import java.util.HashMap;
import java.util.Map;

/**
 * Mantiene las puntuaciones de los jugadores.
 */
public final class Marcador {

    public static final int DESCONOCIDO = -1;

    private final Map<String, Integer> puntos = new HashMap<>();

    /**
     * Registra una cantidad de puntos.
     *
     * @param jugador nombre del jugador
     * @param cantidad puntos que se sumarán
     */
    public void anotar(String jugador, int cantidad) {

        validarNombre(jugador);

        if (cantidad < 0) {
            throw new IllegalArgumentException(
                "Los puntos no pueden ser negativos: " + cantidad
            );
        }

        puntos.merge(jugador, cantidad, Integer::sum);
    }

    /**
     * Método antiguo: devuelve -1 cuando el jugador no existe.
     */
    public int puntosDeConCodigo(String jugador) {
        return puntos.getOrDefault(jugador, DESCONOCIDO);
    }

    /**
     * Método nuevo: lanza una excepción si el jugador no existe.
     */
    public int puntosDe(String jugador) {

        validarNombre(jugador);

        if (!puntos.containsKey(jugador)) {
            throw new JugadorDesconocidoException(jugador);
        }

        return puntos.get(jugador);
    }

    /**
     * Comprueba que el nombre sea válido.
     */
    private void validarNombre(String jugador) {

        if (jugador == null || jugador.isBlank()) {
            throw new IllegalArgumentException(
                "El nombre del jugador no puede ser nulo ni vacío."
            );
        }
    }
}
