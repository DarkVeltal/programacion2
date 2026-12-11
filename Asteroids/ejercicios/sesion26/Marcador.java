package ejercicios.sesion26;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Compara cuatro estrategias para incrementar un contador compartido.
 *
 * Las operaciones sin protección y con volatile no son atómicas.
 * synchronized y AtomicInteger sí evitan la pérdida de incrementos.
 */
public final class Marcador {

    // Estrategia 1: sin protección.
    private int puntosSinProteger;

    // Estrategia 2: visibilidad volatile, pero sin atomicidad.
    private volatile int puntosVolatile;

    // Estrategia 3: bloque synchronized con cerrojo propio.
    private final Object cerrojo = new Object();
    private int puntosSynchronized;

    // Estrategia 4: contador atómico.
    private final AtomicInteger puntosAtomicos =
            new AtomicInteger(0);

    public void sumarSinProteger() {
        puntosSinProteger = puntosSinProteger + 1;
    }

    public int leerSinProteger() {
        return puntosSinProteger;
    }

    public void sumarConVolatile() {
        puntosVolatile = puntosVolatile + 1;
    }

    public int leerConVolatile() {
        return puntosVolatile;
    }

    public void sumarConSynchronized() {

        synchronized (cerrojo) {
            puntosSynchronized = puntosSynchronized + 1;
        }
    }

    /**
     * La lectura también usa el mismo cerrojo.
     */
    public int leerConSynchronized() {

        synchronized (cerrojo) {
            return puntosSynchronized;
        }
    }

    public void sumarAtomico() {
        puntosAtomicos.incrementAndGet();
    }

    public int leerAtomico() {
        return puntosAtomicos.get();
    }
}