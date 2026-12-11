/**
 * Una tarea que tarda para observar el comportamiento de los hilos.
 *
 * Simula la carga de un recurso, nivel o pantalla.
 */
public final class CargaLenta {

    public static final int DURACION_MS = 600;

    private CargaLenta() {
    }

    /**
     * Simula una carga bloqueante.
     *
     * @param quien descripción de quien solicita la carga
     */
    public static void cargar(String quien) {

        System.out.println(
                "[" + quien + "] empieza la carga en el hilo "
                        + Thread.currentThread().getName()
        );

        dormir(DURACION_MS);

        System.out.println(
                "[" + quien + "] carga terminada"
        );
    }

    /**
     * Suspende temporalmente el hilo que realiza la llamada.
     *
     * @param milisegundos tiempo de suspensión
     */
    public static void dormir(long milisegundos) {

        try {
            Thread.sleep(milisegundos);

        } catch (InterruptedException interrupcion) {

            // Conservamos la señal de interrupción para que
            // el resto del programa pueda detectarla.
            Thread.currentThread().interrupt();
        }
    }
}
