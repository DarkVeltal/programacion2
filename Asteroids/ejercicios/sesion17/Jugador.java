package ejercicios.sesion17;

import java.util.Objects;

/**
 * Un jugador identificado por su nombre y número de camiseta.
 */
public final class Jugador {

    private final String nombre;
    private final int numero;

    public Jugador(String nombre, int numero) {

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                "El nombre del jugador no puede estar vacío."
            );
        }

        this.nombre = nombre;
        this.numero = numero;
    }

    /*
     * Decisión de igualdad:
     * dos jugadores son iguales cuando coinciden su nombre
     * y su número de camiseta.
     *
     * Ambos campos son final, por lo que no cambian después
     * de construir el objeto.
     */
    @Override
    public boolean equals(Object otro) {

        if (this == otro) {
            return true;
        }

        if (!(otro instanceof Jugador)) {
            return false;
        }

        Jugador ese = (Jugador) otro;

        return numero == ese.numero
            && nombre.equals(ese.nombre);
    }

    /*
     * TODO 4: implementar hashCode().
     * No lo agregues todavía: primero observaremos el problema.
     */

    @Override
    public int hashCode() {
    return Objects.hash(nombre, numero);
    }
    @Override
    public String toString() {
        return nombre + " (#" + numero + ")";
    }
}
