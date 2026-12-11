package juego.entidades;

import gamelab.core.GameObject;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import juego.config.Configuracion;
import java.util.Locale;

/** Estrella decorativa que se desplaza lentamente por el fondo. */
public final class Estrella implements GameObject {

    private double x;
    private final double y;
    private final double velocidadX;

    public Estrella(double x, double y, double velocidadX) {
        if (!Double.isFinite(x) || !Double.isFinite(y)
                || !Double.isFinite(velocidadX)) {
            throw new IllegalArgumentException(
                "Las coordenadas y la velocidad deben ser finitas."
            );
        }
        if (velocidadX < 0.0) {
            throw new IllegalArgumentException(
                "La velocidad no puede ser negativa."
            );
        }

        this.x = x;
        this.y = y;
        this.velocidadX = velocidadX;
    }

    @Override
    public void update() {
        x += velocidadX;
        if (x > Configuracion.ANCHO_PANTALLA) {
            x = 0.0;
        }
    }

    @Override
    public void draw(GameCanvas canvas) {
        canvas.setColor(Color.WHITE);
        canvas.fillCircle(x, y, Configuracion.RADIO_ESTRELLA);
    }

    @Override
public String toString() {
    return String.format(
        Locale.ROOT,
        "estrella en (%.0f, %.0f)",
        x,
        y
    );
}

}
