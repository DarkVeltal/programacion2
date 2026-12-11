package ejercicios.sesion20;

import gamelab.core.GameObject;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;

/**
 * Enemigo con posición, utilizado para demostrar un criterio externo:
 * la distancia respecto a la nave.
 */
public final class Enemigo implements GameObject {

    private final String nombre;
    private final double x;
    private final double y;
    private int vida;

    public Enemigo(String nombre, double x, double y, int vida) {
        this.nombre = nombre;
        this.x = x;
        this.y = y;
        this.vida = vida;
    }

    public String nombre() {
        return nombre;
    }

    public int vida() {
        return vida;
    }

    public double distanciaA(double naveX, double naveY) {
        double dx = x - naveX;
        double dy = y - naveY;
        return Math.sqrt(dx * dx + dy * dy);
    }

    public void recibirDanio(int cantidad) {
        vida = Math.max(0, vida - cantidad);
    }

    public boolean derrotado() {
        return vida <= 0;
    }

    @Override
    public void update() {
        // En este ejercicio solo comprobamos el orden.
    }

    @Override
    public void draw(GameCanvas canvas) {
        canvas.setColor(Color.RED);
        canvas.fillCircle(x, y, 8.0);
    }

    @Override
    public String toString() {
        return String.format("%s(vida=%d)", nombre, vida);
    }
}