package ejercicios.sesion14;

import gamelab.core.GameObject;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;

/**
 * Entidad que delega su desplazamiento a un objeto Movimiento.
 */
public final class Entidad implements GameObject {

    private double x;
    private double y;

    /*
     * No es final porque necesitamos poder sustituir
     * el movimiento durante la ejecución.
     */
    private Movimiento movimiento;

    public Entidad(double x, double y, Movimiento movimiento) {

        if (!Double.isFinite(x) || !Double.isFinite(y)) {
            throw new IllegalArgumentException(
                "Las coordenadas deben ser finitas."
            );
        }

        validarMovimiento(movimiento);

        this.x = x;
        this.y = y;
        this.movimiento = movimiento;
    }

    @Override
    public void update() {
        movimiento.aplicar(this);
    }

    @Override
    public void draw(GameCanvas canvas) {
        canvas.setColor(Color.WHITE);
        canvas.fillCircle(x, y, 4.0);
    }

    /**
     * Desplazamiento utilizado por las estrategias.
     * Solo es accesible dentro del paquete.
     */
    void desplazar(double dx, double dy) {

        if (!Double.isFinite(dx) || !Double.isFinite(dy)) {
            throw new IllegalArgumentException(
                "El desplazamiento debe ser finito."
            );
        }

        double nuevaX = x + dx;
        double nuevaY = y + dy;

        if (!Double.isFinite(nuevaX) || !Double.isFinite(nuevaY)) {
            throw new IllegalArgumentException(
                "El desplazamiento produciría coordenadas inválidas."
            );
        }

        x = nuevaX;
        y = nuevaY;
    }

    /**
     * Permite sustituir la estrategia de movimiento.
     */
    public void cambiarMovimiento(Movimiento nuevoMovimiento) {

        validarMovimiento(nuevoMovimiento);
        this.movimiento = nuevoMovimiento;
    }

    private void validarMovimiento(Movimiento movimiento) {

        if (movimiento == null) {
            throw new IllegalArgumentException(
                "El movimiento no puede ser nulo."
            );
        }
    }

    public double x() {
        return x;
    }

    public double y() {
        return y;
    }
}
