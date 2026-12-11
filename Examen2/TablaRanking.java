
package juego;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Administra los registros de puntuación del juego.
 */
public final class TablaRanking {

    private final List<RegistroPuntuacion> registros =
            new ArrayList<>();

    /**
     * Agrega un nuevo registro al ranking.
     */
    public void registrar(RegistroPuntuacion registro) {
        registros.add(Objects.requireNonNull(
                registro,
                "El registro no puede ser null."
        ));
    }

    /**
     * Devuelve los primeros registros según el orden natural.
     * No modifica la lista interna.
     */
    public List<RegistroPuntuacion> top(int limite) {
        return topOrdenadoPor(
                Comparator.naturalOrder(),
                limite
        );
    }

    /**
     * Devuelve una copia ordenada utilizando el comparador indicado.
     */
    public List<RegistroPuntuacion> ordenadosPor(
            Comparator<RegistroPuntuacion> comparador) {

        Objects.requireNonNull(
                comparador,
                "El comparador no puede ser null."
        );

        List<RegistroPuntuacion> copia =
                new ArrayList<>(registros);

        copia.sort(comparador);

        return copia;
    }

    /**
     * Devuelve los primeros 'limite' registros según el comparador.
     * La lista interna permanece sin modificaciones.
     */
    public List<RegistroPuntuacion> topOrdenadoPor(
            Comparator<RegistroPuntuacion> comparador,
            int limite) {

        Objects.requireNonNull(
                comparador,
                "El comparador no puede ser null."
        );

        if (limite <= 0) {
            return new ArrayList<>();
        }

        List<RegistroPuntuacion> copia =
                ordenadosPor(comparador);

        int cantidad = Math.min(limite, copia.size());

        return new ArrayList<>(copia.subList(0, cantidad));
    }

    /**
     * Busca una puntuación mediante búsqueda binaria.
     *
     * Devuelve un índice no negativo si existe o un valor
     * negativo si no se encuentra.
     */
    public int buscarPorPuntos(int puntosBuscados) {

        Comparator<RegistroPuntuacion> comparador =
                Comparator.comparingInt(
                        RegistroPuntuacion::puntos
                ).reversed();

        List<RegistroPuntuacion> copia =
                ordenadosPor(comparador);

        RegistroPuntuacion clave =
                new RegistroPuntuacion("AAA-00", puntosBuscados, 0);

        return Collections.binarySearch(
                copia,
                clave,
                comparador
        );
    }

    /**
     * Busca un registro por callsign mediante búsqueda binaria.
     * La búsqueda no modifica el orden interno del ranking.
     */
    public int buscarPorCallsign(String callsignBuscado) {

        Objects.requireNonNull(
                callsignBuscado,
                "El callsign no puede ser null."
        );

        String normalizado = callsignBuscado
                .trim()
                .toUpperCase(Locale.ROOT);

        // El ordenamiento y la búsqueda utilizan el mismo criterio.
        Comparator<RegistroPuntuacion> comparador =
                RegistroPuntuacion.POR_CALLSIGN;

        List<RegistroPuntuacion> copia =
                ordenadosPor(comparador);

        // Registro auxiliar que funciona como clave de búsqueda.
        RegistroPuntuacion clave =
                new RegistroPuntuacion(normalizado, 0, 0);

        return Collections.binarySearch(
                copia,
                clave,
                comparador
        );
    }
}
