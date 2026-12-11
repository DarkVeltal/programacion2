package juego;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import gamelab.core.Game;
import gamelab.core.GameObject;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import gamelab.input.Key;

import juego.config.Configuracion;
import juego.entidades.Asteroide;
import juego.entidades.Disparo;
import juego.entidades.Enemigo;
import juego.entidades.Efimero;
import juego.entidades.Estrella;
import juego.entidades.Nave;
import juego.recursos.CargadorDeSprites;
import juego.recursos.Fondo;

/** Punto de entrada del prototipo: integra física, sprites y fondo. */
public final class GameMain extends Game {

    private static final String RUTA_SPRITE_NAVE =
            "/images/nave.png";

    private static final String RUTA_FONDO =
            "/images/fondo.png";

    private final Juego juego = new Juego();

    private final CargadorDeSprites cargador =
            new CargadorDeSprites();

    private final List<GameObject> objetosEfimeros =
            new ArrayList<>();

    private Nave nave;
    private Fondo fondo;

    public GameMain() {
        super(
                "Asteroids - Practica 01",
                Configuracion.ANCHO_PANTALLA,
                Configuracion.ALTO_PANTALLA);
    }

    @Override
    public void start() {

        // La nave es esencial: su ausencia impide iniciar el juego.
        GameImage spriteNave = cargador.cargarEsencial(
                RUTA_SPRITE_NAVE,
                "el sprite de la nave del jugador");

        nave = new Nave(
                Configuracion.ANCHO_PANTALLA / 2.0,
                Configuracion.ALTO_PANTALLA / 2.0,
                spriteNave);

        // El fondo es decorativo: su ausencia no impide continuar.
        GameImage imagenFondo =
                cargador.cargarDecorativo(RUTA_FONDO);

        fondo = new Fondo(imagenFondo);

        if (imagenFondo == null
                && cargador.ultimoFalloDecorativo() != null) {

            System.err.println(
                    "No se pudo cargar el fondo; se usará negro: "
                    + cargador.ultimoFalloDecorativo().getMessage());
        }

        agregarEstrellas();

        agregarEfimero(
                new Asteroide(100.0, 130.0, 1.2, 28.0));

        agregarEfimero(
                new Asteroide(650.0, 420.0, -0.9, 38.0));

        agregarEfimero(
                new Enemigo(680.0, 150.0, -0.7, 0.3));

        agregarEfimero(
                new Disparo(400.0, 540.0, -4.0));
    }

    private void agregarEstrellas() {

        for (int i = 0; i < 30; i++) {

            double x =
                    (i * 137.0) % Configuracion.ANCHO_PANTALLA;

            double y =
                    (i * 83.0 + 29.0)
                    % Configuracion.ALTO_PANTALLA;

            juego.agregar(
                    new Estrella(
                            x,
                            y,
                            Configuracion.VELOCIDAD_ESTRELLA));
        }
    }

    private void agregarEfimero(GameObject objeto) {
        juego.agregar(objeto);
        objetosEfimeros.add(objeto);
    }

    @Override
    public void update() {

        if (input().isKeyPressed(Key.ESCAPE)) {
            stop();
            return;
        }

        nave.controlar(
                input().isKeyDown(Key.LEFT)
                        || input().isKeyDown(Key.A),

                input().isKeyDown(Key.RIGHT)
                        || input().isKeyDown(Key.D),

                input().isKeyDown(Key.UP)
                        || input().isKeyDown(Key.W),

                input().isKeyDown(Key.DOWN)
                        || input().isKeyDown(Key.S));

        nave.update();
        juego.update();

        Iterator<GameObject> iterador =
                objetosEfimeros.iterator();

        while (iterador.hasNext()) {

            GameObject objeto = iterador.next();

            if (objeto instanceof Efimero efimero
                    && efimero.debeDesaparecer()) {

                juego.retirarSiDebeDesaparecer(objeto);
                iterador.remove();
            }
        }
    }

    @Override
    public void draw(GameCanvas canvas) {

        // 1. Fondo.
        fondo.dibujar(canvas);

        // 2. Entidades del mundo.
        juego.draw(canvas);

        // 3. Nave del jugador.
        nave.draw(canvas);

        // 4. Interfaz.
        canvas.setColor(Color.WHITE);

        canvas.drawText(
                "CONTROLES: A/D o ←/→ girar | W/↑ acelerar | S/↓ reversa | ESC salir",
                16,
                28,
                14);

        canvas.drawText(
                String.format(
                        java.util.Locale.ROOT,
                        "ANGULO: %.1f° | VELOCIDAD: %.2f px/frame | VELOCIDAD ANGULAR: %.2f°/frame",
                        nave.anguloGrados(),
                        Math.hypot(nave.velocidadX(), nave.velocidadY()),
                        nave.velocidadAngular()),
                16,
                52,
                14);

        canvas.drawText(
                "ENTIDADES DE DEMOSTRACION: " + juego.cantidad(),
                16,
                76,
                14);
    }

    public static void main(String[] args) {
        new GameMain().run();
    }
}