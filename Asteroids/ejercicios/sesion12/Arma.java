package ejercicios.sesion12;

/** El arma de una nave. */
public final class Arma {

    private final int cadencia;
    private int pasosRestantes;

    /**
     * @param cadencia pasos entre dos disparos, positiva
     * @throws IllegalArgumentException si la cadencia no es positiva
     */
    public Arma(int cadencia) {
        if (cadencia <= 0) {
            throw new IllegalArgumentException(
                "La cadencia debe ser positiva: " + cadencia
            );
        }
        this.cadencia = cadencia;
        this.pasosRestantes = 0;
    }

    /** Avanza un paso de enfriamiento. */
    public void enfriar() {
        if (pasosRestantes > 0) {
            pasosRestantes--;
        }
    }

    /** @return true si pudo disparar; false si todavía está enfriándose */
    public boolean intentarDisparar() {
        if (pasosRestantes > 0) {
            return false;
        }
        pasosRestantes = cadencia;
        return true;
    }

    public int cadencia() {
        return cadencia;
    }
}
