package ejercicios.sesion18;

import ejercicios.sesion17.Jugador;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class Partida {

    private final List<String> historial = new ArrayList<>();
    private final Set<Jugador> participantes = new LinkedHashSet<>();
    private final Map<Jugador, Integer> puntos = new LinkedHashMap<>();

    public boolean apuntar(Jugador jugador) {
        if (jugador == null) {
            throw new IllegalArgumentException("El jugador no puede ser null.");
        }

        return participantes.add(jugador);
    }

    public void anotar(Jugador jugador, int cantidad) {
        if (!participantes.contains(jugador)) {
            throw new IllegalArgumentException(
                "El jugador no está registrado en la partida."
            );
        }

        if (cantidad < 0) {
            throw new IllegalArgumentException(
                "La cantidad de puntos no puede ser negativa."
            );
        }

        puntos.merge(jugador, cantidad, Integer::sum);
        historial.add(jugador + " anotó " + cantidad + " puntos.");
    }

    public int puntosDe(Jugador jugador) {
        return puntos.getOrDefault(jugador, 0);
    }

    public int cuantosParticipantes() {
        return participantes.size();
    }

    public int cuantasAnotaciones() {
        return historial.size();
    }

    /**
     * Devuelve una copia inmutable del historial.
     */
    public List<String> historial() {
        return List.copyOf(historial);
    }

    /**
     * Solo se utiliza para demostrar el problema de exponer
     * directamente una colección interna.
     */
    public List<String> historialSinProteger() {
        return historial;
    }

    /**
     * Expulsa a los participantes que tienen cero puntos.
     *
     * @return cantidad de participantes expulsados
     */
    public int expulsarALosDeCero() {

        Iterator<Jugador> recorrido = participantes.iterator();
        int expulsados = 0;

        while (recorrido.hasNext()) {

            Jugador jugador = recorrido.next();

            if (puntos.getOrDefault(jugador, 0) == 0) {

                recorrido.remove();
                puntos.remove(jugador);
                expulsados++;
            }
        }

        return expulsados;
    }
}
