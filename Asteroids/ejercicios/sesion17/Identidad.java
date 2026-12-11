package ejercicios.sesion17;

import java.util.HashSet;
import java.util.Set;

/**
 * Comprueba identidad, igualdad y códigos hash.
 */
public final class Identidad {

    private Identidad() {
    }

    private static void compararReferencias() {

        System.out.println("\n===== == Y EQUALS =====");

        Jugador ana1 = new Jugador("Ana", 7);
        Jugador ana2 = new Jugador("Ana", 7);

        System.out.println("Misma referencia: " + (ana1 == ana2));
        System.out.println("Mismos datos: " + ana1.equals(ana2));
    }

    private static void comprobarInteger() {

        System.out.println("\n===== CACHE DE INTEGER =====");

        Integer cien1 = 100;
        Integer cien2 = 100;

        Integer mil1 = 1000;
        Integer mil2 = 1000;

        System.out.println("100 con ==: " + (cien1 == cien2));
        System.out.println("100 con equals: " + cien1.equals(cien2));

        System.out.println("1000 con ==: " + (mil1 == mil2));
        System.out.println("1000 con equals: " + mil1.equals(mil2));
    }

    private static void comprobarHashCode() {

        System.out.println("\n===== EQUALS Y HASHCODE =====");

        Jugador guardado = new Jugador("Ana", 7);
        Jugador buscado = new Jugador("Ana", 7);

        Set<Jugador> conjunto = new HashSet<>();

        conjunto.add(guardado);

        System.out.println(
            "equals: " + guardado.equals(buscado)
        );

        System.out.println(
            "Hash guardado: " + guardado.hashCode()
        );

        System.out.println(
            "Hash buscado: " + buscado.hashCode()
        );

        System.out.println(
            "contains: " + conjunto.contains(buscado)
        );

        System.out.println(
            "Tamaño del conjunto: " + conjunto.size()
        );
    }

    private static void comprobarMutabilidad() {

        System.out.println("\n===== JUGADOR MUTABLE =====");

        JugadorMutable jugador =
            new JugadorMutable("Ana", 7);

        Set<JugadorMutable> conjunto = new HashSet<>();

        conjunto.add(jugador);

        System.out.println(
            "Antes de cambiar el nombre: "
            + conjunto.contains(jugador)
        );

        jugador.cambiarNombre("Bea");

        System.out.println(
            "Después de cambiar el nombre: "
            + conjunto.contains(jugador)
        );

        System.out.println(
            "Intento de eliminación: "
            + conjunto.remove(jugador)
        );

        System.out.println(
            "Tamaño final: " + conjunto.size()
        );
    }

    private static void comprobarRecord() {

        System.out.println("\n===== RECORD =====");

        Puntuacion p1 = new Puntuacion("Ana", 100);
        Puntuacion p2 = new Puntuacion("Ana", 100);

        Set<Puntuacion> puntuaciones = new HashSet<>();

        puntuaciones.add(p1);
        puntuaciones.add(p2);

        System.out.println(
            "Misma referencia: " + (p1 == p2)
        );

        System.out.println(
            "Mismos valores: " + p1.equals(p2)
        );

        System.out.println(
            "Hash iguales: "
            + (p1.hashCode() == p2.hashCode())
        );

        System.out.println(
            "Tamaño del conjunto: " + puntuaciones.size()
        );
    }

    public static void main(String[] args) {

        compararReferencias();

        comprobarInteger();

        comprobarHashCode();

        comprobarMutabilidad();

        comprobarRecord();
    }
}
