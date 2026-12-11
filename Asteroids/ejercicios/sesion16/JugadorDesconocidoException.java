package ejercicios.sesion16;

/**
 * Excepción que indica que se consultó un jugador
 * que no está registrado en el marcador.
 */
public final class JugadorDesconocidoException
        extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String jugador;

    public JugadorDesconocidoException(String jugador) {

        super(
            "El marcador no conoce al jugador '" + jugador + "'."
        );

        this.jugador = jugador;
    }

    /**
     * Devuelve el nombre del jugador desconocido.
     */
    public String jugador() {
        return jugador;
    }
}
