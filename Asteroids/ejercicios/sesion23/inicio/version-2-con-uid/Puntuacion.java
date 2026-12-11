import java.io.Serializable;

/**
 * Una puntuación, VERSIÓN 2 CON el mismo serialVersionUID que la 1.
 *
 * <p>Es lo que hace todo el mundo al ver el InvalidClassException: declarar el mismo número y
 * seguir. El archivo viejo vuelve a leerse... y el bloque 3 enseña a qué precio.
 *
 * <p>Fíjate en que el constructor EXIGE que la fecha no sea null.
 *
 * <p>Las tres variantes de esta clase tienen el <strong>mismo nombre a propósito</strong>: la
 * serialización identifica la clase por su nombre, así que para simular «la clase cambió» hacen
 * falta archivos con el mismo nombre en directorios distintos.
 *
 * <p>Las tres se entregan COMPLETAS: montarlas no es el ejercicio, y el print del constructor
 * tiene que estar para que el TODO 4 se pueda ver.
 */
public class Puntuacion implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String jugador;
    private final int puntos;
    private final String fecha;

    public Puntuacion(String jugador, int puntos, String fecha) {
        if (jugador == null || jugador.isBlank()) {
            throw new IllegalArgumentException("El jugador no puede estar vacío.");
        }
        if (puntos < 0) {
            throw new IllegalArgumentException("Los puntos no pueden ser negativos: " + puntos + ".");
        }
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha no puede ser null.");
        }
        System.out.println("      >> el CONSTRUCTOR se ha ejecutado");
        this.jugador = jugador;
        this.puntos = puntos;
        this.fecha = fecha;
    }

    public String jugador() {
        return jugador;
    }

    public int puntos() {
        return puntos;
    }

    public String fecha() {
        return fecha;
    }

    @Override
    public String toString() {
        return "Puntuacion[" + jugador + ", " + puntos + ", fecha=" + fecha + "]";
    }
}