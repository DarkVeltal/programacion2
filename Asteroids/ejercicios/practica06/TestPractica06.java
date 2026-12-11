package ejercicios.practica06;

import java.util.List;

import juego.RegistroPuntuacion;
import juego.TablaRanking;

/**
 * Prueba integrada de la Práctica 06.
 *
 * Ejecuta los cinco pasos originales y añade el Paso 6:
 * comparador de eficiencia y búsqueda binaria por callsign.
 */
public final class TestPractica06 {

    private TestPractica06() {
    }

    public static void main(String[] args) {

        // Ejecuta los cinco pasos originales.
        InitTestPractica06.main(args);

        // Nuevo Paso 6.
        ejecutarPaso6();

        System.out.println();
        System.out.println("==================================");
        System.out.println("PRÁCTICA 06: 6/6 PASOS EN VERDE");
        System.out.println("==================================");
    }

    /**
     * Comprueba el ordenamiento por eficiencia y la búsqueda binaria.
     */
    private static void ejecutarPaso6() {

        System.out.println();
        System.out.println("PASO 6: Ranking por eficiencia y búsqueda binaria");

        TablaRanking ranking = new TablaRanking();

        // El mayor puntaje total no debe ser el más eficiente.
        ranking.registrar(
                new RegistroPuntuacion("AAA-01", 900, 30)
        );

        ranking.registrar(
                new RegistroPuntuacion("BBB-02", 400, 4)
        );

        ranking.registrar(
                new RegistroPuntuacion("CCC-03", 700, 20)
        );

        // Guardamos el ranking original para comprobar que no se modifica.
        List<RegistroPuntuacion> rankingOriginal =
                List.copyOf(ranking.top(10));

        // 1. Comprobar el ordenamiento por eficiencia.
        List<RegistroPuntuacion> eficientes =
                ranking.topOrdenadoPor(
                        RegistroPuntuacion.POR_EFICIENCIA,
                        2
                );

        exigir(
                eficientes.size() == 2,
                "El top por eficiencia debe contener dos registros."
        );

        exigir(
                eficientes.get(0).callsign().equals("BBB-02"),
                "El primer registro debe ser BBB-02."
        );

        exigir(
                eficientes.get(0).puntosPorAsteroide() == 100.0,
                "La eficiencia del primer registro debe ser 100.0."
        );

        // 2. Comprobar que top(10) conserva su orden original.
        List<RegistroPuntuacion> rankingDespues =
                ranking.top(10);

        exigir(
                rankingOriginal.equals(rankingDespues),
                "El ordenamiento por eficiencia no debe modificar "
                        + "el ranking original."
        );

        // 3. Buscar un callsign existente en minúsculas.
        int encontrado = ranking.buscarPorCallsign("bbb-02");

        exigir(
                encontrado >= 0,
                "La búsqueda debe encontrar BBB-02 aunque se "
                        + "reciba en minúsculas."
        );

        // 4. Buscar un callsign inexistente.
        int inexistente = ranking.buscarPorCallsign("ZZZ-99");

        exigir(
                inexistente < 0,
                "La búsqueda debe devolver un índice negativo "
                        + "para un callsign inexistente."
        );

        // 5. Comprobar el límite no positivo.
        exigir(
                ranking.topOrdenadoPor(
                        RegistroPuntuacion.POR_EFICIENCIA,
                        0
                ).isEmpty(),
                "Un límite de cero debe devolver una lista vacía."
        );

        System.out.println(
                "[VERDE] Paso 6: eficiencia y búsqueda binaria."
        );

        System.out.println(
                "  Más eficiente: BBB-02 (100.0 puntos/asteroide)"
        );

        System.out.println(
                "  Callsign BBB-02 encontrado en índice: " + encontrado
        );

        System.out.println(
                "  Callsign ZZZ-99 correctamente no encontrado."
        );
    }

    private static void exigir(boolean condicion, String mensaje) {

        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }
}
