package juego.entidades;

import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import juego.config.Configuracion;

/**
 * Representa un jugador que mantiene su estado dentro de los
 * límites establecidos por sus invariantes.
 *
 * <p>Invariante: un Player siempre tiene velocidad positiva y finita,
 * radio entre el mínimo y el máximo, color válido, entre cero y el
 * máximo de vidas y una posición dentro de la pantalla.
 */
public final class Player {

    // Contador compartido por todos los jugadores.
    private static int jugadoresCreados = 0;

    // Atributos propios de cada jugador.
    private double x;
    private double y;

    private final double velocidad;
    private double radio;

    private int vidas;
    private final Color color;

    /** Constructor principal: valida los parámetros e inicializa el objeto. */
    public Player(double x, double y, double velocidad,
                  double radio, Color color) {

        if (!Double.isFinite(velocidad) || velocidad <= 0.0) {
            throw new IllegalArgumentException(
                "La velocidad debe ser positiva y finita: " + velocidad
            );
        }

        if (!Double.isFinite(radio)
                || radio < Configuracion.RADIO_MINIMO
                || radio > Configuracion.RADIO_MAXIMO) {
            throw new IllegalArgumentException(
                "El radio debe estar entre "
                + Configuracion.RADIO_MINIMO + " y "
                + Configuracion.RADIO_MAXIMO + ": " + radio
            );
        }

        if (!Double.isFinite(x) || !Double.isFinite(y)) {
            throw new IllegalArgumentException(
                "Las coordenadas deben ser valores finitos."
            );
        }

        if (color == null) {
            throw new IllegalArgumentException(
                "El color no puede ser nulo."
            );
        }

        this.velocidad = velocidad;
        this.radio = radio;
        this.color = color;
        this.vidas = Configuracion.VIDAS_MAXIMAS;

        this.x = Math.clamp(
            x, radio, Configuracion.ANCHO_PANTALLA - radio
        );
        this.y = Math.clamp(
            y, radio, Configuracion.ALTO_PANTALLA - radio
        );

        jugadoresCreados++;
    }

    /** Constructor con posición y valores predeterminados. */
    public Player(double x, double y) {
        this(
            x,
            y,
            Configuracion.VELOCIDAD_POR_DEFECTO,
            Configuracion.RADIO_POR_DEFECTO,
            Color.YELLOW
        );
    }

    /** Constructor que recibe únicamente el radio. */
    public Player(double radio) {
        this(
            Configuracion.ANCHO_PANTALLA / 2.0,
            Configuracion.ALTO_PANTALLA / 2.0,
            Configuracion.VELOCIDAD_POR_DEFECTO,
            radio,
            Color.YELLOW
        );
    }

    /** Mueve al jugador sin permitir que salga de la pantalla. */
    public void mover(double direccionX, double direccionY) {
        if (!Double.isFinite(direccionX) || !Double.isFinite(direccionY)) {
            throw new IllegalArgumentException(
                "La dirección debe contener valores finitos."
            );
        }

        x = Math.clamp(
            x + direccionX * velocidad,
            radio,
            Configuracion.ANCHO_PANTALLA - radio
        );
        y = Math.clamp(
            y + direccionY * velocidad,
            radio,
            Configuracion.ALTO_PANTALLA - radio
        );
    }

    /** Reduce el radio sin permitir que sea inferior al mínimo. */
    public void encoger(double cantidad) {
        if (!Double.isFinite(cantidad) || cantidad < 0.0) {
            throw new IllegalArgumentException(
                "La cantidad debe ser finita y no negativa: " + cantidad
            );
        }

        radio = Math.max(Configuracion.RADIO_MINIMO, radio - cantidad);
    }

    public void perderVida() {
        if (vidas > 0) {
            vidas--;
        }
    }

    public void ganarVida() {
        if (vidas < Configuracion.VIDAS_MAXIMAS) {
            vidas++;
        }
    }

    public double x() {
        return x;
    }

    public double y() {
        return y;
    }

    public double radio() {
        return radio;
    }

    public int vidas() {
        return vidas;
    }

    public String estado() {
        return "Posición=(" + x + ", " + y + ")"
            + ", velocidad=" + velocidad
            + ", radio=" + radio
            + ", vidas=" + vidas + "/" + Configuracion.VIDAS_MAXIMAS;
    }

    public static int totalCreados() {
        return jugadoresCreados;
    }

    public void dibujar(GameCanvas canvas) {
        canvas.setColor(color);
        canvas.fillCircle(x, y, radio);
    }
}
