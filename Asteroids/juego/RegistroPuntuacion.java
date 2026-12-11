package juego;

import java.util.Comparator;
import java.util.Objects;

/**
 * Representa el resultado de una partida de un piloto.
 */
public final class RegistroPuntuacion
        implements Comparable<RegistroPuntuacion> {

    /**
     * Orden alfabético ascendente por callsign.
     */
    public static final Comparator<RegistroPuntuacion> POR_CALLSIGN =
            Comparator.comparing(RegistroPuntuacion::callsign);

    /**
     * Orden descendente por cantidad de asteroides destruidos.
     */
    public static final Comparator<RegistroPuntuacion>
            POR_ASTEROIDES_DESTRUIDOS =
            Comparator.comparingInt(
                    RegistroPuntuacion::asteroidesDestruidos
            ).reversed();

    /**
     * Orden de mayor a menor eficiencia:
     * 1. Mayor cantidad de puntos por asteroide.
     * 2. Mayor puntuación total.
     * 3. Callsign alfabético ascendente.
     */
    public static final Comparator<RegistroPuntuacion> POR_EFICIENCIA =
            Comparator.comparingDouble(
                    RegistroPuntuacion::puntosPorAsteroide
            ).reversed()
            .thenComparing(
                    Comparator.comparingInt(
                            RegistroPuntuacion::puntos
                    ).reversed()
            )
            .thenComparing(RegistroPuntuacion::callsign);

    private final String callsign;
    private final int puntos;
    private final int asteroidesDestruidos;

    public RegistroPuntuacion(
            String callsign,
            int puntos,
            int asteroidesDestruidos) {

        if (callsign == null
                || !callsign.matches("[A-Z]{3}-\\d{2}")) {
            throw new IllegalArgumentException(
                    "El callsign debe tener el formato AAA-00.");
        }

        if (puntos < 0) {
            throw new IllegalArgumentException(
                    "Los puntos no pueden ser negativos.");
        }

        if (asteroidesDestruidos < 0) {
            throw new IllegalArgumentException(
                    "Los asteroides destruidos no pueden ser negativos.");
        }

        this.callsign = callsign;
        this.puntos = puntos;
        this.asteroidesDestruidos = asteroidesDestruidos;
    }

    public String callsign() {
        return callsign;
    }

    public int puntos() {
        return puntos;
    }

    public int asteroidesDestruidos() {
        return asteroidesDestruidos;
    }

    /**
     * Calcula los puntos obtenidos por cada asteroide destruido.
     * Si no se destruyeron asteroides, se utiliza 1 como divisor.
     */
    public double puntosPorAsteroide() {
        return (double) puntos
                / Math.max(1, asteroidesDestruidos);
    }

    /**
     * Orden natural: mayor puntuación primero.
     * En caso de empate, callsign ascendente.
     */
    @Override
    public int compareTo(RegistroPuntuacion otro) {
        int comparacion = Integer.compare(
                otro.puntos,
                this.puntos
        );

        if (comparacion != 0) {
            return comparacion;
        }

        return this.callsign.compareTo(otro.callsign);
    }

    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) {
            return true;
        }

        if (!(objeto instanceof RegistroPuntuacion otro)) {
            return false;
        }

        return puntos == otro.puntos
                && asteroidesDestruidos == otro.asteroidesDestruidos
                && callsign.equals(otro.callsign);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
                callsign,
                puntos,
                asteroidesDestruidos
        );
    }

    @Override
    public String toString() {
        return "RegistroPuntuacion{"
                + "callsign='" + callsign + '\''
                + ", puntos=" + puntos
                + ", asteroidesDestruidos=" + asteroidesDestruidos
                + '}';
    }
}
