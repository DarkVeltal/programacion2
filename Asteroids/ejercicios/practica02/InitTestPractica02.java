package ejercicios.practica02;

import juego.FisicaEspacial;
import juego.Piloto;
import juego.entidades.Asteroide;
import juego.entidades.Disparo;
import juego.entidades.Nave;
import juego.entidades.TamanoAsteroide;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Verificador TDD de los siete ciclos de la Práctica 2.
 * No necesita abrir una ventana gráfica.
 */
public final class InitTestPractica02 {

    private static final double EPSILON = 1e-4;

    private static int verdes;

    private static final Map<
            TamanoAsteroide,
            gamelab.graphics.GameImage> SPRITES = crearMapaSprites();

    private InitTestPractica02() { }

    private static Map<
            TamanoAsteroide,
            gamelab.graphics.GameImage> crearMapaSprites() {

        /*
         * Las pruebas comprueban física y colecciones,
         * no renderizado; por eso usan sprites null.
         */
        Map<TamanoAsteroide, gamelab.graphics.GameImage> sprites =
                new EnumMap<>(TamanoAsteroide.class);

        for (TamanoAsteroide tamano : TamanoAsteroide.values()) {
            sprites.put(tamano, null);
        }

        return sprites;
    }

    public static void main(String[] args) {

        System.out.println(
                "=== Tablero INIT-TEST - Práctica 2 ===");

        ejecutarPaso(
                "Paso 1: Nave.crearDisparoDesdePunta posiciona y orienta el proyectil",
                InitTestPractica02::probarCreacionDisparo);

        ejecutarPaso(
                "Paso 2: Disparo avanza con MRU y detecta cuándo debe desaparecer",
                InitTestPractica02::probarCicloDisparo);

        ejecutarPaso(
                "Paso 3: Asteroide envuelve toroidalmente según su radio",
                InitTestPractica02::probarEnvolturaAsteroide);

        ejecutarPaso(
                "Paso 4: crearOleadaInicial genera asteroides GRANDES en zonas seguras",
                InitTestPractica02::probarOleadaInicial);

        ejecutarPaso(
                "Paso 5: Asteroide Grande se divide en 3 Medianos (+45, +180, -45 deg)",
                InitTestPractica02::probarFragmentacionGrande);

        ejecutarPaso(
                "Paso 6: Asteroide Mediano se divide en 2 Pequeños; Pequeño desaparece",
                InitTestPractica02::probarFragmentacionMedianaYPequena);

        ejecutarPaso(
                "Paso 7: Piloto.equals y hashCode deduplican en Set y Map",
                InitTestPractica02::probarIdentidadPiloto);

        System.out.println("----------------------------------------");

        System.out.println(
                "Resumen TDD: " + verdes + "/7 pasos en VERDE.");

        if (verdes == 7) {
            System.out.println("PASS: Práctica 2 verificada.");
        } else {
            System.out.println(
                    "Siguiente acción: corrige el primer paso marcado en ROJO y vuelve a ejecutar.");

            System.exit(1);
        }
    }

    private static void probarCreacionDisparo() {

        Nave nave = new Nave(400.0, 300.0);

        Disparo arriba =
                nave.crearDisparoDesdePunta(null);

        assertCerca(
                400.0,
                arriba.x(),
                "Punta X al apuntar a 0 grados");

        assertCerca(
                300.0 - Nave.RADIO,
                arriba.y(),
                "Punta Y al apuntar a 0 grados");

        assertCerca(
                0.0,
                arriba.velocidadX(),
                "Velocidad X del proyectil a 0 grados");

        assertCerca(
                -Disparo.RAPIDEZ_ESTANDAR,
                arriba.velocidadY(),
                "Velocidad Y del proyectil a 0 grados");

        for (int i = 0; i < 10; i++) {
            nave.aplicarPropulsores(
                    false,
                    true,
                    false,
                    false);
        }

        Disparo girado =
                nave.crearDisparoDesdePunta(null);

        double[] direccion =
                FisicaEspacial.vectorDireccion(
                        nave.anguloGrados());

        assertCerca(
                400.0 + direccion[0] * Nave.RADIO,
                girado.x(),
                "Punta X con nave girada");

        assertCerca(
                300.0 + direccion[1] * Nave.RADIO,
                girado.y(),
                "Punta Y con nave girada");

        assertCerca(
                direccion[0] * Disparo.RAPIDEZ_ESTANDAR,
                girado.velocidadX(),
                "Velocidad X con nave girada");

        assertCerca(
                direccion[1] * Disparo.RAPIDEZ_ESTANDAR,
                girado.velocidadY(),
                "Velocidad Y con nave girada");
    }

    private static void probarCicloDisparo() {

        Disparo disparo = new Disparo(
                400.0,
                300.0,
                0.0,
                -9.0,
                4.0,
                null);

        disparo.update();

        assertCerca(
                291.0,
                disparo.y(),
                "MRU: Y debe avanzar a 291");

        exigir(
                !disparo.debeDesaparecer(),
                "No debe desaparecer en el centro de la pantalla.");

        Disparo arriba = new Disparo(
                400.0,
                -10.0,
                0.0,
                -9.0,
                4.0,
                null);

        exigir(
                arriba.debeDesaparecer(),
                "Debe desaparecer cuando ya salió por arriba.");

        Disparo derecha = new Disparo(
                810.0,
                300.0,
                9.0,
                0.0,
                4.0,
                null);

        exigir(
                derecha.debeDesaparecer(),
                "Debe desaparecer cuando ya salió por la derecha.");
    }

    private static void probarEnvolturaAsteroide() {

        Asteroide grande = new Asteroide(
                840.0,
                300.0,
                2.0,
                0.0,
                TamanoAsteroide.GRANDE,
                SPRITES.get(TamanoAsteroide.GRANDE));

        grande.update();

        assertCerca(
                0.0,
                grande.x(),
                "El asteroide GRANDE debe reaparecer en x=0.");

        Asteroide pequeno = new Asteroide(
                -13.0,
                300.0,
                -1.0,
                0.0,
                TamanoAsteroide.PEQUENO,
                SPRITES.get(TamanoAsteroide.PEQUENO));

        pequeno.update();

        assertCerca(
                800.0,
                pequeno.x(),
                "El asteroide PEQUEÑO debe reaparecer en x=800.");
    }

    private static void probarOleadaInicial() {

        List<Asteroide> oleada =
                Asteroide.crearOleadaInicial(4, SPRITES);

        exigir(
                oleada.size() == 4,
                "La oleada debe contener exactamente 4 asteroides; obtuvo "
                        + oleada.size());

        for (int i = 0; i < oleada.size(); i++) {

            Asteroide asteroide = oleada.get(i);

            exigir(
                    asteroide.tamano() == TamanoAsteroide.GRANDE,
                    "Todos los asteroides iniciales deben ser GRANDES.");

            double distancia = Math.hypot(
                    asteroide.x() - 400.0,
                    asteroide.y() - 300.0);

            exigir(
                    distancia >= 150.0,
                    "Asteroide " + i
                            + " nació dentro de la zona de seguridad: "
                            + distancia);

            exigir(
                    Math.hypot(
                            asteroide.velocidadX(),
                            asteroide.velocidadY()) > 0.05,
                    "Cada asteroide debe tener velocidad inicial no nula.");
        }
    }

    private static void probarFragmentacionGrande() {

        Disparo disparo = new Disparo(
                400.0,
                300.0,
                0.0,
                -9.0,
                4.0,
                null);

        Asteroide grande = new Asteroide(
                400.0,
                300.0,
                1.0,
                -1.5,
                TamanoAsteroide.GRANDE,
                SPRITES.get(TamanoAsteroide.GRANDE));

        List<Asteroide> medianos =
                grande.dividirPorImpacto(disparo, SPRITES);

        exigir(
                medianos.size() == 3,
                "Grande debe dividirse en 3 medianos; obtuvo "
                        + medianos.size());

        assertAngulo(45.0, medianos.get(0));
        assertAngulo(180.0, medianos.get(1));
        assertAngulo(315.0, medianos.get(2));

        for (Asteroide mediano : medianos) {

            double distancia = Math.hypot(
                    mediano.x() - grande.x(),
                    mediano.y() - grande.y());

            exigir(
                    distancia >= TamanoAsteroide.MEDIANO.radio()
                            * 1.15 - EPSILON,
                    "El fragmento mediano no respeta la separación radial anti-traslape.");

            double rapidez = Math.hypot(
                    mediano.velocidadX(),
                    mediano.velocidadY());

            exigir(
                    rapidez >= 1.8 - EPSILON,
                    "La rapidez de un fragmento no puede ser menor a 1.8 px/frame.");
        }
    }

    private static void probarFragmentacionMedianaYPequena() {

        Disparo disparo = new Disparo(
                400.0,
                300.0,
                0.0,
                -9.0,
                4.0,
                null);

        Asteroide mediano = new Asteroide(
                400.0,
                300.0,
                1.0,
                -1.5,
                TamanoAsteroide.MEDIANO,
                SPRITES.get(TamanoAsteroide.MEDIANO));

        List<Asteroide> pequenos =
                mediano.dividirPorImpacto(disparo, SPRITES);

        exigir(
                pequenos.size() == 2,
                "Mediano debe dividirse en 2 pequeños; obtuvo "
                        + pequenos.size());

        assertAngulo(60.0, pequenos.get(0));
        assertAngulo(300.0, pequenos.get(1));

        double distancia = Math.hypot(
                pequenos.get(0).x() - mediano.x(),
                pequenos.get(0).y() - mediano.y());

        exigir(
                distancia >= TamanoAsteroide.PEQUENO.radio()
                        * 1.15 - EPSILON,
                "El fragmento pequeño no respeta la separación radial anti-traslape.");

        List<Asteroide> nada =
                pequenos.get(0).dividirPorImpacto(disparo, SPRITES);

        exigir(
                nada.isEmpty(),
                "Un asteroide PEQUEÑO no debe producir fragmentos.");
    }

    private static void probarIdentidadPiloto() {

        Piloto original =
                new Piloto("HAL-01", "Ana");

        Piloto duplicado =
                new Piloto(" hal-01 ", "Otra persona");

        Set<Piloto> pilotos = new HashSet<>();

        pilotos.add(original);
        pilotos.add(duplicado);

        exigir(
                pilotos.size() == 1,
                "Set<Piloto> no deduplicó por callsign; tamaño: "
                        + pilotos.size());

        exigir(
                original.equals(duplicado),
                "Pilotos con el mismo callsign deben ser iguales.");

        exigir(
                original.hashCode() == duplicado.hashCode(),
                "Pilotos iguales deben tener el mismo hashCode.");

        Map<Piloto, Integer> puntuaciones =
                new HashMap<>();

        puntuaciones.put(original, 120);

        exigir(
                puntuaciones.get(duplicado) == 120,
                "Map debe reconocer otra instancia con el mismo callsign como la misma clave.");
    }

    private static void ejecutarPaso(
        String titulo,
        Runnable prueba) {

    try {

        prueba.run();

        verdes++;

        System.out.println("[VERDE] " + titulo);

    } catch (Throwable fallo) {

        System.out.println("[ROJO]  " + titulo);

        System.out.println(
                "        -> " + fallo.getMessage());
    }
}

    private static void assertAngulo(
            double esperado,
            Asteroide asteroide) {

        double angulo =
                FisicaEspacial.anguloDeVector(
                        asteroide.velocidadX(),
                        asteroide.velocidadY());

        assertCerca(
                esperado,
                angulo,
                "Ángulo de trayectoria del fragmento");
    }

    private static void assertCerca(
            double esperado,
            double real,
            String mensaje) {

        if (Math.abs(esperado - real) > EPSILON) {
            throw new AssertionError(
                    mensaje
                            + " | esperado: "
                            + esperado
                            + ", obtenido: "
                            + real);
        }
    }

    private static void exigir(
            boolean condicion,
            String mensaje) {

        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }
}