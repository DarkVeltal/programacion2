import java.io.Serializable;

/**
 * Una puntuación, VERSIÓN 1: la que existía cuando se guardó el archivo.
 *
 * <p>Declara serialVersionUID. Eso es lo recomendable, y el bloque 3 enseña que no basta.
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

    public Puntuacion(String jugador, int puntos) {
        if (jugador == null || jugador.isBlank()) {
            throw new IllegalArgumentException("El jugador no puede estar vacío.");
        }
        if (puntos < 0) {
            throw new IllegalArgumentException("Los puntos no pueden ser negativos: " + puntos + ".");
        }
        System.out.println("      >> el CONSTRUCTOR se ha ejecutado");
        this.jugador = jugador;
        this.puntos = puntos;
    }

    public String jugador() {
        return jugador;
    }

    public int puntos() {
        return puntos;
    }

    @Override
    public String toString() {
        return "Puntuacion[" + jugador + ", " + puntos + "]";
    }
}