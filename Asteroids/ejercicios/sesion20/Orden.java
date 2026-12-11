package ejercicios.sesion20;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public final class Orden {

    private static final double NAVE_X = 400.0;
    private static final double NAVE_Y = 300.0;

    private Orden() {
    }

    public static void main(String[] args) {

        /*
         * RESPUESTAS DE LA SESIÓN 19
         *
         * a) Criterio: ordenar las puntuaciones de mayor a menor.
         *    Si hay empate, ordenar alfabéticamente por nombre.
         *
         * b) Para una tabla de ranking, los puntos descendentes son
         *    el criterio principal. Otros órdenes, como el alfabético,
         *    dependen de cómo queramos presentar los datos.
         *
         * c) El orden principal vive en Puntuacion mediante Comparable.
         *    Los demás criterios viven fuera, como Comparator,
         *    y se administran desde Ranking.
         */

        // =========================================================
        // BLOQUE 1: ORDEN NATURAL
        // =========================================================

        System.out.println("=== ORDEN NATURAL ===");

        Ranking ranking = new Ranking();

        List<Puntuacion> datos = List.of(
                new Puntuacion("Ana", 50),
                new Puntuacion("Luis", 90),
                new Puntuacion("Bea", 30),
                new Puntuacion("Caro", 20),
                new Puntuacion("Diana", 30)
        );

        for (Puntuacion puntuacion : datos) {
            ranking.anotar(puntuacion);
        }

        System.out.println("Por orden natural: " + ranking.ordenadas());


        // =========================================================
        // BLOQUE 2: COMPARATOR
        // =========================================================

        System.out.println("\n=== CRITERIOS EXTERNOS ===");

        System.out.println(
                "Por nombre: " + ranking.ordenadasPor(Ranking.POR_NOMBRE)
        );

        System.out.println(
                "Por puntos ascendentes: "
                        + ranking.ordenadasPor(Ranking.POR_PUNTOS_ASCENDENTE)
        );

        /*
         * Llamar a ordenadasPor no cambia la lista interna.
         * El orden natural sigue siendo el mismo.
         */
        System.out.println(
                "De nuevo por orden natural: " + ranking.ordenadas()
        );


        // =========================================================
        // BLOQUE 3: LAS TRES FORMAS DE ESCRIBIR UN COMPARATOR
        // =========================================================

        System.out.println("\n=== TRES FORMAS DE COMPARAR POR NOMBRE ===");

        // a) Clase anónima
        Comparator<Puntuacion> comparadorAnonimo =
                new Comparator<Puntuacion>() {
                    @Override
                    public int compare(Puntuacion una, Puntuacion otra) {
                        return una.jugador().compareTo(otra.jugador());
                    }
                };

        List<Puntuacion> conClaseAnonima = new ArrayList<>(datos);
        conClaseAnonima.sort(comparadorAnonimo);

        // b) Lambda
        Comparator<Puntuacion> comparadorLambda =
                (una, otra) -> una.jugador().compareTo(otra.jugador());

        List<Puntuacion> conLambda = new ArrayList<>(datos);
        conLambda.sort(comparadorLambda);

        // c) Comparator.comparing y referencia a método
        Comparator<Puntuacion> comparadorComparing =
                Comparator.comparing(Puntuacion::jugador);

        List<Puntuacion> conComparing = new ArrayList<>(datos);
        conComparing.sort(comparadorComparing);

        System.out.println("Clase anónima: " + conClaseAnonima);
        System.out.println("Lambda:        " + conLambda);
        System.out.println("Comparing:     " + conComparing);

        System.out.println(
                "¿Las tres listas son iguales? "
                        + (conClaseAnonima.equals(conLambda)
                        && conLambda.equals(conComparing))
        );


        // =========================================================
        // BLOQUE 4: COMPARATOR CON INFORMACIÓN EXTERNA
        // =========================================================

        System.out.println("\n=== ENEMIGOS POR CERCANÍA A LA NAVE ===");

        List<Enemigo> enemigos = new ArrayList<>(List.of(
                new Enemigo("Alfa", 400.0, 400.0, 100),
                new Enemigo("Beta", 450.0, 300.0, 80),
                new Enemigo("Gamma", 550.0, 300.0, 60),
                new Enemigo("Delta", 400.0, 310.0, 50)
        ));

        Comparator<Enemigo> POR_CERCANIA =
                Comparator.comparingDouble(
                        (Enemigo enemigo) ->
                                enemigo.distanciaA(NAVE_X, NAVE_Y)
                ).thenComparing(Enemigo::nombre);

        enemigos.sort(POR_CERCANIA);

        for (Enemigo enemigo : enemigos) {
            System.out.printf(
                    "%s: distancia = %.2f%n",
                    enemigo.nombre(),
                    enemigo.distanciaA(NAVE_X, NAVE_Y)
            );
        }

        System.out.println(
                "El criterio depende de la posición de la nave; "
                        + "por eso debe llegar desde fuera."
        );


        // =========================================================
        // BLOQUE 5: COMPARETO INCOHERENTE CON EQUALS
        // =========================================================

        System.out.println("\n=== TREESET Y COMPARETO ===");

        /*
         * PREDICCIÓN ANTES DE EJECUTAR:
         *
         * TreeSet<PuntuacionSoloPuntos> tendrá tamaño 1.
         * TreeSet<Puntuacion> tendrá tamaño 2.
         *
         * Anota esta predicción en puntosmd/orden.md antes de ejecutar.
         */

        Set<PuntuacionSoloPuntos> conjuntoIncorrecto = new TreeSet<>();

        conjuntoIncorrecto.add(new PuntuacionSoloPuntos("Ana", 30));
        conjuntoIncorrecto.add(new PuntuacionSoloPuntos("Bea", 30));

        Set<Puntuacion> conjuntoCorrecto = new TreeSet<>();

        conjuntoCorrecto.add(new Puntuacion("Ana", 30));
        conjuntoCorrecto.add(new Puntuacion("Bea", 30));

        System.out.println(
                "Con compareTo incorrecto: "
                        + conjuntoIncorrecto
                        + " | tamaño = "
                        + conjuntoIncorrecto.size()
        );

        System.out.println(
                "Con compareTo correcto:   "
                        + conjuntoCorrecto
                        + " | tamaño = "
                        + conjuntoCorrecto.size()
        );


        // =========================================================
        // BLOQUE 6: BÚSQUEDA BINARIA
        // =========================================================

        System.out.println("\n=== BÚSQUEDA EN LISTA ORDENADA ===");

        Puntuacion buscada = new Puntuacion("Bea", 30);
        int posicion = ranking.posicionDe(buscada);

        System.out.println("Elemento buscado: " + buscada);
        System.out.println("Posición encontrada: " + posicion);


        // =========================================================
        // BLOQUE 7: BÚSQUEDA BINARIA EN LISTA DESORDENADA
        // =========================================================

        System.out.println("\n=== BÚSQUEDA EN LISTA DESORDENADA ===");

        List<Puntuacion> sinOrdenar = new ArrayList<>(List.of(
                new Puntuacion("Ana", 50),
                new Puntuacion("Luis", 90),
                new Puntuacion("Bea", 30),
                new Puntuacion("Caro", 20)
        ));

        List<Puntuacion> elementosProbados = List.of(
                new Puntuacion("Ana", 50),
                new Puntuacion("Luis", 90),
                new Puntuacion("Bea", 30),
                new Puntuacion("Caro", 20)
        );

        System.out.println("Lista sin ordenar: " + sinOrdenar);

        for (Puntuacion elemento : elementosProbados) {
            int posicionLineal = sinOrdenar.indexOf(elemento);
            int posicionBinaria = Collections.binarySearch(sinOrdenar, elemento);

            System.out.printf(
                    "%-5s indexOf=%d binarySearch=%d%n",
                    elemento.jugador(),
                    posicionLineal,
                    posicionBinaria
            );
        }


        // =========================================================
        // BLOQUE 8: REMOVEIF
        // =========================================================

        System.out.println("\n=== REMOVEIF ===");

        System.out.println("Antes: " + ranking.ordenadas());
        System.out.println("Cantidad inicial: " + ranking.cuantas());

        ranking.descartarPorDebajoDe(30);

        System.out.println("Después: " + ranking.ordenadas());
        System.out.println("Cantidad final: " + ranking.cuantas());
    }
}