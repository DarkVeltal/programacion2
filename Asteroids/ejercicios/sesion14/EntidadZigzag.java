package ejercicios.sesion14;

import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import juego.entidades.EntidadMovil;

/**
 * Entidad móvil que cambia su dirección vertical
 * después de una cantidad determinada de pasos.
 */
public final class EntidadZigzag extends EntidadMovil {

    private final double velocidadX;
    private final double velocidadY;
    private final int pasosPorCambio;

    private int pasosActuales = 0;
    private int direccionY = 1;

    public EntidadZigzag(
            double x, double y,
            double velocidadX, double velocidadY,
            int pasosPorCambio) {

        super(x, y);

        if (!Double.isFinite(velocidadX)
                || !Double.isFinite(velocidadY)
                || velocidadX < 0.0
                || velocidadY < 0.0) {

            throw new IllegalArgumentException(
                "Las velocidades deben ser finitas y no negativas."
            );
        }

        if (pasosPorCambio <= 0) {
            throw new IllegalArgumentException(
                "Los pasos por cambio deben ser positivos."
            );
        }

        this.velocidadX = velocidadX;
        this.velocidadY = velocidadY;
        this.pasosPorCambio = pasosPorCambio;
    }

    @Override
    public void update() {

        desplazar(
            velocidadX,
            direccionY * velocidadY
        );

        pasosActuales++;

        if (pasosActuales >= pasosPorCambio) {
            direccionY *= -1;
            pasosActuales = 0;
        }
    }

    @Override
    public void draw(GameCanvas canvas) {
        canvas.setColor(Color.WHITE);
        canvas.fillCircle(x(), y(), 5.0);
    }
}
