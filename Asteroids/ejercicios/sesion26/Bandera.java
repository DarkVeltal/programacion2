package ejercicios.sesion26;

/**
 * Compara la visibilidad de una bandera normal y una volatile.
 *
 * La bandera normal no garantiza que un hilo observe las escrituras
 * realizadas por otro hilo.
 *
 * La bandera volatile sí garantiza visibilidad entre hilos,
 * pero no convierte operaciones compuestas en operaciones atómicas.
 */
public final class Bandera {

    private boolean banderaSinVolatile;

    private volatile boolean banderaConVolatile;

    public void avisarSinVolatile() {
        banderaSinVolatile = true;
    }

    public boolean leerSinVolatile() {
        return banderaSinVolatile;
    }

    public void avisarConVolatile() {
        banderaConVolatile = true;
    }

    public boolean leerConVolatile() {
        return banderaConVolatile;
    }
}
