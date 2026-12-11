package ejercicios.sesion18;

import ejercicios.sesion17.Jugador;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public final class Colecciones {

    /*
     * CASO 1: HISTORIAL DE DISPAROS
     * List: conserva el orden y permite elementos repetidos.
     *
     * CASO 2: MEJORAS RECOGIDAS
     * Set: evita registrar dos veces el mismo identificador.
     *
     * CASO 3: PUNTUACIONES
     * Map: permite buscar los puntos mediante un Jugador.
     */

    private Colecciones() {
    }

    public static void main(String[] args) {

        probarPartida();
        probarIterator();
        probarExpulsion();
        probarProteccionHistorial();
    }

    private static void probarPartida() {

        System.out.println("\n=== LIST, SET Y MAP ===");

        Partida partida = new Partida();

        Jugador ana = new Jugador("Ana", 7);
        Jugador anaOtraVez = new Jugador("Ana", 7);

        System.out.println("Misma referencia: " + (ana == anaOtraVez));
        System.out.println("Mismos datos: " + ana.equals(anaOtraVez));

        System.out.println("Primer registro: " + partida.apuntar(ana));
        System.out.println("Segundo registro: " + partida.apuntar(anaOtraVez));

        partida.anotar(ana, 10);
        partida.anotar(anaOtraVez, 5);

        System.out.println("Participantes: " + partida.cuantosParticipantes());
        System.out.println("Puntos de Ana: " + partida.puntosDe(anaOtraVez));
        System.out.println("Anotaciones: " + partida.cuantasAnotaciones());

        for (String anotacion : partida.historial()) {
            System.out.println(anotacion);
        }
    }

    private static void probarIterator() {

        System.out.println("\n=== ITERATOR SOBRE LIST ===");

        List<String> objetivos = new ArrayList<>(
            List.of("A", "B", "C")
        );

        Iterator<String> recorrido = objetivos.iterator();

        while (recorrido.hasNext()) {

            String objetivo = recorrido.next();

            if (objetivo.equals("B")) {
                recorrido.remove();
            }
        }

        System.out.println("Lista después del recorrido: " + objetivos);
    }

    private static void probarExpulsion() {

        System.out.println("\n=== ITERATOR SOBRE SET ===");

        Partida partida = new Partida();

        Jugador ana = new Jugador("Ana", 7);
        Jugador luis = new Jugador("Luis", 12);
        Jugador mario = new Jugador("Mario", 20);

        partida.apuntar(ana);
        partida.apuntar(luis);
        partida.apuntar(mario);

        partida.anotar(ana, 20);
        partida.anotar(mario, 10);

        System.out.println("Antes: " + partida.cuantosParticipantes());

        int expulsados = partida.expulsarALosDeCero();

        System.out.println("Expulsados: " + expulsados);
        System.out.println("Después: " + partida.cuantosParticipantes());
    }

    private static void probarProteccionHistorial() {

        System.out.println("\n=== HISTORIAL SIN PROTECCIÓN ===");

        Partida partida1 = new Partida();
        Jugador ana = new Jugador("Ana", 7);

        partida1.apuntar(ana);
        partida1.anotar(ana, 10);

        partida1.historialSinProteger().clear();

        System.out.println(
            "Anotaciones después de clear(): "
            + partida1.cuantasAnotaciones()
        );

        System.out.println("\n=== HISTORIAL PROTEGIDO ===");

        Partida partida2 = new Partida();

        partida2.apuntar(ana);
        partida2.anotar(ana, 10);

        List<String> copia = partida2.historial();

        try {
            copia.clear();
        } catch (UnsupportedOperationException e) {
            System.out.println("No se puede modificar la copia.");
        }

        System.out.println(
            "Anotaciones después del intento: "
            + partida2.cuantasAnotaciones()
        );
    }
}
