package ejercicios.practica05;

import juego.RegistroPuntuacion;
import juego.RepositorioRankingArchivo;
import juego.TablaRanking;
import juego.entidades.Asteroide;
import juego.entidades.TamanoAsteroide;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Verificador TDD de la Práctica 5.
 *
 * Comprueba Comparable, Comparator, búsqueda binaria,
 * persistencia CSV y oleadas progresivas.
 */
public final class InitTestPractica05 {

    @FunctionalInterface
    private interface PasoConExcepcion {
        void ejecutar() throws Exception;
    }

    private InitTestPractica05() {
    }

    public static void main(String[] args) {

        System.out.println(
                "=== Tablero INIT-TEST - Práctica 5 ===");

        int verdes = 0;
        int total = 7;

        TablaRanking ranking = new TablaRanking();

        ranking.registrar(
                new RegistroPuntuacion("ZED-09", 450, 8));

        ranking.registrar(
                new RegistroPuntuacion("ANA-01", 920, 15));

        ranking.registrar(
                new RegistroPuntuacion("BET-02", 450, 10));

        // =====================================================
        // PASO 1: Comparable y puntuación diferencial.
        // =====================================================

        if (ejecutarPaso(
                "Paso 1: RegistroPuntuacion.compareTo y TablaRanking.top(n)",
                () -> {

                    exigir(
                            TamanoAsteroide.GRANDE.puntos() == 20,
                            "Un asteroide grande debe valer 20 puntos.");

                    exigir(
                            TamanoAsteroide.MEDIANO.puntos() == 50,
                            "Un asteroide mediano debe valer 50 puntos.");

                    exigir(
                            TamanoAsteroide.PEQUENO.puntos() == 100,
                            "Un asteroide pequeño debe valer 100 puntos.");

                    List<RegistroPuntuacion> top =
                            ranking.top(3);

                    exigir(
                            top.size() == 3,
                            "El ranking debe contener 3 registros.");

                    exigir(
                            top.get(0).callsign().equals("ANA-01"),
                            "ANA-01 debe ocupar el primer puesto.");

                    exigir(
                            top.get(1).callsign().equals("BET-02"),
                            "BET-02 debe desempatar antes que ZED-09.");

                    exigir(
                            top.get(2).callsign().equals("ZED-09"),
                            "ZED-09 debe ocupar el tercer puesto.");
                })) {

            verdes++;
        }

        // =====================================================
        // PASO 2: Comparator POR_CALLSIGN.
        // =====================================================

        if (ejecutarPaso(
                "Paso 2: TablaRanking.ordenadosPor con Comparator",
                () -> {

                    List<RegistroPuntuacion> porCallsign =
                            ranking.ordenadosPor(
                                    RegistroPuntuacion.POR_CALLSIGN);

                    exigir(
                            porCallsign.size() == 3,
                            "Deben existir tres registros.");

                    exigir(
                            porCallsign.get(0).callsign().equals("ANA-01"),
                            "ANA-01 debe ser el primero.");

                    exigir(
                            porCallsign.get(1).callsign().equals("BET-02"),
                            "BET-02 debe ser el segundo.");

                    exigir(
                            porCallsign.get(2).callsign().equals("ZED-09"),
                            "ZED-09 debe ser el tercero.");
                })) {

            verdes++;
        }

        // =====================================================
        // PASO 3: Comparator alternativo sin mutar top().
        // =====================================================

        if (ejecutarPaso(
                "Paso 3: Comparator POR_ASTEROIDES_DESTRUIDOS sin alterar top()",
                () -> {

                    TablaRanking tabla2 = new TablaRanking();

                    tabla2.registrar(
                            new RegistroPuntuacion("ZED-09", 450, 8));

                    tabla2.registrar(
                            new RegistroPuntuacion("ANA-01", 920, 15));

                    tabla2.registrar(
                            new RegistroPuntuacion("MAX-07", 300, 25));

                    List<RegistroPuntuacion> porAsteroides =
                            tabla2.ordenadosPor(
                                    RegistroPuntuacion.POR_ASTEROIDES_DESTRUIDOS);

                    exigir(
                            porAsteroides.size() == 3,
                            "Deben existir tres registros.");

                    exigir(
                            porAsteroides.get(0).callsign().equals("MAX-07"),
                            "MAX-07 debe encabezar el ranking por asteroides.");

                    exigir(
                            porAsteroides.get(1).callsign().equals("ANA-01"),
                            "ANA-01 debe ocupar el segundo lugar.");

                    exigir(
                            porAsteroides.get(2).callsign().equals("ZED-09"),
                            "ZED-09 debe ocupar el tercer lugar.");

                    List<RegistroPuntuacion> natural =
                            tabla2.top(10);

                    exigir(
                            natural.get(0).callsign().equals("ANA-01"),
                            "El orden natural debe permanecer intacto.");

                    exigir(
                            natural.get(1).callsign().equals("ZED-09"),
                            "ZED-09 debe conservar su posición natural.");

                    exigir(
                            natural.get(2).callsign().equals("MAX-07"),
                            "MAX-07 debe conservar el último puesto natural.");

                    exigir(
                            tabla2.top(0).isEmpty(),
                            "top(0) debe devolver una lista vacía.");
                })) {

            verdes++;
        }

        // =====================================================
        // PASO 4: Búsqueda binaria.
        // =====================================================

        if (ejecutarPaso(
                "Paso 4: Búsqueda binaria con TablaRanking.buscarPorPuntos",
                () -> {

                    int indice =
                            ranking.buscarPorPuntos(450);

                    exigir(
                            indice >= 0,
                            "Debe encontrarse la puntuación 450.");

                    List<RegistroPuntuacion> ordenados =
                            ranking.ordenadosPor(
                                    (a, b) -> Integer.compare(
                                            b.puntos(),
                                            a.puntos()));

                    exigir(
                            ordenados.get(indice).puntos() == 450,
                            "El índice devuelto debe apuntar a 450 puntos.");

                    int inexistente =
                            ranking.buscarPorPuntos(9999);

                    exigir(
                            inexistente < 0,
                            "Una puntuación inexistente debe devolver un índice negativo.");
                })) {

            verdes++;
        }

        // =====================================================
        // PASO 5: Escritura y lectura CSV.
        // =====================================================

        if (ejecutarPaso(
                "Paso 5: RepositorioRankingArchivo.guardar y cargar",
                () -> {

                    Path directorio =
                            Files.createTempDirectory("asteroids-ranking-");

                    Path archivo =
                            directorio.resolve("records.csv");

                    try {

                        RepositorioRankingArchivo repositorio =
                                new RepositorioRankingArchivo();

                        // El archivo todavía no existe.
                        TablaRanking vacio =
                                repositorio.cargar(archivo);

                        exigir(
                                vacio.top(1).isEmpty(),
                                "Un archivo inexistente debe producir un ranking vacío.");

                        TablaRanking original = new TablaRanking();

                        original.registrar(
                                new RegistroPuntuacion("MAV-01", 1250, 22));

                        original.registrar(
                                new RegistroPuntuacion("ICE-02", 840, 14));

                        original.registrar(
                                new RegistroPuntuacion("SOL-03", 600, 9));

                        repositorio.guardar(
                                archivo,
                                original);

                        exigir(
                                Files.exists(archivo),
                                "El archivo CSV debe haberse creado.");

                        TablaRanking cargado =
                                repositorio.cargar(archivo);

                        List<RegistroPuntuacion> lista =
                                cargado.top(10);

                        exigir(
                                lista.size() == 3,
                                "Deben recuperarse los tres registros.");

                        exigir(
                                lista.get(0).callsign().equals("MAV-01"),
                                "MAV-01 debe encabezar el ranking recuperado.");

                        exigir(
                                lista.get(0).puntos() == 1250,
                                "MAV-01 debe conservar los 1250 puntos.");

                        exigir(
                                repositorio.lineasInvalidasOmitidas() == 0,
                                "No debe haber líneas inválidas.");
                    } finally {

                        Files.deleteIfExists(archivo);
                        Files.deleteIfExists(directorio);
                    }
                })) {

            verdes++;
        }

        // =====================================================
        // PASO 6: Tolerancia a líneas CSV corruptas.
        // =====================================================

        if (ejecutarPaso(
                "Paso 6: Tolerancia a líneas CSV corruptas",
                () -> {

                    Path archivo =
                            Files.createTempFile(
                                    "asteroids-ranking-corrupt-",
                                    ".csv");

                    try {

                        String contenido =
                                "CORRUPT,LINE\n"
                                + "BAD,NaN,2\n"
                                + ",10,2\n"
                                + "OK-01,500,8\n";

                        Files.writeString(
                                archivo,
                                contenido,
                                StandardCharsets.UTF_8);

                        RepositorioRankingArchivo repositorio =
                                new RepositorioRankingArchivo();

                        TablaRanking cargado =
                                repositorio.cargar(archivo);

                        exigir(
                                repositorio.lineasInvalidasOmitidas() == 3,
                                "Deben omitirse exactamente tres líneas inválidas. Obtenido: "
                                        + repositorio.lineasInvalidasOmitidas());

                        exigir(
                                cargado.top(10).size() == 1,
                                "Debe conservarse el único registro válido.");

                        exigir(
                                cargado.top(1).get(0).callsign().equals("OK-01"),
                                "El registro válido debe ser OK-01.");

                    } finally {

                        Files.deleteIfExists(archivo);
                    }
                })) {

            verdes++;
        }

        // =====================================================
        // PASO 7: Oleadas progresivas.
        // =====================================================

        if (ejecutarPaso(
                "Paso 7: Oleada progresiva cuando no quedan asteroides",
                () -> {

                    List<Asteroide> campo =
                            new ArrayList<>(
                                    Asteroide.crearOleada(1, null));

                    exigir(
                            campo.size() == 3,
                            "La primera oleada debe contener 3 asteroides.");

                    int sinCambios =
                            Asteroide.avanzarOleadaSiVacia(
                                    1,
                                    campo,
                                    null);

                    exigir(
                            sinCambios == 1 && campo.size() == 3,
                            "No debe avanzar mientras existan asteroides.");

                    campo.clear();

                    int oleada2 =
                            Asteroide.avanzarOleadaSiVacia(
                                    1,
                                    campo,
                                    null);

                    exigir(
                            oleada2 == 2,
                            "Debe avanzar a la oleada 2.");

                    exigir(
                            campo.size() == 4,
                            "La oleada 2 debe tener 4 asteroides.");

                    exigir(
                            campo.get(0).tamano() == TamanoAsteroide.GRANDE,
                            "Los asteroides nuevos deben ser GRANDES.");

                    campo.clear();

                    int oleada3 =
                            Asteroide.avanzarOleadaSiVacia(
                                    oleada2,
                                    campo,
                                    null);

                    exigir(
                            oleada3 == 3,
                            "Debe avanzar a la oleada 3.");

                    exigir(
                            campo.size() == 5,
                            "La oleada 3 debe tener 5 asteroides.");

                    for (Asteroide asteroide : campo) {
                        exigir(
                                asteroide.tamano() == TamanoAsteroide.GRANDE,
                                "Todos los asteroides de la oleada deben ser GRANDES.");
                    }
                })) {

            verdes++;
        }

        // =====================================================
        // RESUMEN.
        // =====================================================

        System.out.println("----------------------------------------");

        System.out.println(
                "Resumen TDD: " + verdes + "/" + total
                        + " pasos en VERDE.");

        if (verdes == total) {

            System.out.println(
                    "PASS: Práctica 5 verificada.");

        } else {

            System.out.println(
                    "Siguiente acción: resuelve el primer paso marcado en [ROJO].");

            System.exit(1);
        }
    }

    private static boolean ejecutarPaso(
            String titulo,
            PasoConExcepcion prueba) {

        try {

            prueba.ejecutar();

            System.out.println("[VERDE] " + titulo);

            return true;

        } catch (Throwable fallo) {

            System.out.println("[ROJO]  " + titulo);

            System.out.println(
                    "        -> " + fallo.getMessage());

            return false;
        }
    }

    private static void exigir(
            boolean condicion,
            String mensaje) {

        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }
}