package juego.entidades;

import gamelab.geometry.Circle;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import juego.FisicaEspacial;
import juego.config.Configuracion;

/**
 * Nave controlada por aceleración, giro e inercia,
 * con vidas, escudo temporal y ametralladora.
 */
public final class Nave extends EntidadMovil {

    public static final double RADIO = 18.0;

    public static final double ACELERACION_ANGULAR = 0.25;
    public static final double VELOCIDAD_ANGULAR_MAX = 4.5;
    public static final double AMORTIGUAMIENTO_ANGULAR = 0.96;

    public static final double EMPUJE_AVANCE = 0.16;
    public static final double EMPUJE_REVERSA = 0.10;
    public static final double VELOCIDAD_MAX = 6.5;

    public static final int VIDAS_INICIALES = 3;
    public static final int DURACION_ESCUDO = 180;

    public static final int CADENCIA_AMETRALLADORA = 5;

    public static final double RADIO_DISPARO_NORMAL = 4.0;
    public static final double RADIO_DISPARO_AMETRALLADORA = 8.0;

    private final GameImage sprite;

    private double anguloGrados;
    private double velocidadAngular;

    private int vidas;
    private int framesEscudo;

    private int municionEspecial;
    private int enfriamientoDisparo;

    private boolean izquierda;
    private boolean derecha;
    private boolean avance;
    private boolean reversa;

    public Nave(double x, double y) {
        this(x, y, null, VIDAS_INICIALES);
    }

    public Nave(double x, double y, GameImage sprite) {
        this(x, y, sprite, VIDAS_INICIALES);
    }

    /**
     * Constructor con cantidad configurable de vidas iniciales.
     */
    public Nave(
            double x,
            double y,
            GameImage sprite,
            int vidasIniciales) {

        super(x, y);

        if (vidasIniciales < 1) {
            throw new IllegalArgumentException(
                    "La nave debe iniciar con al menos una vida.");
        }

        this.sprite = sprite;
        this.vidas = vidasIniciales;
    }

    public void controlar(
            boolean izquierda,
            boolean derecha,
            boolean avance,
            boolean reversa) {

        this.izquierda = izquierda;
        this.derecha = derecha;
        this.avance = avance;
        this.reversa = reversa;
    }

    /**
     * Procesa un impacto contra la nave.
     */
    public boolean recibirImpacto() {

        if (tieneEscudo() || vidas <= 0) {
            return false;
        }

        vidas--;

        fijarPosicion(
                Configuracion.ANCHO_PANTALLA / 2.0,
                Configuracion.ALTO_PANTALLA / 2.0);

        fijarVelocidad(0.0, 0.0);

        velocidadAngular = 0.0;
        anguloGrados = 0.0;

        izquierda = false;
        derecha = false;
        avance = false;
        reversa = false;

        framesEscudo = DURACION_ESCUDO;

        return true;
    }

    public void ganarVida() {
        vidas++;
    }

    /**
     * Equipa la ametralladora con la munición indicada.
     */
    public void equiparAmetralladora(int disparos) {

        if (disparos > 0) {
            municionEspecial = disparos;
            enfriamientoDisparo = 0;
        }
    }

    public boolean tieneAmetralladora() {
        return municionEspecial > 0;
    }

    /**
     * Genera un proyectil según el arma disponible.
     */
    public Disparo intentarDisparar(
            boolean pulsoEspacio,
            boolean mantieneEspacio,
            GameImage spriteDisparo,
            GameImage spriteAmetralladora) {

        if (tieneAmetralladora()) {

            if (!mantieneEspacio || enfriamientoDisparo > 0) {
                return null;
            }

            municionEspecial--;

            enfriamientoDisparo =
                    CADENCIA_AMETRALLADORA;

            return crearDisparo(
                    RADIO_DISPARO_AMETRALLADORA,
                    spriteAmetralladora);
        }

        if (pulsoEspacio) {
            return crearDisparo(
                    RADIO_DISPARO_NORMAL,
                    spriteDisparo);
        }

        return null;
    }

    /**
     * Método conservado desde la Práctica 2.
     */
    public Disparo crearDisparoDesdePunta(GameImage spriteDisparo) {

        return crearDisparo(
                Disparo.RADIO_NORMAL,
                spriteDisparo);
    }

    private Disparo crearDisparo(
            double radio,
            GameImage spriteDisparo) {

        double[] direccion =
                FisicaEspacial.vectorDireccion(anguloGrados);

        double[] velocidad =
                FisicaEspacial.velocidadEnAngulo(
                        Disparo.RAPIDEZ_ESTANDAR,
                        anguloGrados);

        double puntaX = x() + direccion[0] * RADIO;
        double puntaY = y() + direccion[1] * RADIO;

        return new Disparo(
                puntaX,
                puntaY,
                velocidad[0],
                velocidad[1],
                radio,
                spriteDisparo);
    }

    public void aplicarPropulsores(
            boolean izquierda,
            boolean derecha,
            boolean avance,
            boolean reversa) {

        if (izquierda != derecha) {

            velocidadAngular += izquierda
                    ? -ACELERACION_ANGULAR
                    : ACELERACION_ANGULAR;

            velocidadAngular = Math.clamp(
                    velocidadAngular,
                    -VELOCIDAD_ANGULAR_MAX,
                    VELOCIDAD_ANGULAR_MAX);

        } else {

            velocidadAngular *= AMORTIGUAMIENTO_ANGULAR;

            if (Math.abs(velocidadAngular) < 1e-6) {
                velocidadAngular = 0.0;
            }
        }

        anguloGrados = FisicaEspacial.normalizarAngulo(
                anguloGrados + velocidadAngular);

        if (avance != reversa) {

            double magnitud = avance
                    ? EMPUJE_AVANCE
                    : -EMPUJE_REVERSA;

            double[] direccion =
                    FisicaEspacial.vectorDireccion(anguloGrados);

            double[] velocidad =
                    FisicaEspacial.limitarMagnitud(
                            velocidadX() + magnitud * direccion[0],
                            velocidadY() + magnitud * direccion[1],
                            VELOCIDAD_MAX);

            fijarVelocidad(
                    velocidad[0],
                    velocidad[1]);
        }
    }

    @Override
    public void update() {

        if (framesEscudo > 0) {
            framesEscudo--;
        }

        if (enfriamientoDisparo > 0) {
            enfriamientoDisparo--;
        }

        aplicarPropulsores(
                izquierda,
                derecha,
                avance,
                reversa);

        avanzarSegunVelocidad();
        envolverEnPantalla(RADIO);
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

            double[] frente =
                    FisicaEspacial.vectorDireccion(anguloGrados);

            double[] lateral = {
                -frente[1],
                frente[0]
            };

            double puntaX = x() + frente[0] * RADIO;
            double puntaY = y() + frente[1] * RADIO;

            double atrasX = x() - frente[0] * RADIO * 0.7;
            double atrasY = y() - frente[1] * RADIO * 0.7;

            double ala = RADIO * 0.75;

            canvas.setColor(Color.YELLOW);

            canvas.drawLine(
                    puntaX,
                    puntaY,
                    atrasX + lateral[0] * ala,
                    atrasY + lateral[1] * ala);

            canvas.drawLine(
                    puntaX,
                    puntaY,
                    atrasX - lateral[0] * ala,
                    atrasY - lateral[1] * ala);

            canvas.drawLine(
                    atrasX + lateral[0] * ala,
                    atrasY + lateral[1] * ala,
                    atrasX - lateral[0] * ala,
                    atrasY - lateral[1] * ala);
        }

        if (tieneEscudo()) {
            canvas.setColor(new Color(0, 220, 255));
            canvas.drawCircle(x(), y(), RADIO + 6.0);
        }
    }

    public Circle circulo() {
        return new Circle(x(), y(), RADIO);
    }

    public boolean tieneEscudo() {
        return framesEscudo > 0;
    }

    public int vidas() {
        return vidas;
    }

    public int framesEscudo() {
        return framesEscudo;
    }

    public int municionEspecial() {
        return municionEspecial;
    }

    public int enfriamientoDisparo() {
        return enfriamientoDisparo;
    }

    public double anguloGrados() {
        return anguloGrados;
    }

    public double velocidadAngular() {
        return velocidadAngular;
    }
}