package juego.entidades;

import gamelab.core.GameObject;
import gamelab.graphics.GameCanvas;
import juego.config.Configuracion;
import java.util.Locale;

/** Base para entidades con posición y velocidad bidimensional. */
public abstract class EntidadMovil implements GameObject {

    private double x;
    private double y;
    private double velocidadX;
    private double velocidadY;

    protected EntidadMovil(double x, double y) {
        validarFinito(x, "x");
        validarFinito(y, "y");

        this.x = x;
        this.y = y;
    }

    protected final void desplazar(double dx, double dy) {
        validarFinito(dx, "desplazamiento X");
        validarFinito(dy, "desplazamiento Y");

        fijarPosicion(x + dx, y + dy);
    }

    /** Establece la posición conservando el invariante de coordenadas finitas. */
    public final void fijarPosicion(double nuevaX, double nuevaY) {
        validarFinito(nuevaX, "x");
        validarFinito(nuevaY, "y");

        x = nuevaX;
        y = nuevaY;
    }

    /** Establece las dos componentes de velocidad. */
    public final void fijarVelocidad(double vx, double vy) {
        validarFinito(vx, "velocidad X");
        validarFinito(vy, "velocidad Y");

        velocidadX = vx;
        velocidadY = vy;
    }

    /** Avanza una unidad de tiempo usando la velocidad actual (MRU). */
    protected final void avanzarSegunVelocidad() {
        desplazar(velocidadX, velocidadY);
    }

    /** Reaparece por el lado opuesto cuando toda la entidad sale de pantalla. */
    protected final void envolverEnPantalla(double radio) {
        if (!Double.isFinite(radio) || radio < 0.0) {
            throw new IllegalArgumentException(
                "El radio debe ser finito y no negativo."
            );
        }

        double nuevaX = x;
        double nuevaY = y;

        if (x - radio > Configuracion.ANCHO_PANTALLA) {
            nuevaX = 0.0;
        } else if (x + radio < 0.0) {
            nuevaX = Configuracion.ANCHO_PANTALLA;
        }

        if (y - radio > Configuracion.ALTO_PANTALLA) {
            nuevaY = 0.0;
        } else if (y + radio < 0.0) {
            nuevaY = Configuracion.ALTO_PANTALLA;
        }

        fijarPosicion(nuevaX, nuevaY);
    }

    public final double x() {
        return x;
    }

    public final double y() {
        return y;
    }

    public final double velocidadX() {
        return velocidadX;
    }

    public final double velocidadY() {
        return velocidadY;
    }

    protected final boolean fueraDePantalla(double margen) {
        if (!Double.isFinite(margen) || margen < 0.0) {
            throw new IllegalArgumentException(
                "El margen debe ser finito y no negativo."
            );
        }

        return x + margen < 0.0
            || x - margen > Configuracion.ANCHO_PANTALLA
            || y + margen < 0.0
            || y - margen > Configuracion.ALTO_PANTALLA;
    }

    public String descripcion() {
        return String.format(
            Locale.ROOT,
            "en (%.0f, %.0f)",
            x,
            y
        );
    }

    private static void validarFinito(double valor, String nombre) {
        if (!Double.isFinite(valor)) {
            throw new IllegalArgumentException(
                nombre + " debe ser finito."
            );
        }
    }

    @Override
    public abstract void update();

    @Override
    public abstract void draw(GameCanvas canvas);
}
