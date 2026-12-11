package ejercicios.sesion16;

/**
 * Simula un registro que necesita cerrarse al terminar su uso.
 */
public final class RegistroDePartida implements AutoCloseable {

    private final String nombre;

    public RegistroDePartida(String nombre) {

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException(
                "El nombre del registro no puede estar vacío."
            );
        }

        this.nombre = nombre;

        System.out.println("Registro abierto: " + nombre);
    }

    /**
     * Simula el registro de un evento.
     */
    public void anotar(String evento) {

        if (evento == null || evento.isBlank()) {
            throw new IllegalArgumentException(
                "El evento no puede estar vacío."
            );
        }

        System.out.println("Evento: " + evento);
    }

    /**
     * Se ejecuta automáticamente al salir del try.
     */
    @Override
    public void close() {

        System.out.println("Registro cerrado: " + nombre);
    }
}
