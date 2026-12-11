/**
 * Segunda forma: definir una tarea implementando Runnable.
 *
 * La clase describe qué se ejecutará, pero no decide
 * qué hilo será responsable de ejecutarla.
 */
public final class CargadorComoRunnable implements Runnable {

    private final String nombre;

    public CargadorComoRunnable(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public void run() {

        CargaLenta.cargar(nombre);
    }
}
