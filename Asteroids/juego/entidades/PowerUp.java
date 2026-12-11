package juego.entidades;

import gamelab.geometry.Circle;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import juego.FisicaEspacial;

/**
 * Clase base para los objetos recolectables del juego.
 *
 * Establece el comportamiento común de los PowerUps:
 * posición, radio de colisión, rotación y expiración.
 */
public abstract class PowerUp extends EntidadMovil implements Efimero {

    public static final int DURACION_EN_PANTALLA = 600;

    private final double radio;
    private final GameImage sprite;

    private int framesRestantes;
    private double anguloGiro;

    protected PowerUp(
            double x,
            double y,
            double radio,
            GameImage sprite) {

        this(x, y, radio, sprite, DURACION_EN_PANTALLA);
    }

    protected PowerUp(
            double x,
            double y,
            double radio,
            GameImage sprite,
            int duracionFrames) {

        super(x, y);

        if (!Double.isFinite(radio) || radio <= 0.0) {
            throw new IllegalArgumentException(
                    "El radio del PowerUp debe ser positivo y finito.");
        }

        if (duracionFrames <= 0) {
            throw new IllegalArgumentException(
                    "La duración debe ser mayor que cero.");
        }

        this.radio = radio;
        this.sprite = sprite;
        this.framesRestantes = duracionFrames;
    }

    public final double radio() {
        return radio;
    }

    public final Circle circulo() {
        return new Circle(x(), y(), radio);
    }

    public final int framesRestantes() {
        return framesRestantes;
    }

    public final boolean expirado() {
        return framesRestantes <= 0;
    }

    /**
     * Aplica el efecto particular del objeto sobre la nave.
     */
    public abstract void aplicarA(Nave nave);

    @Override
    public void update() {

        if (framesRestantes > 0) {
            framesRestantes--;
        }

        anguloGiro = FisicaEspacial.normalizarAngulo(
                anguloGiro + 1.2);
    }

    @Override
    public void draw(GameCanvas canvas) {

        if (sprite != null) {

            canvas.drawImageRotated(
                    sprite,
                    x(),
                    y(),
                    anguloGiro);

        } else {

            canvas.setColor(Color.WHITE);
            canvas.fillCircle(x(), y(), radio);
        }
    }

    @Override
    public boolean debeDesaparecer() {
        return expirado();
    }
}