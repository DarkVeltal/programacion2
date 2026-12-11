package juego;

import java.util.Locale;
import java.util.Objects;

/**
 * Identidad lógica de un piloto determinada exclusivamente por su callsign.
 */
public final class Piloto {

    private final String callsign;
    private final String nombre;

    public Piloto(String callsign, String nombre) {

        if (callsign == null || callsign.isBlank()) {
            throw new IllegalArgumentException(
                    "El callsign no puede estar vacío.");
        }

        this.callsign = callsign.trim().toUpperCase(Locale.ROOT);
        this.nombre = Objects.requireNonNullElse(nombre, "").trim();
    }

    /** Constructor de conveniencia sin nombre. */
    public Piloto(String callsign) {
        this(callsign, "");
    }

    public String callsign() {
        return callsign;
    }

    public String nombre() {
        return nombre;
    }

    @Override
    public boolean equals(Object objeto) {

        if (this == objeto) {
            return true;
        }

        if (!(objeto instanceof Piloto otro)) {
            return false;
        }

        return callsign.equals(otro.callsign);
    }

    @Override
    public int hashCode() {
        return Objects.hash(callsign);
    }

    @Override
    public String toString() {
        return callsign + " (" + nombre + ")";
    }
}