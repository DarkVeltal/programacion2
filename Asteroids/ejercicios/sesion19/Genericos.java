package ejercicios.sesion19;

import java.util.ArrayList;
import java.util.List;

public final class Genericos {

    private Genericos() {
    }

    /*
     * RESPUESTA DE LA SESIÓN 18:
     *
     * Deposito: almacena identificadores de asteroides.
     * World: administra objetos del juego.
     * Partida: administra participantes, puntos e historial.
     *
     * Se parecen en que administran elementos, pero no tienen
     * exactamente el mismo propósito ni las mismas operaciones.
     */

    /*
     * MÉTODO GENÉRICO:
     * El tipo se declara en el método porque la operación
     * puede recibir listas de distintos tipos identificables.
     */
    public static <T extends Identificable> List<String> etiquetar(
            List<T> elementos) {

        List<String> resultado = new ArrayList<>();

        for (T elemento : elementos) {
            resultado.add(elemento.identificador());
        }

        return List.copyOf(resultado);
    }

    public static void main(String[] args) {

        probarAlmacenDeObjetos();
        probarAlmacenGenerico();
        probarRegistro();
        probarMetodoGenerico();
        probarBorradoDeTipos();
    }

    private static void probarAlmacenDeObjetos() {

        System.out.println("\n=== ALMACEN DE OBJECT ===");

        AlmacenDeObjetos almacen = new AlmacenDeObjetos();

        almacen.guardar(new Jugador("Ana", 7));
        almacen.guardar(new Puntuacion("Luis", 30));

        try {

            Jugador jugador = (Jugador) almacen.obtener(1);

            System.out.println(jugador);

        } catch (ClassCastException e) {

            System.out.println(
                "ClassCastException: el elemento no es un Jugador."
            );
        }
    }

    private static void probarAlmacenGenerico() {

        System.out.println("\n=== ALMACEN GENERICO ===");

        Almacen<Jugador> jugadores = new Almacen<>();
        Almacen<Jugador> respaldo = new Almacen<>();

        jugadores.guardar(new Jugador("Ana", 7));
        respaldo.guardar(new Jugador("Luis", 12));

        jugadores.absorber(respaldo);

        Jugador primero = jugadores.obtener(0);

        System.out.println("Primer jugador: " + primero);
        System.out.println("Cantidad: " + jugadores.cuantos());

        /*
         * ERROR INTENCIONAL:
         * No compila porque Puntuacion no es Jugador.
         *
         * jugadores.guardar(new Puntuacion("Ana", 30));
         */

        /*
         * ERROR INTENCIONAL:
         * No compila porque Almacen<Object> no es
         * compatible con Almacen<Jugador>.
         *
         * Almacen<Object> cualquiera = jugadores;
         */

        /*
         * ERROR INTENCIONAL:
         * No compila porque absorber exige el mismo T.
         *
         * Almacen<Object> objetos = new Almacen<>();
         * jugadores.absorber(objetos);
         */
    }

    private static void probarRegistro() {

        System.out.println("\n=== REGISTRO CON LIMITE ===");

        Registro<Jugador> jugadores = new Registro<>();

        jugadores.agregar(new Jugador("Ana", 7));
        jugadores.agregar(new Jugador("Luis", 12));

        Jugador encontrado = jugadores.buscar("Ana#7");

        System.out.println("Jugador encontrado: " + encontrado);
        System.out.println("Identificadores: " + jugadores.identificadores());

        Registro<Puntuacion> puntuaciones = new Registro<>();

        puntuaciones.agregar(new Puntuacion("Ana", 30));
        puntuaciones.agregar(new Puntuacion("Luis", 20));

        Puntuacion puntuacion = puntuaciones.buscar("Ana");

        System.out.println("Puntuación encontrada: " + puntuacion);
        System.out.println(
            "Identificadores: " + puntuaciones.identificadores()
        );
    }

    private static void probarMetodoGenerico() {

        System.out.println("\n=== METODO GENERICO ===");

        List<Jugador> jugadores = List.of(
            new Jugador("Ana", 7),
            new Jugador("Luis", 12)
        );

        List<Puntuacion> puntuaciones = List.of(
            new Puntuacion("Ana", 30),
            new Puntuacion("Luis", 20)
        );

        System.out.println("Jugadores: " + etiquetar(jugadores));
        System.out.println("Puntuaciones: " + etiquetar(puntuaciones));
    }

    private static void probarBorradoDeTipos() {

        System.out.println("\n=== BORRADO DE TIPOS ===");

        Almacen<Jugador> jugadores = new Almacen<>();
        Almacen<Puntuacion> puntuaciones = new Almacen<>();

        System.out.println(jugadores.getClass());
        System.out.println(puntuaciones.getClass());

        System.out.println(
            "¿Son la misma clase? "
            + (jugadores.getClass() == puntuaciones.getClass())
        );
    }
}
