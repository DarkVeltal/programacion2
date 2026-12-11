package ejercicios.sesion26;

import java.lang.management.ManagementFactory;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntSupplier;

/**
 * Sesión 26: condiciones de carrera y sincronización.
 *
 * Predicción original de la sesión 25:
 * 430,000 incrementos.
 *
 * Resultado teórico correcto:
 * 400,000 incrementos.
 *
 * Mi predicción se conserva sin modificar para compararla
 * con los resultados experimentales.
 *
 * Descomposición de puntos = puntos + 1:
 *
 * 1. Leer el valor actual de puntos.
 * 2. Sumar 1 al valor leído.
 * 3. Escribir el resultado de vuelta en puntos.
 *
 * TODO: completar las observaciones después de ejecutar.
 */
public final class Carreras {

    private static final int SUMAS_POR_HILO = 200_000;

    private static final int RESULTADO_ESPERADO =
            SUMAS_POR_HILO * 2;

    private Carreras() {
    }

    public static void main(String[] args) {

        boolean modoInterpretado = seEjecutaConXint();

        int intentos = modoInterpretado ? 50 : 5;

        System.out.println("=== Sesión 26: Condiciones de carrera ===");

        if (modoInterpretado) {
            System.out.println("Modo: -Xint (interpretación)");
        } else {
            System.out.println("Modo: ejecución normal de la JVM");
        }

        System.out.println(
                "Cada hilo realiza " + SUMAS_POR_HILO
                        + " incrementos.");

        System.out.println(
                "Resultado esperado: " + RESULTADO_ESPERADO);

        System.out.println();

        ejecutarCarrera(intentos);

        System.out.println();
        mostrarTablaEstrategias();

        System.out.println();
        probarVisibilidadSinVolatile();

        System.out.println();
        probarVisibilidadConVolatile();

        System.out.println();
        demostrarBlocked();

        System.out.println();
        System.out.println("Fin de los experimentos.");
    }

    /**
     * Comprueba si la JVM fue iniciada con -Xint.
     */
    private static boolean seEjecutaConXint() {

        return ManagementFactory
                .getRuntimeMXBean()
                .getInputArguments()
                .contains("-Xint");
    }

    /**
     * Reproduce la condición de carrera con dos hilos.
     */
    private static void ejecutarCarrera(int intentos) {

        System.out.println("--- Carrera sin protección ---");

        int exactos = 0;

        for (int intento = 1; intento <= intentos; intento++) {

            Marcador marcador = new Marcador();

            ejecutarDosHilos(() -> {

                for (int i = 0; i < SUMAS_POR_HILO; i++) {
                    marcador.sumarSinProteger();
                }
            });

            int resultado = marcador.leerSinProteger();

            int perdidas = RESULTADO_ESPERADO - resultado;

            boolean correcto = resultado == RESULTADO_ESPERADO;

            if (correcto) {
                exactos++;
            }

            System.out.printf(
                    Locale.ROOT,
                    "Intento %2d: %,d (se perdieron %,d)%s%n",
                    intento,
                    resultado,
                    perdidas,
                    correcto ? " [EXACTO]" : "");
        }

        System.out.println(
                "Intentos exactos: " + exactos + "/" + intentos);

        System.out.println(
                "Un intento exacto no demuestra que la carrera esté corregida.");
    }

    /**
     * Ejecuta la comparación entre las cinco estrategias.
     */
    private static void mostrarTablaEstrategias() {

        System.out.println("--- Tabla de estrategias ---");

        System.out.println(
                "Estrategia                  Resultado    Correcto    ms       Operaciones compartidas");

        Marcador sinProteger = new Marcador();

        Resultado r1 = medir(
                "Sin proteger",
                sinProteger::sumarSinProteger,
                sinProteger::leerSinProteger,
                RESULTADO_ESPERADO);

        Marcador conVolatile = new Marcador();

        Resultado r2 = medir(
                "volatile",
                conVolatile::sumarConVolatile,
                conVolatile::leerConVolatile,
                RESULTADO_ESPERADO);

        Marcador conSynchronized = new Marcador();

        Resultado r3 = medir(
                "synchronized",
                conSynchronized::sumarConSynchronized,
                conSynchronized::leerConSynchronized,
                RESULTADO_ESPERADO);

        Marcador atomico = new Marcador();

        Resultado r4 = medir(
                "AtomicInteger",
                atomico::sumarAtomico,
                atomico::leerAtomico,
                RESULTADO_ESPERADO);

        Resultado r5 = medirEstrategiaLocal();

        imprimirResultado(r1);
        imprimirResultado(r2);
        imprimirResultado(r3);
        imprimirResultado(r4);
        imprimirResultado(r5);
    }

    /**
     * Ejecuta una estrategia compartida y mide su tiempo.
     */
    private static Resultado medir(
            String nombre,
            Runnable incremento,
            IntSupplier lectura,
            int operacionesCompartidas) {

        long inicio = System.nanoTime();

        ejecutarDosHilos(() -> {

            for (int i = 0; i < SUMAS_POR_HILO; i++) {
                incremento.run();
            }
        });

        long fin = System.nanoTime();

        int resultado = lectura.getAsInt();

        return new Resultado(
                nombre,
                resultado,
                resultado == RESULTADO_ESPERADO,
                (fin - inicio) / 1_000_000.0,
                operacionesCompartidas);
    }

    /**
     * Quinta estrategia:
     *
     * Cada hilo realiza sus incrementos en una variable local.
     * Solo al terminar añade el resultado a la variable compartida.
     */
    private static Resultado medirEstrategiaLocal() {

        AtomicInteger total = new AtomicInteger(0);

        long inicio = System.nanoTime();

        ejecutarDosHilos(() -> {

            int mio = 0;

            for (int i = 0; i < SUMAS_POR_HILO; i++) {
                mio = mio + 1;
            }

            // Una única operación compartida por hilo.
            total.addAndGet(mio);
        });

        long fin = System.nanoTime();

        int resultado = total.get();

        return new Resultado(
                "Cada hilo la suya",
                resultado,
                resultado == RESULTADO_ESPERADO,
                (fin - inicio) / 1_000_000.0,
                2);
    }

    private static void imprimirResultado(Resultado resultado) {

        System.out.printf(
                Locale.ROOT,
                "%-27s %,12d %-10s %8.3f ms %,12d%n",
                resultado.nombre(),
                resultado.valor(),
                resultado.correcto() ? "SÍ" : "NO",
                resultado.milisegundos(),
                resultado.operacionesCompartidas());
    }

    /**
     * Inicia dos hilos que ejecutan la misma tarea.
     */
    private static void ejecutarDosHilos(Runnable tarea) {

        Thread hiloA = new Thread(tarea, "Hilo-A");
        Thread hiloB = new Thread(tarea, "Hilo-B");

        hiloA.start();
        hiloB.start();

        unir(hiloA);
        unir(hiloB);
    }

    private static void unir(Thread hilo) {

        try {

            hilo.join();

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "El hilo principal fue interrumpido.",
                    e);
        }
    }

    /**
     * Prueba una bandera sin volatile.
     *
     * El hilo lector es demonio para evitar que una lectura
     * obsoleta pueda impedir que finalice el programa.
     */
    private static void probarVisibilidadSinVolatile() {

        System.out.println("--- Bandera sin volatile ---");

        Bandera bandera = new Bandera();

        CountDownLatch lectorIniciado =
                new CountDownLatch(1);

        Thread lector = new Thread(() -> {

            lectorIniciado.countDown();

            while (!bandera.leerSinVolatile()) {
                // Espera activa intencional para reproducir el ejemplo.
            }

        }, "Lector-sin-volatile");

        lector.setDaemon(true);

        lector.start();

        esperar(lectorIniciado);

        dormir(300);

        bandera.avisarSinVolatile();

        unirConTiempo(lector, 2000);

        System.out.println(
                "¿El lector sigue girando tras el aviso? "
                        + lector.isAlive());
    }

    /**
     * Prueba una bandera volatile.
     */
    private static void probarVisibilidadConVolatile() {

        System.out.println("--- Bandera con volatile ---");

        Bandera bandera = new Bandera();

        CountDownLatch lectorIniciado =
                new CountDownLatch(1);

        Thread lector = new Thread(() -> {

            lectorIniciado.countDown();

            while (!bandera.leerConVolatile()) {
                // Espera activa intencional para observar volatile.
            }

        }, "Lector-volatile");

        lector.setDaemon(true);

        lector.start();

        esperar(lectorIniciado);

        dormir(300);

        bandera.avisarConVolatile();

        unirConTiempo(lector, 2000);

        System.out.println(
                "¿El lector sigue girando tras el aviso? "
                        + lector.isAlive());
    }

    /**
     * Espera como máximo el tiempo indicado.
     */
    private static void unirConTiempo(
            Thread hilo,
            long milisegundos) {

        try {

            hilo.join(milisegundos);

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "El hilo principal fue interrumpido.",
                    e);
        }
    }

    /**
     * Demuestra el estado BLOCKED.
     *
     * Un hilo tiene un cerrojo y duerme dentro del bloque.
     * El segundo intenta adquirir el mismo cerrojo.
     */
    private static void demostrarBlocked() {

        System.out.println("--- Estado BLOCKED ---");

        Object cerrojo = new Object();

        CountDownLatch cerrojoAdquirido =
                new CountDownLatch(1);

        CountDownLatch segundoIniciado =
                new CountDownLatch(1);

        Thread propietario = new Thread(() -> {

            synchronized (cerrojo) {

                cerrojoAdquirido.countDown();

                dormir(1500);
            }

        }, "Propietario-del-cerrojo");

        Thread esperando = new Thread(() -> {

            segundoIniciado.countDown();

            synchronized (cerrojo) {
                // Entra cuando el propietario libera el cerrojo.
            }

        }, "Hilo-esperando");

        propietario.start();

        esperar(cerrojoAdquirido);

        esperando.start();

        esperar(segundoIniciado);

        esperarEstado(
                esperando,
                Thread.State.BLOCKED,
                2000);

        System.out.println(
                "Estado del hilo propietario: "
                        + propietario.getState());

        System.out.println(
                "Estado del hilo que espera: "
                        + esperando.getState());

        unir(propietario);
        unir(esperando);
    }

    /**
     * Espera hasta observar un estado de hilo o alcanzar el tiempo límite.
     */
    private static void esperarEstado(
            Thread hilo,
            Thread.State estadoEsperado,
            long tiempoMaximoMs) {

        long limite =
                System.currentTimeMillis() + tiempoMaximoMs;

        while (hilo.getState() != estadoEsperado
                && System.currentTimeMillis() < limite) {

            Thread.yield();
        }
    }

    private static void esperar(CountDownLatch latch) {

        try {

            latch.await();

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "El hilo principal fue interrumpido.",
                    e);
        }
    }

    private static void dormir(long milisegundos) {

        try {

            Thread.sleep(milisegundos);

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
        }
    }

    private record Resultado(
            String nombre,
            int valor,
            boolean correcto,
            double milisegundos,
            int operacionesCompartidas) {
    }
}