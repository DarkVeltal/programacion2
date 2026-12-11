package juego.entidades;

import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;

/** Enemigo de demostración con movimiento diagonal. */
public final class Enemigo extends EntidadMovil implements Efimero {

    public Enemigo(
            double x,
            double y,
            double velocidadX,
            double velocidadY) {

        super(x, y);
        fijarVelocidad(velocidadX, velocidadY);
    }

    @Override
    public void update() {
        avanzarSegunVelocidad();
    }

    @Override
    public void draw(GameCanvas canvas) {
        canvas.setColor(Color.RED);
        canvas.fillCircle(x(), y(), 12.0);
    }

    @Override
    public String descripcion() {
        return "enemigo " + super.descripcion();
    }

    @Override
    public String toString() {
        return descripcion();
    }

    @Override
    public boolean debeDesaparecer() {
        return fueraDePantalla(12.0);
    }
}
