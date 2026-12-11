package ejercicios.sesion12;

/** La nave y su arma, utilizada para estudiar composición. */
public final class Nave {

    private static final int CADENCIA_POR_DEFECTO = 12;

    // Composición: la nave crea y conserva su propia arma.
    private Arma arma;
    private int disparosRealizados;

    public Nave() {
        this.arma = new Arma(CADENCIA_POR_DEFECTO);
        this.disparosRealizados = 0;
    }

    /** Reto: la nave crea una nueva arma y sustituye la anterior. */
    public void mejorarArma(int cadencia) {
        this.arma = new Arma(cadencia);
    }

    public void avanzarPaso() {
        arma.enfriar();
    }

    public boolean disparar() {
        if (!arma.intentarDisparar()) {
            return false;
        }
        disparosRealizados++;
        return true;
    }

    public int disparosRealizados() {
        return disparosRealizados;
    }

    public int cadenciaActual() {
        return arma.cadencia();
    }
}
