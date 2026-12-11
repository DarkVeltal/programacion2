package juego.entidades;

import gamelab.geometry.Circle;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import juego.FisicaEspacial;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Asteroide móvil de tres tamaños, con envoltura toroidal,
 * fragmentación angular y soporte para oleadas progresivas.
 */
public final class Asteroide extends EntidadMovil implements Efimero {

    private final TamanoAsteroide tamano;
    private final double radioLegado;
    private final GameImage sprite;
    private final boolean modoDemostracion;

    private double anguloVisual;

    /**
     * Constructor utilizado por las prácticas 2, 3, 4 y 5.
     */
    public Asteroide(
            double x,
            double y,
            double vx,
            double vy,
            TamanoAsteroide tamano,
            GameImage sprite) {

        super(x, y);

        this.tamano = Objects.requireNonNull(
                tamano,
                "El tamaño del asteroide es obligatorio.");

        this.radioLegado = tamano.radio();
        this.sprite = sprite;
        this.modoDemostracion = false;

        fijarVelocidad(vx, vy);
    }

    /**
     * Constructor de compatibilidad con asteroides de demostración
     * de la Práctica 1.
     */
    public Asteroide(
            double x,
            double y,
            double velocidadX,
            double radio) {

        super(x, y);

        if (!Double.isFinite(radio) || radio <= 0.0) {
            throw new IllegalArgumentException(
                    "El radio debe ser positivo y finito.");
        }

        this.tamano = null;
        this.radioLegado = radio;
        this.sprite = null;
        this.modoDemostracion = true;

        fijarVelocidad(velocidadX, 0.0);
    }

    public TamanoAsteroide tamano() {
        return tamano;
    }

    public double radio() {
        return tamano == null
                ? radioLegado
                : tamano.radio();
    }

    public double masa() {

        if (tamano == null) {
            throw new IllegalStateException(
                    "El asteroide de demostración no tiene tamaño clasificado.");
        }

        return tamano.masa();
    }

    public Circle circulo() {
        return new Circle(x(), y(), radio());
    }

    /**
     * Genera exactamente la cantidad solicitada de asteroides GRANDES.
     *
     * Los puntos de nacimiento se distribuyen alrededor de la pantalla.
     */
    public static List<Asteroide> crearOleadaInicial(
            int cantidad,
            Map<TamanoAsteroide, GameImage> sprites) {

        if (cantidad < 0) {
            throw new IllegalArgumentException(
                    "La cantidad no puede ser negativa.");
        }

        Objects.requireNonNull(
                sprites,
                "El mapa de sprites es obligatorio.");

        List<Asteroide> oleada = new ArrayList<>(cantidad);

        GameImage spriteGrande =
                sprites.get(TamanoAsteroide.GRANDE);

        for (int i = 0; i < cantidad; i++) {

            double anguloPosicion =
                    2.0 * Math.PI * i / Math.max(1, cantidad)
                    - Math.PI / 4.0;

            double px = 400.0 + 260.0 * Math.cos(anguloPosicion);
            double py = 300.0 + 200.0 * Math.sin(anguloPosicion);

            double anguloMovimiento = 31.0 + i * 137.507764;
            double rapidez = 1.0 + 0.2 * (i % 4);

            double[] velocidad =
                    FisicaEspacial.velocidadEnAngulo(
                            rapidez,
                            anguloMovimiento);

            oleada.add(new Asteroide(
                    px,
                    py,
                    velocidad[0],
                    velocidad[1],
                    TamanoAsteroide.GRANDE,
                    spriteGrande));
        }

        return oleada;
    }

    /**
     * Divide el asteroide según la dirección del disparo que lo impactó.
     */
    public List<Asteroide> dividirPorImpacto(
            Disparo disparo,
            Map<TamanoAsteroide, GameImage> sprites) {

        Objects.requireNonNull(
                disparo,
                "El disparo de impacto es obligatorio.");

        Objects.requireNonNull(
                sprites,
                "El mapa de sprites es obligatorio.");

        if (tamano == null) {
            throw new IllegalStateException(
                    "Los asteroides de demostración no se pueden fragmentar.");
        }

        TamanoAsteroide hijo = tamano.siguienteTamano();

        if (hijo == null) {
            return List.of();
        }

        double anguloImpacto =
                FisicaEspacial.anguloDeVector(
                        disparo.velocidadX(),
                        disparo.velocidadY());

        double rapidezPadre =
                Math.hypot(velocidadX(), velocidadY());

        double rapidezHijo =
                Math.max(1.8, rapidezPadre * 1.2);

        double desplazamientoRadial =
                1.15 * hijo.radio();

        GameImage spriteHijo = sprites.get(hijo);

        double[] desvios = tamano.angulosFragmentacion();

        List<Asteroide> fragmentos =
                new ArrayList<>(desvios.length);

        for (double desvio : desvios) {

            double anguloSalida =
                    FisicaEspacial.normalizarAngulo(
                            anguloImpacto + desvio);

            double[] direccion =
                    FisicaEspacial.vectorDireccion(anguloSalida);

            double[] velocidad =
                    FisicaEspacial.velocidadEnAngulo(
                            rapidezHijo,
                            anguloSalida);

            double hijoX =
                    x() + desplazamientoRadial * direccion[0];

            double hijoY =
                    y() + desplazamientoRadial * direccion[1];

            fragmentos.add(new Asteroide(
                    hijoX,
                    hijoY,
                    velocidad[0],
                    velocidad[1],
                    hijo,
                    spriteHijo));
        }

        return fragmentos;
    }

    @Override
    public void update() {

        avanzarSegunVelocidad();

        if (!modoDemostracion) {
            envolverEnPantalla(radio());
        }

        anguloVisual =
                FisicaEspacial.normalizarAngulo(
                        anguloVisual + 0.8);
    }

    @Override
    public void draw(GameCanvas canvas) {

        if (sprite != null) {

            canvas.drawImageRotated(
                    sprite,
                    x(),
                    y(),
                    anguloVisual);

        } else {

            canvas.setColor(
                    tamano == TamanoAsteroide.PEQUENO
                            ? Color.GRAY
                            : Color.WHITE);

            canvas.fillCircle(x(), y(), radio());
        }
    }

    /**
     * Los asteroides clasificados envuelven la pantalla.
     * Los asteroides de demostración desaparecen al salir.
     */
    @Override
    public boolean debeDesaparecer() {
        return modoDemostracion && fueraDePantalla(radio());
    }

    @Override
    public String descripcion() {

        String etiqueta =
                tamano == null
                        ? "asteroide de demostración"
                        : "asteroide " + tamano;

        return String.format(
                Locale.ROOT,
                "%s de radio %.0f %s",
                etiqueta,
                radio(),
                super.descripcion());
    }

    @Override
    public String toString() {
        return descripcion();
    }

    /**
     * Genera la oleada correspondiente.
     *
     * Oleada 1: 3 asteroides.
     * Oleada 2: 4 asteroides.
     * Oleada 3: 5 asteroides.
     */
    public static List<Asteroide> crearOleada(
            int numeroOleada,
            GameImage spriteGrande) {

        int oleada = Math.max(1, numeroOleada);

        return crearOleadaConCantidad(
                2 + oleada,
                spriteGrande);
    }

    /**
     * Genera una oleada con una cantidad específica.
     * Se utiliza para la configuración inicial del juego.
     */
    public static List<Asteroide> crearOleadaConCantidad(
            int cantidad,
            GameImage spriteGrande) {

        if (cantidad < 0) {
            throw new IllegalArgumentException(
                    "La cantidad de asteroides no puede ser negativa.");
        }

        List<Asteroide> generados =
                new ArrayList<>(cantidad);

        for (int i = 0; i < cantidad; i++) {

            double px = (i % 2 == 0)
                    ? 100.0 + i * 40.0
                    : 700.0 - i * 40.0;

            double py =
                    90.0 + (i * 110.0) % 420.0;

            double vx = (i % 2 == 0)
                    ? 1.4
                    : -1.4;

            double vy = (i % 3 == 0)
                    ? 1.2
                    : -1.1;

            generados.add(new Asteroide(
                    px,
                    py,
                    vx,
                    vy,
                    TamanoAsteroide.GRANDE,
                    spriteGrande));
        }

        return generados;
    }

    /**
     * Avanza a la siguiente oleada únicamente cuando el campo está vacío.
     *
     * Si todavía existen asteroides, conserva el número de oleada.
     */
    public static int avanzarOleadaSiVacia(
            int oleadaActual,
            List<Asteroide> asteroides,
            GameImage spriteGrande) {

        Objects.requireNonNull(
                asteroides,
                "La lista de asteroides no puede ser null.");

        if (!asteroides.isEmpty()) {
            return oleadaActual;
        }

        int siguiente = oleadaActual + 1;

        asteroides.addAll(
                crearOleada(
                        siguiente,
                        spriteGrande));

        return siguiente;
    }
}