package ejercicios.sesion14;

/**
 * Estrategia de movimiento en zigzag.
 */
public final class MovimientoZigzag implements Movimiento {

    private final double velocidadX;
    private final double velocidadY;
    private final int pasosPorCambio;

    private int pasosActuales = 0;
    private int direccionY = 1;

    public MovimientoZigzag(
            double velocidadX,
            double velocidadY,
            int pasosPorCambio) {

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
    public void aplicar(Entidad entidad) {

        entidad.desplazar(
            velocidadX,
            direccionY * velocidadY
        );

        pasosActuales++;

        if (pasosActuales >= pasosPorCambio) {
            direccionY *= -1;
            pasosActuales = 0;
        }
    }
}
