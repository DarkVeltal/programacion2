package juego.entidades;

import java.util.Objects;
import gamelab.graphics.GameImage;

/**
 * Estrella recolectable que proporciona una vida adicional.
 */
public final class EstrellaVida extends PowerUp {

    public static final double RADIO = 12.0;

    public EstrellaVida(
            double x,
            double y,
            GameImage sprite) {

        super(x, y, RADIO, sprite);
    }

    @Override
    public void aplicarA(Nave nave) {

        Objects.requireNonNull(
                nave,
                "La nave no puede ser null.");

        nave.ganarVida();
    }
}