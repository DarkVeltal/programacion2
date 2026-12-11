package ejercicios.sesion20;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public final class Ranking {

    /**
     * Orden alfabético por nombre.
     */
    public static final Comparator<Puntuacion> POR_NOMBRE =
            Comparator.comparing(Puntuacion::jugador);

    /**
     * Orden por puntos, de menor a mayor.
     */
    public static final Comparator<Puntuacion> POR_PUNTOS_ASCENDENTE =
            Comparator.comparingInt(Puntuacion::puntos);

    private final List<Puntuacion> puntuaciones = new ArrayList<>();

    public void anotar(Puntuacion puntuacion) {
        puntuaciones.add(
                Objects.requireNonNull(puntuacion, "La puntuación no puede ser null.")
        );
    }

    /**
     * Devuelve una copia ordenada según el orden natural de Puntuacion.
     */
    public List<Puntuacion> ordenadas() {
        List<Puntuacion> copia = new ArrayList<>(puntuaciones);
        Collections.sort(copia);
        return copia;
    }

    /**
     * Devuelve una copia ordenada según el Comparator recibido.
     */
    public List<Puntuacion> ordenadasPor(Comparator<Puntuacion> comparador) {
        Objects.requireNonNull(comparador, "El comparador no puede ser null.");

        List<Puntuacion> copia = new ArrayList<>(puntuaciones);
        copia.sort(comparador);
        return copia;
    }

    public int cuantas() {
        return puntuaciones.size();
    }

    /**
     * Busca una puntuación usando el orden natural.
     *
     * La copia se ordena antes de utilizar binarySearch.
     * Devuelve el índice si encuentra el elemento o un valor negativo
     * si no está presente.
     */
    public int posicionDe(Puntuacion puntuacion) {
        Objects.requireNonNull(puntuacion, "La puntuación no puede ser null.");

        List<Puntuacion> copiaOrdenada = ordenadas();
        return Collections.binarySearch(copiaOrdenada, puntuacion);
    }

    /**
     * Elimina las puntuaciones inferiores al mínimo indicado.
     */
    public void descartarPorDebajoDe(int minimo) {
        puntuaciones.removeIf(puntuacion -> puntuacion.puntos() < minimo);
    }
}