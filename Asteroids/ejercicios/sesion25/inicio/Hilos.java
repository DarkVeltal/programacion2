import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Sesión 25: hilos, Runnable y estados.
 *
 * Respuestas modelo de la tarea de la sesión 24:
 *
 * 1. El bucle principal actualiza y dibuja la partida mientras
 *    un worker carga los recursos de la siguiente pantalla.
 *
 * 2. Si la carga tarda cinco segundos y ocurre en el hilo principal,
 *    no se dibujan fotogramas ni se procesa la entrada durante ese
 *    tiempo. La partida parece congelada.
 *
 * 3. Ambos podrían acceder a World y a su colección de entidades.
 *    Si el worker modifica esa colección mientras el hilo principal
 *    la recorre, podría producirse una ConcurrentModificationException
 *    o un estado inconsistente.
 */
public final class Hilos {

    private static final int DURACION_FOTOGRAMA_MS = 20;

    private Hilos() {
    }

    public static void main(String[] args) throws InterruptedException {

        demostrarCongelamiento();

        demostrarFormasDeCrearHilos();

        demostrarEstados();

        demostrarModificacionConcurrente();

        demostrarIntercalado();
    }

    /**
     * BLOQUE 1:
     *
     * Compara una carga ejecutada en el hilo principal
     * con una carga ejecutada en un hilo independiente.
     */
    private static void demostrarCongelamiento()
            throws InterruptedException {

        System.out.println();
        System.out.println("====================================");
        System.out.println("1. EL JUEGO QUE SE CONGELA");
        System.out.println("====================================");

        System.out.println(
                "Predicción: 0 fotogramas en el mismo hilo "
                        + "y aproximadamente 30 en otro."
        );

        /*
         * Primero simulamos cinco fotogramas antes de la carga.
         * El contador solamente aumenta cuando el bucle principal
         * consigue ejecutar un fotograma.
         */
        int[] contador = {0};

        ejecutarFotogramas(5, contador);

        int fotogramasAntes = contador[0];

        /*
         * La carga se ejecuta directamente en el hilo principal.
         *
         * Mientras esta llamada no termine, el código que actualiza
         * el contador de fotogramas no puede ejecutarse.
         */
        CargaLenta.cargar("Carga en el mismo hilo");

        int fotogramasAlTerminarCarga = contador[0];

        int fotogramasDurante =
                fotogramasAlTerminarCarga - fotogramasAntes;

        // El bucle principal vuelve a funcionar.
        ejecutarFotogramas(5, contador);

        int fotogramasDespues =
                contador[0] - fotogramasAlTerminarCarga;

        System.out.println();
        System.out.println("Carga en el mismo hilo:");
        System.out.println("Fotogramas antes: " + fotogramasAntes);
        System.out.println("Durante la carga: " + fotogramasDurante);
        System.out.println("Después de la carga: " + fotogramasDespues);

        /*
         * Ahora la misma carga ocurre en otro hilo.
         *
         * El hilo principal puede seguir ejecutando el bucle
         * mientras el worker espera.
         */
        Thread trabajador = new Thread(
                () -> CargaLenta.cargar("Carga en otro hilo"),
                "worker-carga"
        );

        trabajador.start();

        int fotogramasEnSegundoPlano = 0;

        while (trabajador.isAlive()) {

            Thread.sleep(DURACION_FOTOGRAMA_MS);

            if (trabajador.isAlive()) {
                fotogramasEnSegundoPlano++;
            }
        }

        trabajador.join();

        System.out.println();
        System.out.println("Carga en otro hilo:");
        System.out.println(
                "Fotogramas durante la carga: "
                        + fotogramasEnSegundoPlano
        );

        System.out.println(
                "El hilo principal pudo seguir ejecutando su bucle."
        );
    }

    /**
     * Simula fotogramas mediante pausas de 20 ms.
     *
     * El contador solo pertenece al hilo que ejecuta el bucle.
     */
    private static void ejecutarFotogramas(
            int cantidad,
            int[] contador) throws InterruptedException {

        for (int i = 0; i < cantidad; i++) {

            Thread.sleep(DURACION_FOTOGRAMA_MS);

            contador[0]++;
        }
    }

    /**
     * BLOQUE 2:
     *
     * Demuestra la herencia de Thread, la implementación de Runnable
     * y la diferencia entre start() y run().
     */
    private static void demostrarFormasDeCrearHilos()
            throws InterruptedException {

        System.out.println();
        System.out.println("====================================");
        System.out.println("2. LAS DOS FORMAS DE CREAR HILOS");
        System.out.println("====================================");

        // Primera forma: la clase ya es un Thread.
        System.out.println();
        System.out.println("A) Heredando de Thread");

        CargadorComoThread cargadorThread =
                new CargadorComoThread("Cargador mediante herencia");

        cargadorThread.start();

        cargadorThread.join();

        // Segunda forma: crear una tarea y entregársela a un Thread.
        System.out.println();
        System.out.println("B) Implementando Runnable");

        CargadorComoRunnable tarea =
                new CargadorComoRunnable("Cargador mediante Runnable");

        Thread hiloRunnable = new Thread(
                tarea,
                "hilo-runnable"
        );

        hiloRunnable.start();

        hiloRunnable.join();

        /*
         * Demostración adicional:
         *
         * llamar run() directamente NO inicia un hilo nuevo.
         */
        System.out.println();
        System.out.println("C) Llamando run() directamente");

        Thread objetoThread = new Thread(
                new CargadorComoRunnable("Ejecución directa de run"),
                "hilo-que-no-se-inicia"
        );

        System.out.println(
                "Estado del objeto antes de run(): "
                        + objetoThread.getState()
        );

        objetoThread.run();

        System.out.println(
                "Estado del objeto después de run(): "
                        + objetoThread.getState()
        );

        System.out.println(
                "run() se ejecutó en el hilo que realizó la llamada, "
                        + "no inició el objeto Thread."
        );
    }

    /**
     * BLOQUE 3:
     *
     * Muestra los tres estados que podemos provocar y afirmar,
     * y después realiza un muestreo de estados observados.
     */
    private static void demostrarEstados()
            throws InterruptedException {

        System.out.println();
        System.out.println("====================================");
        System.out.println("3. ESTADOS DE UN HILO");
        System.out.println("====================================");

        Thread trabajador = new Thread(
                () -> CargaLenta.dormir(300),
                "hilo-estados"
        );

        // Antes de start(): NEW.
        System.out.println(
                "Antes de start(): " + trabajador.getState()
        );

        trabajador.start();

        // Esperamos hasta que el worker esté durmiendo.
        esperarEstado(
                trabajador,
                Thread.State.TIMED_WAITING
        );

        System.out.println(
                "Mientras duerme: " + trabajador.getState()
        );

        // join() espera a que termine.
        trabajador.join();

        System.out.println(
                "Después de join(): " + trabajador.getState()
        );

        /*
         * Muestreo de estados.
         *
         * Se utiliza un Set porque queremos almacenar los estados
         * diferentes que logramos observar, no reconstruir una
         * secuencia cronológica.
         */
        System.out.println();
        System.out.println("=== ESTADOS OBSERVADOS ===");

        Set<Thread.State> vistos =
                EnumSet.noneOf(Thread.State.class);

        Thread observador = new Thread(
                () -> {

                    for (int i = 0; i < 8; i++) {
                        CargaLenta.dormir(35);
                    }
                },
                "hilo-observado"
        );

        observador.start();

        while (observador.isAlive()) {

            Thread.State estado = observador.getState();

            if (estado != Thread.State.TERMINATED) {
                vistos.add(estado);
            }

            Thread.yield();
        }

        observador.join();

        System.out.println(
                "Conjunto de estados observados: " + vistos
        );

        System.out.println(
                "Estado final: " + observador.getState()
        );
    }

    /**
     * Espera hasta que un hilo alcance un estado determinado.
     *
     * @param hilo hilo que se observa
     * @param esperado estado que esperamos observar
     */
    private static void esperarEstado(
            Thread hilo,
            Thread.State esperado) throws InterruptedException {

        long limite = System.nanoTime() + 2_000_000_000L;

        while (hilo.isAlive()
                && hilo.getState() != esperado
                && System.nanoTime() < limite) {

            Thread.sleep(1);
        }

        if (hilo.getState() != esperado) {

            throw new IllegalStateException(
                    "No se pudo observar el estado " + esperado
            );
        }
    }

    /**
     * BLOQUE 4:
     *
     * El hilo principal recorre una lista mientras otro hilo la modifica.
     * La modificación se coordina para que podamos observar
     * de manera reproducible la ConcurrentModificationException.
     */
    private static void demostrarModificacionConcurrente()
            throws InterruptedException {

        System.out.println();
        System.out.println("====================================");
        System.out.println("4. MODIFICACIÓN CONCURRENTE");
        System.out.println("====================================");

        List<Integer> elementos = new ArrayList<>();

        // Lista suficientemente grande para realizar el recorrido.
        for (int i = 0; i < 300_000; i++) {
            elementos.add(i);
        }

        /*
         * El iterador se crea antes de que el otro hilo modifique
         * la colección. Conserva el estado de modificación que
         * tenía la lista al comenzar el recorrido.
         */
        Iterator<Integer> iterador = elementos.iterator();

        AtomicBoolean permitirPrimeraModificacion =
                new AtomicBoolean(false);

        AtomicBoolean modificacionConfirmada =
                new AtomicBoolean(false);

        AtomicBoolean seguirAgregando =
                new AtomicBoolean(true);

        Thread intruso = new Thread(
                () -> {

                    /*
                     * Espera hasta que el hilo principal haya
                     * comenzado a recorrer la colección.
                     */
                    while (!permitirPrimeraModificacion.get()) {
                        Thread.yield();
                    }

                    // Primera modificación confirmada.
                    elementos.add(-1);

                    modificacionConfirmada.set(true);

                    int valor = -2;

                    // Sigue agregando sin dormir.
                    while (seguirAgregando.get()) {
                        elementos.add(valor--);
                    }
                },
                "intruso-lista"
        );

        intruso.start();

        int visitados = 0;

        try {

            while (iterador.hasNext()) {

                iterador.next();

                visitados++;

                if (visitados == 100) {

                    /*
                     * El hilo principal ya empezó su recorrido.
                     * Ahora permite que el otro hilo modifique la lista.
                     */
                    permitirPrimeraModificacion.set(true);

                    /*
                     * Espera a que la primera modificación esté confirmada.
                     * Después continúa el recorrido con el iterador original.
                     */
                    while (!modificacionConfirmada.get()) {
                        Thread.yield();
                    }
                }
            }

            System.out.println(
                    "El recorrido terminó sin detectar modificaciones."
            );

        } catch (ConcurrentModificationException e) {

            System.out.println(
                    "Se detectó ConcurrentModificationException."
            );

            System.out.println(
                    "Elementos recorridos antes del fallo: " + visitados
            );

            System.out.println(
                    "La lista fue modificada desde otro hilo."
            );

        } finally {

            // Detenemos al intruso mediante un AtomicBoolean.
            seguirAgregando.set(false);

            // Evitamos que quede esperando si ocurrió otro fallo.
            permitirPrimeraModificacion.set(true);

            intruso.join();
        }
    }

    /**
     * BLOQUE 5:
     *
     * Dos hilos agregan caracteres a un StringBuffer compartido.
     * Se repite tres veces dentro de la misma ejecución.
     */
    private static void demostrarIntercalado()
            throws InterruptedException {

        System.out.println();
        System.out.println("====================================");
        System.out.println("5. RESULTADO IMPREDECIBLE");
        System.out.println("====================================");

        for (int intento = 1; intento <= 3; intento++) {

            StringBuffer compartido = new StringBuffer();

            Thread hiloA = new Thread(
                    () -> {

                        for (int i = 0; i < 12; i++) {
                            compartido.append('A');
                        }
                    },
                    "escritor-A"
            );

            Thread hiloB = new Thread(
                    () -> {

                        for (int i = 0; i < 12; i++) {
                            compartido.append('B');
                        }
                    },
                    "escritor-B"
            );

            hiloA.start();
            hiloB.start();

            hiloA.join();
            hiloB.join();

            System.out.println(
                    "Ejecución " + intento + ": " + compartido
            );

            System.out.println(
                    "Longitud: " + compartido.length()
            );
        }

        System.out.println();
        System.out.println(
                "Cada ejecución contiene 12 A y 12 B, "
                        + "pero el orden puede cambiar."
        );
    }
}
