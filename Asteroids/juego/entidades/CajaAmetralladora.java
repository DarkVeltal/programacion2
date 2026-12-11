package juego.entidades;

import gamelab.graphics.GameImage;

import java.util.Objects;

/**
 * Caja recolectable que equipa una ametralladora de 100 disparos.
 */
public final class CajaAmetralladora extends PowerUp {

    public static final double RADIO = 14.0;

    public static final int MUNICION_OTORGADA = 100;

    public static final int ESPERA_REAPARICION_FRAMES =
            20 * 60;

    public static final int DURACION_REAPARICION_FRAMES =
            5 * 60;

    public CajaAmetralladora(
            double x,
            double y,
            GameImage sprite) {

        super(x, y, RADIO, sprite);
    }

    /**
     * Constructor que permite establecer una duración personalizada.
     */
    public CajaAmetralladora(
            double x,
            double y,
            GameImage sprite,
            int duracionFrames) {

        super(x, y, RADIO, sprite, duracionFrames);
    }

    /**
     * Controla la reaparición de la caja.
     *
     * Si la nave tiene munición especial o ya existe una caja
     * activa, el contador se reinicia.
     *
     * Cuando transcurren 1200 frames sin ametralladora ni caja
     * activa, aparece una nueva caja con 300 frames de duración.
     */
    public static int actualizarReaparicion(
            int framesSinAmetralladora,
            Nave nave,
            ContenedorPowerUps<PowerUp> contenedor,
            double x,
            double y,
            GameImage sprite) {

        Objects.requireNonNull(
                nave,
                "La nave no puede ser null.");

        Objects.requireNonNull(
                contenedor,
                "El contenedor no puede ser null.");

        if (nave.tieneAmetralladora()) {
            return 0;
        }

        boolean existeCaja = contenedor.activos()
                .stream()
                .anyMatch(item -> item instanceof CajaAmetralladora);

        if (existeCaja) {
            return 0;
        }

        int nuevoContador = framesSinAmetralladora + 1;

        if (nuevoContador >= ESPERA_REAPARICION_FRAMES) {

            contenedor.agregar(
                    new CajaAmetralladora(
                            x,
                            y,
                            sprite,
                            DURACION_REAPARICION_FRAMES));

            return 0;
        }

        return nuevoContador;
    }

    @Override
    public void aplicarA(Nave nave) {

        Objects.requireNonNull(
                nave,
                "La nave no puede ser null.");

        nave.equiparAmetralladora(MUNICION_OTORGADA);
    }
}