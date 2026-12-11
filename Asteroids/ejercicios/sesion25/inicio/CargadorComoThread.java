/**
 * Primera forma: crear un hilo heredando de Thread.
 *
 * La propia clase representa el hilo y define qué ejecutará
 * cuando se invoque start().
 */
public final class CargadorComoThread extends Thread {

    private final String nombre;

    public CargadorComoThread(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public void run() {

        CargaLenta.cargar(nombre);
    }
}
