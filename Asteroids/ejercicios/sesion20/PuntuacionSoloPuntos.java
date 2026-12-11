package ejercicios.sesion20;

/**
 * Representa el caso defectuoso: compara únicamente los puntos,
 * aunque equals también considera el nombre del jugador.
 */
public record PuntuacionSoloPuntos(String jugador, int puntos)
        implements Comparable<PuntuacionSoloPuntos> {

    @Override
    public int compareTo(PuntuacionSoloPuntos otra) {
        return Integer.compare(otra.puntos(), puntos());
    }
}