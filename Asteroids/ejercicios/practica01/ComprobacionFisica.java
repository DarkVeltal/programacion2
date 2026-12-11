package ejercicios.practica01;

import juego.FisicaEspacial;
import juego.entidades.Nave;

/** Comprobaciones de física de la Práctica 01. */
public final class ComprobacionFisica {

    private static final double EPS = 1e-6;
    private static int aprobadas;

    private ComprobacionFisica() { }

    public static void main(String[] args) {

        probar("limitar magnitud", () -> {

            double[] v =
                FisicaEspacial.limitarMagnitud(6.0, 8.0, 5.0);

            exigir(
                cerca(Math.hypot(v[0], v[1]), 5.0),
                "La rapidez debe ser 5."
            );

            exigir(
                cerca(v[0] / v[1], 6.0 / 8.0),
                "Debe conservar la dirección."
            );
        });

        probar("vector de dirección", () -> {

            double[] arriba =
                FisicaEspacial.vectorDireccion(0.0);

            double[] derecha =
                FisicaEspacial.vectorDireccion(90.0);

            exigir(
                cerca(arriba[0], 0) && cerca(arriba[1], -1),
                "0 grados debe apuntar arriba."
            );

            exigir(
                cerca(derecha[0], 1) && cerca(derecha[1], 0),
                "90 grados debe apuntar derecha."
            );
        });

        probar("ángulo de un vector", () -> {

            exigir(
                cerca(
                    FisicaEspacial.anguloDeVector(-4.0, 4.0),
                    225.0
                ),
                "El vector suroeste debe ser 225 grados."
            );
        });

        probar("envoltura toroidal", () -> {

            Nave n = new Nave(825.0, 300.0);
            n.update();

            exigir(
                cerca(n.x(), 0.0),
                "Debe reaparecer por la izquierda."
            );

            n.fijarPosicion(400.0, -25.0);
            n.update();

            exigir(
                cerca(n.y(), 600.0),
                "Debe reaparecer por abajo."
            );
        });

        probar("propulsores e inercia", () -> {

            Nave n = new Nave(400.0, 300.0);

            n.aplicarPropulsores(
                false, true, true, false
            );

            exigir(
                n.velocidadAngular() > 0.0,
                "Debe acelerar el giro a la derecha."
            );

            exigir(
                Math.hypot(n.velocidadX(), n.velocidadY()) > 0.0,
                "Debe acelerar la nave."
            );

            exigir(
                Math.hypot(n.velocidadX(), n.velocidadY())
                    <= Nave.VELOCIDAD_MAX + EPS,
                "No debe superar la rapidez máxima."
            );
        });

        System.out.println(
            "Resultado: " + aprobadas + "/5 comprobaciones aprobadas."
        );

        if (aprobadas != 5) {
            System.exit(1);
        }
    }

    private static void probar(String nombre, Runnable prueba) {
        try {
            prueba.run();
            aprobadas++;

            System.out.println("[OK] " + nombre);

        } catch (RuntimeException ex) {

            System.out.println(
                "[FALLO] " + nombre + " -> " + ex.getMessage()
            );
        }
    }

    private static boolean cerca(double a, double b) {
        return Math.abs(a - b) <= EPS;
    }

    private static void exigir(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new IllegalStateException(mensaje);
        }
    }
}
