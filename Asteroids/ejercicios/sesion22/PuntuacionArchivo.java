package ejercicios.sesion22;

public record PuntuacionArchivo(String jugador, int puntos) {

    public PuntuacionArchivo {
        if (jugador == null || jugador.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre del jugador no puede estar vacío."
            );
        }

        if (jugador.contains("|")
                || jugador.contains("=")
                || jugador.contains("\n")
                || jugador.contains("\r")) {

            throw new IllegalArgumentException(
                    "El nombre contiene caracteres reservados."
            );
        }

        if (puntos < 0) {
            throw new IllegalArgumentException(
                    "Los puntos no pueden ser negativos."
            );
        }
    }
}