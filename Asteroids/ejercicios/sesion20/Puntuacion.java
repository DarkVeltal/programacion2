package ejercicios.sesion20;

/**
 * Representa la puntuación de un jugador.
 *
 * Orden natural:
 * 1. Mayor puntuación primero.
 * 2. En caso de empate, orden alfabético por nombre.
 */
public record Puntuacion(String jugador, int puntos)
        implements Comparable<Puntuacion> {

    @Override
    public int compareTo(Puntuacion otra) {
        int porPuntos = Integer.compare(otra.puntos(), puntos());

        if (porPuntos != 0) {
            return porPuntos;
        }

        return jugador().compareTo(otra.jugador());
    }
}