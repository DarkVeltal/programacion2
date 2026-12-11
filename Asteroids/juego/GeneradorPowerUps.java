package juego;

import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;

import gamelab.graphics.GameImage;
import juego.config.Configuracion;
import juego.entidades.CajaAmetralladora;
import juego.entidades.EstrellaVida;
import juego.entidades.PowerUp;

/**
 * Productor concurrente de PowerUps.
 *
 * No modifica directamente ninguna colección del videojuego.
 * Deposita los objetos generados en BuzonEspacial.
 */
public final class GeneradorPowerUps implements Runnable {

    private final BuzonEspacial buzon;

    private final GameImage spriteEstrella;
    private final GameImage spriteArmaEspecial;

    private final long intervaloMs;

    private volatile boolean activo = true;

    private int contador;

    private volatile Thread hiloEjecutor;

    public GeneradorPowerUps(
            BuzonEspacial buzon,
            GameImage spriteEstrella,
            GameImage spriteArmaEspecial,
            long intervaloMs) {

        this.buzon = Objects.requireNonNull(
                buzon,
                "El buzón no puede ser null.");

        if (intervaloMs <= 0) {
            throw new IllegalArgumentException(
                    "El intervalo debe ser mayor que cero.");
        }

        this.spriteEstrella = spriteEstrella;
        this.spriteArmaEspecial = spriteArmaEspecial;
        this.intervaloMs = intervaloMs;
    }

    /**
     * Solicita la terminación cooperativa del generador.
     *
     * También interrumpe el Thread para evitar esperar
     * el intervalo completo cuando está durmiendo.
     */
    public void detener() {

        activo = false;

        Thread hilo = hiloEjecutor;

        if (hilo != null) {
            hilo.interrupt();
        }
    }

    @Override
    public void run() {

        hiloEjecutor = Thread.currentThread();

        try {

            while (activo) {

                try {

                    Thread.sleep(intervaloMs);

                } catch (InterruptedException error) {

                    // Se conserva la señal de interrupción.
                    Thread.currentThread().interrupt();

                    break;
                }

                if (!activo) {
                    break;
                }

                // Coordenadas aleatorias dentro de la zona visible.
                double x = ThreadLocalRandom.current().nextDouble(
                        40.0,
                        Configuracion.ANCHO_PANTALLA - 40.0);

                double y = ThreadLocalRandom.current().nextDouble(
                        40.0,
                        Configuracion.ALTO_PANTALLA - 40.0);

                PowerUp nuevo;

                // Alternancia entre los dos tipos de objeto.
                if (contador % 2 == 0) {

                    nuevo = new EstrellaVida(
                            x,
                            y,
                            spriteEstrella);

                } else {

                    nuevo = new CajaAmetralladora(
                            x,
                            y,
                            spriteArmaEspecial);
                }

                buzon.depositar(nuevo);

                contador++;
            }

        } finally {

            // Liberar la referencia cuando el productor termina.
            hiloEjecutor = null;
        }
    }
}