package juego.entidades;

import gamelab.geometry.Circle;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import juego.FisicaEspacial;
import juego.config.Configuracion;
import java.util.Locale;

/** Proyectil láser con Movimiento Rectilíneo Uniforme (MRU). */
public final class Disparo extends EntidadMovil implements Efimero {

    public static final double RAPIDEZ_ESTANDAR = 9.0;
    public static final double RADIO_NORMAL = 4.0;
    private final double radio;
    private final double anguloGrados;
    private final GameImage sprite;

    /** Constructor vectorial utilizado por el sistema de combate. */
    public Disparo(
            double x,
            double y,
            double vx,
            double vy,
            double radio,
            GameImage sprite) {

        super(x, y);

        if (!Double.isFinite(radio) || radio <= 0.0) {
            throw new IllegalArgumentException(
                    "El radio del disparo debe ser positivo y finito.");
        }

        fijarVelocidad(vx, vy);

        this.radio = radio;

        this.anguloGrados = (vx == 0.0 && vy == 0.0)
                ? 0.0
                : FisicaEspacial.anguloDeVector(vx, vy);

        this.sprite = sprite;
    }

    /**
     * Constructor de compatibilidad para el disparo vertical
     * de la Práctica 1.
     */
    public Disparo(double x, double y, double velocidadY) {
        this(
                x,
                y,
                0.0,
                velocidadY,
                Configuracion.RADIO_DISPARO,
                null);
    }

    public double radio() {
        return radio;
    }

    public double anguloGrados() {
        return anguloGrados;
    }

    /** Proporciona el círculo utilizado para detectar colisiones. */
    public Circle circulo() {
        return new Circle(x(), y(), radio);
    }

    /**
     * Los proyectiles no envuelven:
     * desaparecen cuando salen completamente de la pantalla.
     */
    @Override
    public boolean debeDesaparecer() {
        return fueraDePantalla(radio);
    }

    /** Actualiza la posición mediante MRU. */
    @Override
    public void update() {
        avanzarSegunVelocidad();
    }

    @Override
    public void draw(GameCanvas canvas) {

        if (sprite != null) {
            canvas.drawImageRotated(
                    sprite,
                    x(),
                    y(),
                    anguloGrados);
        } else {
            canvas.setColor(Color.YELLOW);
            canvas.fillCircle(x(), y(), radio);
        }
    }

    @Override
    public String descripcion() {
        return String.format(
                Locale.ROOT,
                "disparo a %.1f grados %s",
                anguloGrados,
                super.descripcion());
    }

    @Override
    public String toString() {
        return descripcion();
    }
}