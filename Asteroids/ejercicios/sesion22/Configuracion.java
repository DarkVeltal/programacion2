package ejercicios.sesion22;

public record Configuracion(
        String jugador,
        int volumen,
        boolean pantallaCompleta
) {

    public static final Configuracion POR_DEFECTO =
            new Configuracion("invitado", 5, false);

    public Configuracion {
        if (jugador == null || jugador.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre del jugador no puede estar vacío."
            );
        }

        if (volumen < 0 || volumen > 10) {
            throw new IllegalArgumentException(
                    "El volumen debe estar entre 0 y 10, y era "
                            + volumen + "."
            );
        }
    }
}