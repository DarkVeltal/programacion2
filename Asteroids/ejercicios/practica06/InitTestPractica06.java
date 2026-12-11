package ejercicios.practica06;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import juego.BuzonEspacial;
import juego.FormateadorMarcador;
import juego.GeneradorPowerUps;
import juego.RegistroPuntuacion;
import juego.ValidadorPiloto;

import juego.entidades.CajaAmetralladora;
import juego.entidades.EstrellaVida;
import juego.entidades.PowerUp;

/**
 * Verificador TDD de la Práctica 6.
 *
 * Comprueba expresiones regulares, Locale, comunicación concurrente
 * y parada cooperativa del productor de PowerUps.
 */
public final class InitTestPractica06 {

    @FunctionalInterface
    private interface PasoConExcepcion {
        void ejecutar() throws Exception;
    }

    private InitTestPractica06() {
    }

    public static void main(String[] args) {

        System.out.println(
                "=== Tablero INIT-TEST - Práctica 6 ===");

        int verdes = 0;
        int total = 5;

        // =====================================================
        // PASO 1: Validación de callsign.
        // =====================================================

        if (ejecutarPaso(
                "Paso 1: ValidadorPiloto.esCallsignValido",
                () -> {

                    exigir(
                            ValidadorPiloto.esCallsignValido("FOX-07"),
                            "FOX-07 debe ser válido.");

                    exigir(
                            ValidadorPiloto.esCallsignValido("HAL-99"),
                            "HAL-99 debe ser válido.");

                    exigir(
                            ValidadorPiloto.esCallsignValido("ACE-01"),
                            "ACE-01 debe ser válido.");

                    exigir(
                            !ValidadorPiloto.esCallsignValido("fox-07"),
                            "No deben aceptarse minúsculas.");

                    exigir(
                            !ValidadorPiloto.esCallsignValido("FO-07"),
                            "El callsign debe tener tres letras.");

                    exigir(
                            !ValidadorPiloto.esCallsignValido("FOXX-07"),
                            "No deben aceptarse cuatro letras.");

                    exigir(
                            !ValidadorPiloto.esCallsignValido("FOX-7"),
                            "Deben existir exactamente dos dígitos.");

                    exigir(
                            !ValidadorPiloto.esCallsignValido("FOX-07;DROP"),
                            "No debe aceptarse texto adicional.");

                    exigir(
                            !ValidadorPiloto.esCallsignValido(""),
                            "La cadena vacía no debe ser válida.");

                    exigir(
                            !ValidadorPiloto.esCallsignValido(null),
                            "Null no debe ser válido.");
                })) {

            verdes++;
        }

        // =====================================================
        // PASO 2: Grupos de captura.
        // =====================================================

        if (ejecutarPaso(
                "Paso 2: ValidadorPiloto.parsearLineaSegura con grupos de captura",
                () -> {

                    RegistroPuntuacion registro =
                            ValidadorPiloto.parsearLineaSegura(
                                    "HAL-99 ; 12500 ; 42");

                    exigir(
                            registro != null,
                            "El resultado no debe ser null.");

                    exigir(
                            registro.callsign().equals("HAL-99"),
                            "El callsign extraído debe ser HAL-99.");

                    exigir(
                            registro.puntos() == 12500,
                            "Los puntos extraídos deben ser 12500.");

                    exigir(
                            registro.asteroidesDestruidos() == 42,
                            "Los asteroides extraídos deben ser 42.");

                    exigirIllegalArgument(
                            () -> ValidadorPiloto.parsearLineaSegura(
                                    "HAL-99 ; abc ; 42"),
                            "Debe rechazarse un campo numérico inválido.");

                    exigirIllegalArgument(
                            () -> ValidadorPiloto.parsearLineaSegura(
                                    "fox-07 ; 100 ; 5"),
                            "Debe rechazarse un callsign inválido.");

                    exigirIllegalArgument(
                            () -> ValidadorPiloto.parsearLineaSegura(null),
                            "Debe rechazarse una línea null.");
                })) {

            verdes++;
        }

        // =====================================================
        // PASO 3: Formato dependiente de Locale.
        // =====================================================

        if (ejecutarPaso(
                "Paso 3: FormateadorMarcador.formatearResumen con Locale",
                () -> {

                    String us =
                            FormateadorMarcador.formatearResumen(
                                    Locale.US,
                                    "HAL-99",
                                    12500,
                                    87.5);

                    exigir(
                            us.contains("HAL-99"),
                            "Debe contener el callsign.");

                    exigir(
                            us.contains("12,500"),
                            "Locale.US debe utilizar coma como separador de miles.");

                    exigir(
                            us.contains("87.5%"),
                            "Locale.US debe utilizar punto decimal.");

                    String alemania =
                            FormateadorMarcador.formatearResumen(
                                    Locale.GERMANY,
                                    "HAL-99",
                                    12500,
                                    87.5);

                    exigir(
                            alemania.contains("12.500"),
                            "Locale.GERMANY debe utilizar punto como separador de miles.");

                    exigir(
                            alemania.contains("87,5%"),
                            "Locale.GERMANY debe utilizar coma decimal.");

                    String predeterminado =
                            FormateadorMarcador.formatearResumen(
                                    null,
                                    "HAL-99",
                                    12500,
                                    87.5);

                    exigir(
                            predeterminado.equals(us),
                            "Un Locale null debe utilizar Locale.US.");
                })) {

            verdes++;
        }

        // =====================================================
        // PASO 4: Buzón con cuatro productores concurrentes.
        // =====================================================

        if (ejecutarPaso(
                "Paso 4: BuzonEspacial con 1000 elementos y cuatro hilos",
                () -> {

                    BuzonEspacial buzon =
                            new BuzonEspacial();

                    final int cantidadHilos = 4;
                    final int elementosPorHilo = 250;

                    List<Thread> productores =
                            new ArrayList<>();

                    for (int h = 0; h < cantidadHilos; h++) {

                        final int identificador = h;

                        Thread productor = new Thread(() -> {

                            for (int i = 0;
                                    i < elementosPorHilo;
                                    i++) {

                                PowerUp nuevo;

                                if ((i + identificador) % 2 == 0) {

                                    nuevo = new EstrellaVida(
                                            200.0,
                                            200.0,
                                            null);

                                } else {

                                    nuevo = new CajaAmetralladora(
                                            300.0,
                                            300.0,
                                            null);
                                }

                                buzon.depositar(nuevo);
                            }

                        }, "productor-" + h);

                        productores.add(productor);

                        productor.start();
                    }

                    // Esperar a que terminen los cuatro productores.
                    for (Thread productor : productores) {
                        productor.join();
                    }

                    List<PowerUp> extraidos =
                            buzon.extraerPendientes();

                    int esperados =
                            cantidadHilos * elementosPorHilo;

                    exigir(
                            buzon.totalDepositados() == esperados,
                            "El total de depósitos debe ser 1000. Obtenido: "
                                    + buzon.totalDepositados());

                    exigir(
                            extraidos.size() == esperados,
                            "Deben extraerse 1000 objetos. Obtenido: "
                                    + extraidos.size());

                    exigir(
                            buzon.extraerPendientes().isEmpty(),
                            "Una segunda extracción debe devolver una lista vacía.");

                    // Un depósito nulo debe rechazarse.
                    exigirIllegalArgument(
                            () -> buzon.depositar(null),
                            "El buzón debe rechazar elementos null.");
                })) {

            verdes++;
        }

        // =====================================================
        // PASO 5: Productor periódico y parada cooperativa.
        // =====================================================

        if (ejecutarPaso(
                "Paso 5: GeneradorPowerUps Runnable y parada cooperativa",
                () -> {

                    BuzonEspacial buzon =
                            new BuzonEspacial();

                    GeneradorPowerUps generador =
                            new GeneradorPowerUps(
                                    buzon,
                                    null,
                                    null,
                                    10L);

                    Thread hilo =
                            new Thread(
                                    generador,
                                    "generador-test");

                    hilo.setDaemon(true);

                    hilo.start();

                    /*
                     * Esperar hasta que se generen al menos
                     * dos objetos o transcurran dos segundos.
                     *
                     * Así evitamos depender exclusivamente
                     * de un Thread.sleep fijo.
                     */
                    long limite =
                            System.nanoTime()
                            + 2_000_000_000L;

                    while (buzon.totalDepositados() < 2
                            && System.nanoTime() < limite) {

                        Thread.sleep(5L);
                    }

                    // Solicitar la parada cooperativa.
                    generador.detener();

                    hilo.join(1000L);

                    List<PowerUp> generados =
                            buzon.extraerPendientes();

                    exigir(
                            !hilo.isAlive(),
                            "El hilo generador debe terminar después de detenerlo.");

                    exigir(
                            buzon.totalDepositados() >= 2,
                            "El generador debía depositar al menos dos elementos.");

                    exigir(
                            generados.size() >= 2,
                            "Deben existir al menos dos PowerUps generados.");

                    // El productor debe alternar los tipos.
                    exigir(
                            generados.get(0) instanceof EstrellaVida,
                            "El primer elemento debe ser EstrellaVida.");

                    exigir(
                            generados.get(1) instanceof CajaAmetralladora,
                            "El segundo elemento debe ser CajaAmetralladora.");

                    exigir(
                            generados.size()
                                    == buzon.totalDepositados(),
                            "Todos los elementos depositados deben poder extraerse.");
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
                    "PASS: Práctica 6 verificada.");

        } else {

            System.out.println(
                    "Siguiente acción: resuelve el primer paso marcado en [ROJO].");

            System.exit(1);
        }
    }

    /**
     * Ejecuta una prueba aislada.
     */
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

    /**
     * Verifica que una operación arroje IllegalArgumentException.
     */
    private static void exigirIllegalArgument(
            Runnable operacion,
            String mensaje) {

        try {

            operacion.run();

        } catch (IllegalArgumentException esperado) {

            return;
        }

        throw new AssertionError(mensaje);
    }
}