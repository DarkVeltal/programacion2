package juego;

import java.util.Objects;
import juego.entidades.Asteroide;

/**
 * Operaciones matemáticas reutilizables para el movimiento en dos dimensiones
 * y la resolución de choques elásticos entre asteroides.
 */
public final class FisicaEspacial {

    private static final double DISTANCIA_MINIMA = 1e-6;

    private FisicaEspacial() {
    }

    public static double normalizarAngulo(double anguloGrados) {
        if (!Double.isFinite(anguloGrados)) {
            throw new IllegalArgumentException(
                    "El ángulo debe ser finito.");
        }

        double resultado = anguloGrados % 360.0;
        return resultado < 0.0 ? resultado + 360.0 : resultado;
    }

    /** Limita la magnitud del vector sin alterar su dirección. */
    public static double[] limitarMagnitud(
            double vx,
            double vy,
            double maxRapidez) {

        validarFinito(vx);
        validarFinito(vy);

        if (!Double.isFinite(maxRapidez) || maxRapidez < 0.0) {
            throw new IllegalArgumentException(
                    "La rapidez máxima debe ser finita y no negativa.");
        }

        double magnitud = Math.hypot(vx, vy);

        if (magnitud <= maxRapidez || magnitud == 0.0) {
            return new double[]{vx, vy};
        }

        double escala = maxRapidez / magnitud;

        return new double[]{
            vx * escala,
            vy * escala
        };
    }

    /**
     * Convención del juego:
     * 0° apunta hacia arriba y los ángulos crecen en sentido horario.
     */
    public static double[] vectorDireccion(double anguloGrados) {
        if (!Double.isFinite(anguloGrados)) {
            throw new IllegalArgumentException(
                    "El ángulo debe ser finito.");
        }

        double radianes = Math.toRadians(anguloGrados);

        return new double[]{
            Math.sin(radianes),
            -Math.cos(radianes)
        };
    }

    /** Construye un vector de velocidad a partir de rapidez y dirección. */
    public static double[] velocidadEnAngulo(
            double rapidez,
            double anguloGrados) {

        validarFinito(rapidez);

        double[] direccion = vectorDireccion(anguloGrados);

        return new double[]{
            rapidez * direccion[0],
            rapidez * direccion[1]
        };
    }

    /** Recupera el ángulo de un vector según la orientación de la nave. */
    public static double anguloDeVector(double vx, double vy) {
        validarFinito(vx);
        validarFinito(vy);

        if (vx == 0.0 && vy == 0.0) {
            throw new IllegalArgumentException(
                    "El vector cero no tiene dirección.");
        }

        return normalizarAngulo(
                Math.toDegrees(Math.atan2(vx, -vy)));
    }

    /**
     * Resuelve el choque elástico 2D entre dos asteroides.
     *
     * Primero corrige cualquier traslape posicional. Después calcula
     * el impulso normal únicamente si los cuerpos se están acercando.
     *
     * Las masas determinan cuánto se desplaza cada asteroide y cómo
     * se distribuye el impulso entre ambos.
     */
    public static void rebotarAsteroides(
            Asteroide a,
            Asteroide b) {

        Objects.requireNonNull(a, "El asteroide A no puede ser null.");
        Objects.requireNonNull(b, "El asteroide B no puede ser null.");

        // 1. Distancia entre los centros.
        double dx = b.x() - a.x();
        double dy = b.y() - a.y();

        double distancia = Math.hypot(dx, dy);

        double radioA = a.tamano().radio();
        double radioB = b.tamano().radio();

        double sumaRadios = radioA + radioB;

        // No existe contacto geométrico.
        if (distancia > sumaRadios) {
            return;
        }

        // 2. Normal unitaria de A hacia B.
        double nx;
        double ny;

        if (distancia > DISTANCIA_MINIMA) {
            nx = dx / distancia;
            ny = dy / distancia;
        } else {
            // Evita división entre cero cuando los centros coinciden.
            nx = 1.0;
            ny = 0.0;
        }

        double masaA = a.tamano().masa();
        double masaB = b.tamano().masa();

        double masaTotal = masaA + masaB;

        // 3. Corrección posicional anti-traslape.
        double traslape = sumaRadios - distancia;

        if (traslape > 0.0) {

            double correccionA =
                    traslape * masaB / masaTotal;

            double correccionB =
                    traslape * masaA / masaTotal;

            a.fijarPosicion(
                    a.x() - nx * correccionA,
                    a.y() - ny * correccionA);

            b.fijarPosicion(
                    b.x() + nx * correccionB,
                    b.y() + ny * correccionB);
        }

        // 4. Velocidad relativa proyectada sobre la normal.
        double velocidadNormalRelativa =
                (a.velocidadX() - b.velocidadX()) * nx
                + (a.velocidadY() - b.velocidadY()) * ny;

        /*
         * Si vn <= 0, los cuerpos ya se están alejando.
         * Conservamos la separación geométrica, pero no aplicamos
         * un impulso que altere incorrectamente sus velocidades.
         */
        if (velocidadNormalRelativa <= 0.0) {
            return;
        }

        // 5. Impulso elástico con coeficiente de restitución e = 1.
        double impulso =
                2.0 * velocidadNormalRelativa / masaTotal;

        // 6. Actualización de las velocidades.
        double nuevaVax =
                a.velocidadX() - impulso * masaB * nx;

        double nuevaVay =
                a.velocidadY() - impulso * masaB * ny;

        double nuevaVbx =
                b.velocidadX() + impulso * masaA * nx;

        double nuevaVby =
                b.velocidadY() + impulso * masaA * ny;

        a.fijarVelocidad(nuevaVax, nuevaVay);
        b.fijarVelocidad(nuevaVbx, nuevaVby);
    }

    private static void validarFinito(double valor) {
        if (!Double.isFinite(valor)) {
            throw new IllegalArgumentException(
                    "Los componentes deben ser finitos.");
        }
    }
}