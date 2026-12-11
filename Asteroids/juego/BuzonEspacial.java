package juego;

import java.util.ArrayList;
import java.util.List;

import juego.entidades.PowerUp;

/**
 * Monitor sincronizado que comunica el hilo productor
 * con el hilo principal del videojuego.
 */
public final class BuzonEspacial {

    private final List<PowerUp> pendientes =
            new ArrayList<>();

    private int totalDepositados;

    /**
     * Deposita un nuevo PowerUp.
     *
     * El monitor garantiza que solo un hilo pueda modificar
     * la lista y el contador simultáneamente.
     */
    public synchronized void depositar(PowerUp item) {

        if (item == null) {
            throw new IllegalArgumentException(
                    "El PowerUp no puede ser null.");
        }

        pendientes.add(item);
        totalDepositados++;
    }

    /**
     * Entrega una copia defensiva de los elementos pendientes.
     *
     * Después de copiar, vacía la lista interna.
     */
    public synchronized List<PowerUp> extraerPendientes() {

        List<PowerUp> copia =
                new ArrayList<>(pendientes);

        pendientes.clear();

        return copia;
    }

    /**
     * Devuelve el total histórico de objetos depositados.
     */
    public synchronized int totalDepositados() {
        return totalDepositados;
    }
}