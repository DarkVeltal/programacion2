package ejercicios.sesion14;

/**
 * Estrategia que desplaza una entidad en línea recta.
 */
public final class MovimientoRecto implements Movimiento {

    private final double dx;
    private final double dy;

    public MovimientoRecto(double dx, double dy) {

        if (!Double.isFinite(dx) || !Double.isFinite(dy)) {
            throw new IllegalArgumentException(
                "El desplazamiento debe ser finito."
            );
        }

        this.dx = dx;
        this.dy = dy;
    }

    @Override
    public void aplicar(Entidad entidad) {
        entidad.desplazar(dx, dy);
    }
}
