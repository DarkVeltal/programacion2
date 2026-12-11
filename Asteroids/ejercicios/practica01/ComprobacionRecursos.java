package ejercicios.practica01;

import gamelab.errors.ResourceException;
import gamelab.graphics.GameImage;
import juego.recursos.CargadorDeSprites;

/**
 * Pruebas de regresión para la carga de recursos gráficos.
 */
public final class ComprobacionRecursos {

    private static final String NAVE = "/images/nave.png";
    private static final String FONDO = "/images/fondo.png";

    private static int aprobadas;

    private ComprobacionRecursos() {
    }

    public static void main(String[] args) {

        CargadorDeSprites cargador = new CargadorDeSprites();

        probar("Carga del sprite esencial de la nave", () -> {
            GameImage imagen = cargador.cargarEsencial(
                    NAVE,
                    "el sprite de la nave del jugador");

            exigir(imagen != null,
                    "La imagen de la nave no debe ser null.");
        });

        probar("Carga del fondo decorativo", () -> {
            GameImage imagen = cargador.cargarDecorativo(FONDO);

            exigir(imagen != null,
                    "El fondo debe cargarse correctamente.");

            exigir(cargador.ultimoFalloDecorativo() == null,
                    "No debe existir un error después de cargar el fondo.");
        });

        probar("Ausencia de un recurso decorativo", () -> {
            GameImage imagen = cargador.cargarDecorativo(
                    "/images/fondo-inexistente.png");

            exigir(imagen == null,
                    "Un recurso decorativo ausente debe devolver null.");

            exigir(cargador.ultimoFalloDecorativo() != null,
                    "Debe conservarse el error de carga.");
        });

        probar("Recuperación después de un fallo decorativo", () -> {
            GameImage imagen = cargador.cargarDecorativo(FONDO);

            exigir(imagen != null,
                    "El fondo debe poder cargarse nuevamente.");

            exigir(cargador.ultimoFalloDecorativo() == null,
                    "El error anterior debe eliminarse.");
        });

        probar("Ausencia de un recurso esencial", () -> {
            ResourceException capturada = null;

            try {
                cargador.cargarEsencial(
                        "/images/nave-inexistente.png",
                        "el sprite de prueba");
            } catch (ResourceException fallo) {
                capturada = fallo;
            }

            exigir(capturada != null,
                    "Debe lanzarse ResourceException.");

            exigir(capturada.getMessage().contains("sprite de prueba"),
                    "El error debe explicar qué recurso falta.");

            exigir(capturada.getCause() != null,
                    "Debe conservarse la causa original del error.");
        });

        System.out.println();
        System.out.println(
                "Resultado: " + aprobadas + "/5 pruebas aprobadas.");

        if (aprobadas != 5) {
            System.exit(1);
        }
    }

    private static void probar(String nombre, Runnable prueba) {

        try {
            prueba.run();
            aprobadas++;

            System.out.println("[OK] " + nombre);

        } catch (RuntimeException fallo) {

            System.out.println(
                    "[FALLO] " + nombre + " -> " + fallo.getMessage());
        }
    }

    private static void exigir(boolean condicion, String mensaje) {

        if (!condicion) {
            throw new IllegalStateException(mensaje);
        }
    }
}