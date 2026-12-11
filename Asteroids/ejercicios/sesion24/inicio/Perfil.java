/**
 * Perfil de un jugador.
 *
 * El nombre debe contener entre 3 y 16 caracteres.
 * Debe comenzar y terminar con una letra o dígito.
 * Los guiones bajos solo pueden aparecer en posiciones intermedias.
 *
 * @param nombre nombre del jugador
 * @param puntos puntuación del jugador
 */
public record Perfil(String nombre, int puntos) {

    public Perfil {

        if (nombre == null
                || !ReglasDeNombre.aceptaEntero(
                        ReglasDeNombre.COMPLETA,
                        nombre
                )) {

            throw new IllegalArgumentException(
                    "El nombre debe tener entre 3 y 16 caracteres, "
                            + "contener letras o dígitos y utilizar "
                            + "guiones bajos únicamente en posiciones intermedias."
            );
        }
    }
}