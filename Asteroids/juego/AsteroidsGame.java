package juego;

import gamelab.core.Game;
import gamelab.geometry.Collision;
import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;
import gamelab.input.Key;

import juego.config.Configuracion;
import juego.entidades.Asteroide;
import juego.entidades.CajaAmetralladora;
import juego.entidades.ContenedorPowerUps;
import juego.entidades.Disparo;
import juego.entidades.EstrellaVida;
import juego.entidades.Nave;
import juego.entidades.PowerUp;
import juego.entidades.TamanoAsteroide;
import juego.recursos.CargadorDeSprites;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Práctica 6:
 * Locale, expresiones regulares, generación concurrente
 * de PowerUps y sincronización mediante un buzón.
 *
 * Parte 3:
 * Multiplicador de racha (combo) y ranking por eficiencia.
 */
public final class AsteroidsGame extends Game {

    private static final String CALLSIGN_JUGADOR =
            "JUG-01";

    private static final Path ARCHIVO_RECORDS =
            Path.of("records.csv");

    private static final Path ARCHIVO_CONFIGURACION =
            Path.of("config.txt");

    private static final long INTERVALO_GENERADOR_MS =
            4000L;

    private final CargadorDeSprites cargador =
            new CargadorDeSprites();

    private final List<Disparo> disparos =
            new ArrayList<>();

    private final List<Asteroide> asteroides =
            new ArrayList<>();

    private final ContenedorPowerUps<PowerUp> powerUps =
            new ContenedorPowerUps<>();

    private final BuzonEspacial buzon =
            new BuzonEspacial();

    private final Map<TamanoAsteroide, GameImage> spritesAsteroide =
            new EnumMap<>(TamanoAsteroide.class);

    private final RepositorioRankingArchivo repositorioRanking =
            new RepositorioRankingArchivo();

    private final Piloto piloto =
            new Piloto(CALLSIGN_JUGADOR);

    private TablaRanking ranking =
            new TablaRanking();

    private ConfiguracionJuego configuracion =
            ConfiguracionJuego.porDefecto();

    private GameImage fondo;
    private GameImage spriteNave;
    private GameImage spriteDisparo;
    private GameImage spriteDisparoAmetralladora;
    private GameImage spriteEstrella;
    private GameImage spriteArmaEspecial;

    private Nave nave;

    private GeneradorPowerUps generador;
    private Thread hiloGenerador;

    private int puntos;
    private int asteroidesDestruidos;
    private int disparosRealizados;

    // Parte 3: cantidad de asteroides destruidos consecutivamente
    // sin que la nave reciba un impacto.
    private int rachaSinDano;

    private int oleada = 1;

    private boolean recordRegistrado;

    public AsteroidsGame() {

        super(
                "Asteroids 2D",
                Configuracion.ANCHO_PANTALLA,
                Configuracion.ALTO_PANTALLA);
    }

    @Override
    public void start() {

        cargarConfiguracion();
        cargarRanking();
        cargarSprites();

        nave = new Nave(
                Configuracion.ANCHO_PANTALLA / 2.0,
                Configuracion.ALTO_PANTALLA / 2.0,
                spriteNave,
                configuracion.vidasIniciales());

        // Mantener la configuración introducida en la práctica 5.
        nave.equiparAmetralladora(
                configuracion.municionAmetralladora());

        iniciarOleadaInicial();

        // Crear y arrancar el productor concurrente.
        generador = new GeneradorPowerUps(
                buzon,
                spriteEstrella,
                spriteArmaEspecial,
                INTERVALO_GENERADOR_MS);

        hiloGenerador = new Thread(
                generador,
                "generador-powerups");

        // El hilo daemon no impide cerrar la aplicación.
        hiloGenerador.setDaemon(true);

        // Inicia un hilo nuevo; no invocar run() directamente.
        hiloGenerador.start();
    }

    /**
     * Carga config.txt o utiliza los valores predeterminados.
     */
    private void cargarConfiguracion() {

        try {

            configuracion =
                    ConfiguracionJuego.cargar(
                            ARCHIVO_CONFIGURACION);

        } catch (IOException error) {

            System.err.println(
                    "No se pudo cargar config.txt: "
                            + error.getMessage());

            configuracion =
                    ConfiguracionJuego.porDefecto();
        }
    }

    /**
     * Recupera el ranking persistido.
     */
    private void cargarRanking() {

        try {

            ranking = repositorioRanking.cargar(
                    ARCHIVO_RECORDS);

        } catch (IOException error) {

            System.err.println(
                    "No se pudo cargar records.csv: "
                            + error.getMessage());

            ranking = new TablaRanking();
        }
    }

    /**
     * Carga los recursos gráficos.
     */
    private void cargarSprites() {

        fondo = cargador.cargarDecorativo(
                "/images/fondo.png");

        if (fondo == null) {
            System.err.println(
                    "No se pudo cargar el fondo; se utilizará fondo negro.");
        }

        spriteNave = cargador.cargarEsencial(
                "/images/nave.png",
                "la nave del jugador");

        spriteDisparo = cargador.cargarEsencial(
                "/images/disparo.png",
                "el proyectil normal");

        spriteDisparoAmetralladora = cargador.cargarEsencial(
                "/images/disparo-ametralladora.png",
                "el proyectil de la ametralladora");

        spriteEstrella = cargador.cargarEsencial(
                "/images/estrella.png",
                "la estrella de vida");

        spriteArmaEspecial = cargador.cargarEsencial(
                "/images/arma-especial.png",
                "la caja de ametralladora");

        spritesAsteroide.put(
                TamanoAsteroide.GRANDE,
                cargador.cargarEsencial(
                        "/images/asteroide-grande.png",
                        "el asteroide grande"));

        spritesAsteroide.put(
                TamanoAsteroide.MEDIANO,
                cargador.cargarEsencial(
                        "/images/asteroide-mediano.png",
                        "el asteroide mediano"));

        spritesAsteroide.put(
                TamanoAsteroide.PEQUENO,
                cargador.cargarEsencial(
                        "/images/asteroide-pequeno.png",
                        "el asteroide pequeño"));
    }

    /**
     * Genera la oleada inicial configurada y los primeros PowerUps.
     */
    private void iniciarOleadaInicial() {

        oleada = 1;

        asteroides.addAll(
                Asteroide.crearOleadaConCantidad(
                        configuracion.asteroidesIniciales(),
                        spritesAsteroide.get(TamanoAsteroide.GRANDE)));

        powerUps.agregar(
                new EstrellaVida(
                        220.0,
                        300.0,
                        spriteEstrella));

        powerUps.agregar(
                new CajaAmetralladora(
                        580.0,
                        300.0,
                        spriteArmaEspecial));
    }

    /**
     * Solicita que el generador termine.
     */
    private void detenerGenerador() {

        if (generador != null) {
            generador.detener();
        }

        if (hiloGenerador != null) {
            hiloGenerador.interrupt();
        }
    }

    /**
     * Transfiere los objetos depositados al contenedor del juego.
     *
     * Este método solamente se ejecuta desde el hilo principal.
     */
    private void recibirPowerUpsPendientes() {

        List<PowerUp> recibidos =
                buzon.extraerPendientes();

        for (PowerUp recibido : recibidos) {
            powerUps.agregar(recibido);
        }
    }

    /**
     * Calcula el multiplicador de acuerdo con la racha actual.
     *
     * Cada tres asteroides destruidos consecutivamente sin recibir
     * daño aumenta el multiplicador en una unidad.
     *
     * El multiplicador máximo es x4.
     */
    private int calcularMultiplicador() {

        return Math.min(
                4,
                1 + (rachaSinDano / 3));
    }

    @Override
    public void update() {

        if (input().isKeyPressed(Key.ESCAPE)) {

            detenerGenerador();

            stop();

            return;
        }

        // Al perder todas las vidas se detiene el productor.
        if (nave.vidas() <= 0) {

            detenerGenerador();

            registrarResultadoFinal();

            return;
        }

        // Transferencia segura del buzón al contenedor principal.
        recibirPowerUpsPendientes();

        // Controles del jugador.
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

        // Disparo normal por pulsación y ametralladora al mantener SPACE.
        Disparo nuevo = nave.intentarDisparar(
                input().isKeyPressed(Key.SPACE),
                input().isKeyDown(Key.SPACE),
                spriteDisparo,
                spriteDisparoAmetralladora);

        if (nuevo != null) {

            disparos.add(nuevo);

            disparosRealizados++;
        }

        // PowerUps: actualizar y recolectar.
        powerUps.updateAll();

        powerUps.recolectarColisiones(nave);

        actualizarDisparos();

        for (Asteroide asteroide : asteroides) {
            asteroide.update();
        }

        procesarRebotesEntreAsteroides();

        procesarColisionNaveAsteroides();

        procesarImpactosDisparos();

        // Comprobar Game Over dentro del mismo ciclo si hubo un impacto fatal.
        if (nave.vidas() <= 0) {

            detenerGenerador();

            registrarResultadoFinal();

            return;
        }

        // Avanzar de oleada cuando ya no hay asteroides.
        int siguienteOleada =
                Asteroide.avanzarOleadaSiVacia(
                        oleada,
                        asteroides,
                        spritesAsteroide.get(TamanoAsteroide.GRANDE));

        if (siguienteOleada != oleada) {

            oleada = siguienteOleada;

            powerUps.agregar(
                    new EstrellaVida(
                            220.0,
                            300.0,
                            spriteEstrella));
        }
    }

    /**
     * Actualiza los disparos y elimina los que salen de la pantalla.
     */
    private void actualizarDisparos() {

        Iterator<Disparo> iterador =
                disparos.iterator();

        while (iterador.hasNext()) {

            Disparo disparo = iterador.next();

            disparo.update();

            if (disparo.debeDesaparecer()) {
                iterador.remove();
            }
        }
    }

    /**
     * Resuelve los choques entre pares únicos de asteroides.
     */
    private void procesarRebotesEntreAsteroides() {

        for (int i = 0; i < asteroides.size(); i++) {

            for (int j = i + 1; j < asteroides.size(); j++) {

                Asteroide a = asteroides.get(i);
                Asteroide b = asteroides.get(j);

                if (Collision.overlaps(
                        a.circulo(),
                        b.circulo())) {

                    FisicaEspacial.rebotarAsteroides(a, b);
                }
            }
        }
    }

    /**
     * Resuelve las colisiones entre nave y asteroides.
     */
    private void procesarColisionNaveAsteroides() {

        if (nave.tieneEscudo()) {
            return;
        }

        for (Asteroide asteroide : asteroides) {

            if (Collision.overlaps(
                    nave.circulo(),
                    asteroide.circulo())) {

                if (nave.recibirImpacto()) {

                    // Un impacto real rompe la racha.
                    rachaSinDano = 0;

                    break;
                }
            }
        }
    }

    /**
     * Gestiona los impactos de disparos y la fragmentación.
     */
    private void procesarImpactosDisparos() {

        List<Asteroide> nuevosFragmentos =
                new ArrayList<>();

        Iterator<Disparo> itDisparo =
                disparos.iterator();

        while (itDisparo.hasNext()) {

            Disparo disparo = itDisparo.next();

            Iterator<Asteroide> itAsteroide =
                    asteroides.iterator();

            while (itAsteroide.hasNext()) {

                Asteroide asteroide = itAsteroide.next();

                if (Collision.overlaps(
                        disparo.circulo(),
                        asteroide.circulo())) {

                    itDisparo.remove();

                    itAsteroide.remove();

                    // La racha aumenta antes de calcular el multiplicador.
                    rachaSinDano++;

                    int multiplicador = calcularMultiplicador();

                    // Los puntos dependen del tamaño y del combo actual.
                    puntos += asteroide.tamano().puntos()
                            * multiplicador;

                    asteroidesDestruidos++;

                    nuevosFragmentos.addAll(
                            asteroide.dividirPorImpacto(
                                    disparo,
                                    spritesAsteroide));

                    break;
                }
            }
        }

        asteroides.addAll(nuevosFragmentos);
    }

    /**
     * Calcula la precisión como porcentaje de asteroides destruidos
     * respecto al total de proyectiles realizados.
     */
    private double calcularPrecision() {

        if (disparosRealizados <= 0) {
            return 0.0;
        }

        return Math.min(
                100.0,
                asteroidesDestruidos * 100.0 / disparosRealizados);
    }

    /**
     * Guarda el resultado final una sola vez.
     */
    private void registrarResultadoFinal() {

        if (recordRegistrado) {
            return;
        }

        String callsign =
                piloto.callsign();

        if (!ValidadorPiloto.esCallsignValido(callsign)) {
            callsign = CALLSIGN_JUGADOR;
        }

        ranking.registrar(
                new RegistroPuntuacion(
                        callsign,
                        puntos,
                        asteroidesDestruidos));

        try {

            repositorioRanking.guardar(
                    ARCHIVO_RECORDS,
                    ranking);

        } catch (IOException error) {

            System.err.println(
                    "No se pudo guardar records.csv: "
                            + error.getMessage());
        }

        recordRegistrado = true;
    }

    @Override
    public void draw(GameCanvas canvas) {

        canvas.clear(Color.BLACK);

        if (fondo != null) {

            canvas.drawImage(
                    fondo,
                    0.0,
                    0.0,
                    Configuracion.ANCHO_PANTALLA,
                    Configuracion.ALTO_PANTALLA);
        }

        powerUps.drawAll(canvas);

        for (Disparo disparo : disparos) {
            disparo.draw(canvas);
        }

        for (Asteroide asteroide : asteroides) {
            asteroide.draw(canvas);
        }

        if (nave.vidas() > 0) {
            nave.draw(canvas);
        }

        canvas.setColor(Color.WHITE);

        canvas.drawText(
                String.format(
                        Locale.US,
                        "VIDAS: %d | MUNICION: %d | OLEADA: %d",
                        nave.vidas(),
                        nave.municionEspecial(),
                        oleada),
                16,
                28,
                16);

        String resumen =
                FormateadorMarcador.formatearResumen(
                        Locale.US,
                        piloto.callsign(),
                        puntos,
                        calcularPrecision());

        canvas.drawText(
                resumen,
                16,
                52,
                14);

        canvas.drawText(
                String.format(
                        Locale.US,
                        "ASTEROIDES: %d | DESTRUIDOS: %d | POWER-UPS GENERADOS: %d",
                        asteroides.size(),
                        asteroidesDestruidos,
                        buzon.totalDepositados()),
                16,
                76,
                13);

        // Mostrar el combo actual en el HUD.
        int multiplicador = calcularMultiplicador();

        canvas.setColor(
                multiplicador > 1
                        ? Color.YELLOW
                        : Color.WHITE);

        canvas.drawText(
                "COMBO: x" + multiplicador,
                16,
                100,
                16);

        if (nave.vidas() <= 0) {

            canvas.setColor(Color.YELLOW);

            canvas.drawText(
                    "GAME OVER",
                    250,
                    160,
                    22);

            canvas.drawText(
                    "TOP 5 POR EFICIENCIA",
                    230,
                    200,
                    18);

            // Usar el comparador de eficiencia de la práctica 2.
            List<RegistroPuntuacion> mejores =
                    ranking.topOrdenadoPor(
                            RegistroPuntuacion.POR_EFICIENCIA,
                            5);

            for (int i = 0; i < mejores.size(); i++) {

                canvas.drawText(
                        (i + 1) + ". " + mejores.get(i),
                        230,
                        235 + i * 28,
                        16);
            }

        } else {

            canvas.setColor(Color.WHITE);

            canvas.drawText(
                    "WASD / FLECHAS: mover | SPACE: disparar | ESC: salir",
                    16,
                    124,
                    13);
        }
    }

    public static void main(String[] args) {
        new AsteroidsGame().run();
    }
}
