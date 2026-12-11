package ejercicios.sesion14;

import java.util.ArrayList;
import java.util.List;

import juego.entidades.EntidadMovil;
import juego.entidades.Asteroide;
import juego.entidades.Disparo;

/**
 * Compara herencia y composición mediante el movimiento.
 */
public final class Comparacion {

    private Comparacion() {
    }

    /**
     * Actualiza todas las entidades de la lista.
     */
    private static void actualizarTodas(
            List<EntidadMovil> entidades) {

        for (EntidadMovil entidad : entidades) {
            entidad.update();
        }
    }

    private static void mostrarHerencia(
            List<EntidadMovil> entidades) {

        System.out.println("\n===== VERSION CON HERENCIA =====");

        for (EntidadMovil entidad : entidades) {
            System.out.println(
                "Antes: (" + entidad.x() + ", " + entidad.y() + ")"
            );
        }

        actualizarTodas(entidades);

        for (EntidadMovil entidad : entidades) {
            System.out.println(
                "Después: (" + entidad.x() + ", " + entidad.y() + ")"
            );
        }
    }

    private static void mostrarComposicion() {

        System.out.println("\n===== VERSION CON COMPOSICION =====");

        Entidad entidad = new Entidad(
            0.0,
            0.0,
            new MovimientoRecto(2.0, 0.0)
        );

        System.out.println(
            "Posición inicial: (" + entidad.x() + ", " + entidad.y() + ")"
        );

        // Avanzar tres pasos en línea recta.
        for (int i = 0; i < 3; i++) {
            entidad.update();

            System.out.println(
                "Movimiento recto: ("
                + entidad.x() + ", " + entidad.y() + ")"
            );
        }

        // Sustituir el comportamiento.
        System.out.println("\nCambiando a movimiento zigzag...");

        entidad.cambiarMovimiento(
            new MovimientoZigzag(1.0, 2.0, 2)
        );

        // Continuar con la misma instancia.
        for (int i = 0; i < 6; i++) {
            entidad.update();

            System.out.println(
                "Movimiento zigzag: ("
                + entidad.x() + ", " + entidad.y() + ")"
            );
        }
    }

    public static void main(String[] args) {

        // ==========================================
        // 1. HERENCIA
        // ==========================================

        List<EntidadMovil> entidades = new ArrayList<>();

        entidades.add(
            new Asteroide(100.0, 100.0, 2.0, 10.0)
        );

        entidades.add(
            new Disparo(200.0, 200.0, -5.0)
        );

        entidades.add(
            new EntidadZigzag(300.0, 300.0, 1.0, 2.0, 2)
        );

        mostrarHerencia(entidades);

        // ==========================================
        // 2. COMPOSICIÓN
        // ==========================================

        mostrarComposicion();
    }
}
