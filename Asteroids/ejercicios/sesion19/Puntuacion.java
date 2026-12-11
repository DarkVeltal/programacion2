package ejercicios.sesion19;

public record Puntuacion(String jugador, int puntos)
        implements Identificable {

    @Override
    public String identificador() {
        return jugador;
    }
}
