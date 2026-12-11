package ejercicios.sesion19;

import java.util.Objects;

public final class Jugador implements Identificable {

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

    @Override
    public String identificador() {
        return nombre + "#" + numero;
    }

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

    @Override
    public int hashCode() {
        return Objects.hash(nombre, numero);
    }

    @Override
    public String toString() {
        return nombre + " (#" + numero + ")";
    }
}
