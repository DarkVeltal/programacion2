package ejercicios.sesion17;

import java.util.Objects;

/**
 * Jugador cuyo nombre puede cambiar.
 *
 * Se utiliza para demostrar el problema de modificar
 * un campo utilizado por equals() y hashCode().
 */
public final class JugadorMutable {

    private String nombre;
    private final int numero;

    public JugadorMutable(String nombre, int numero) {

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                "El nombre no puede estar vacío."
            );
        }

        this.nombre = nombre;
        this.numero = numero;
    }

    public void cambiarNombre(String nuevoNombre) {

        if (nuevoNombre == null || nuevoNombre.isBlank()) {
            throw new IllegalArgumentException(
                "El nombre no puede estar vacío."
            );
        }

        this.nombre = nuevoNombre;
    }

    @Override
    public boolean equals(Object otro) {

        if (this == otro) {
            return true;
        }

        if (!(otro instanceof JugadorMutable)) {
            return false;
        }

        JugadorMutable ese = (JugadorMutable) otro;

        return numero == ese.numero
            && nombre.equals(ese.nombre);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nombre, numero);
    }

    @Override
    public String toString() {
        return nombre + " (#" + numero + ")";
    }
}
