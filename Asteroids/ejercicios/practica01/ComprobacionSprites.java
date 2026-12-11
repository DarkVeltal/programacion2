package ejercicios.practica01;

import gamelab.errors.ResourceException;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import juego.entidades.Nave;
import juego.recursos.CargadorDeSprites;
import juego.recursos.Fondo;

/** Cinco comprobaciones de carga, representación y recuperación de recursos gráficos. */
public final class ComprobacionSprites {

    private static final double EPS = 1e-9;
    private static int aprobadas;

    private ComprobacionSprites() { }

    public static void main(String[] args) {

        probar("fallo decorativo: continúa y registra", () -> {

            CargadorDeSprites cargador =
                    new CargadorDeSprites();

            GameImage imagen =
                    cargador.cargarDecorativo(
                            "/images/no-existe-fondo.png");

            exigir(
                    imagen == null,
                    "Un fondo ausente debe producir null.");

            exigir(
                    cargador.ultimoFalloDecorativo() != null,
                    "El fallo debe quedar registrado.");
        });

        probar("fallo esencial: propaga contexto y causa", () -> {

            CargadorDeSprites cargador =
                    new CargadorDeSprites();

            try {

                cargador.cargarEsencial(
                        "/images/no-existe-nave.png",
                        "la nave del jugador");

                throw new IllegalStateException(
                        "La carga esencial debió fallar.");

            } catch (ResourceException fallo) {

                exigir(
                        fallo.getMessage().contains("la nave del jugador"),
                        "Falta el contexto del recurso.");

                exigir(
                        fallo.getCause() instanceof ResourceException,
                        "Debe conservar la causa original.");
            }
        });

        probar("sprite de la nave: centro y ángulo", () -> {

            ImagenPrueba sprite =
                    new ImagenPrueba(36, 36);

            Nave nave =
                    new Nave(123.0, 234.0, sprite);

            nave.aplicarPropulsores(
                    false,
                    true,
                    false,
                    false);

            CanvasPrueba canvas =
                    new CanvasPrueba();

            nave.draw(canvas);

            exigir(
                    canvas.imagenRotada == sprite,
                    "Debe dibujar el sprite recibido.");

            exigir(
                    cerca(canvas.centroX, 123.0)
                            && cerca(canvas.centroY, 234.0),
                    "Debe rotar sobre el centro de la nave.");

            exigir(
                    cerca(canvas.angulo, nave.anguloGrados()),
                    "Debe transmitir el ángulo físico actual.");
        });

        probar("fondo: escala a todo el lienzo", () -> {

            ImagenPrueba imagen =
                    new ImagenPrueba(1024, 768);

            CanvasPrueba canvas =
                    new CanvasPrueba();

            new Fondo(imagen).dibujar(canvas);

            exigir(
                    canvas.colorLimpieza == Color.BLACK,
                    "Debe limpiar antes de dibujar el fondo.");

            exigir(
                    canvas.imagenFondo == imagen,
                    "Debe dibujar la imagen del fondo.");

            exigir(
                    cerca(canvas.fondoX, 0.0)
                            && cerca(canvas.fondoY, 0.0),
                    "El fondo debe comenzar en el origen.");

            exigir(
                    cerca(canvas.fondoAncho, 800.0)
                            && cerca(canvas.fondoAlto, 600.0),
                    "Debe ocupar todo el lienzo.");
        });

        probar("fondo ausente: conserva el fondo negro", () -> {

            CanvasPrueba canvas =
                    new CanvasPrueba();

            Fondo fondo =
                    new Fondo(null);

            fondo.dibujar(canvas);

            exigir(
                    !fondo.tieneImagen(),
                    "Debe indicar que no hay imagen decorativa.");

            exigir(
                    canvas.colorLimpieza == Color.BLACK,
                    "La pantalla debe quedar limpia en negro.");

            exigir(
                    canvas.imagenFondo == null,
                    "No debe intentar dibujar una imagen nula.");
        });

        System.out.println(
                "Resultado: " + aprobadas + "/5 comprobaciones aprobadas.");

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
                    "[FALLO] " + nombre + " -> " + ex.getMessage());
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

    private record ImagenPrueba(
            int width,
            int height) implements GameImage { }

    /** Lienzo falso que registra las operaciones relevantes. */
    private static final class CanvasPrueba implements GameCanvas {

        private Color colorLimpieza;

        private GameImage imagenFondo;
        private double fondoX;
        private double fondoY;
        private double fondoAncho;
        private double fondoAlto;

        private GameImage imagenRotada;
        private double centroX;
        private double centroY;
        private double angulo;

        @Override
        public void clear(Color color) {
            colorLimpieza = color;
        }

        @Override public void setColor(Color color) { }

        @Override
        public void drawRectangle(
                double x, double y, double width, double height) { }

        @Override
        public void fillRectangle(
                double x, double y, double width, double height) { }

        @Override
        public void drawCircle(
                double centerX, double centerY, double radius) { }

        @Override
        public void fillCircle(
                double centerX, double centerY, double radius) { }

        @Override
        public void drawLine(
                double x1, double y1, double x2, double y2) { }

        @Override
        public void drawText(
                String text, double x, double y, int size) { }

        @Override
        public void drawImage(
                GameImage image, double x, double y) {

            imagenFondo = image;
            fondoX = x;
            fondoY = y;
            fondoAncho = image.width();
            fondoAlto = image.height();
        }

        @Override
        public void drawImage(
                GameImage image,
                double x,
                double y,
                double width,
                double height) {

            imagenFondo = image;
            fondoX = x;
            fondoY = y;
            fondoAncho = width;
            fondoAlto = height;
        }

        @Override
        public void drawImageRotated(
                GameImage image,
                double centerX,
                double centerY,
                double angleDegrees) {

            imagenRotada = image;
            centroX = centerX;
            centroY = centerY;
            angulo = angleDegrees;
        }

        @Override public int width() { return 800; }

        @Override public int height() { return 600; }
    }
}