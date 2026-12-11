package ejercicios.practica03;

import gamelab.geometry.Collision;

import juego.FisicaEspacial;
import juego.entidades.Asteroide;
import juego.entidades.Nave;
import juego.entidades.TamanoAsteroide;

/**
 * Verificador TDD de la Práctica 3.
 *
 * Comprueba choques elásticos 2D, masas, separación anti-traslape,
 * conservación de energía, vidas y escudo temporal.
 */
public final class InitTestPractica03 {

    private static final double EPSILON = 1e-4;

    private InitTestPractica03() {
    }

    public static void main(String[] args) {

        System.out.println(
                "=== Tablero INIT-TEST - Práctica 3 ===");

        int verdes = 0;
        int total = 8;

        // =====================================================
        // PASO 1: Choque frontal entre masas iguales.
        // =====================================================

        if (ejecutarPaso(
                "Paso 1: Choque elástico frontal entre masas iguales",
                () -> {

                    Asteroide a1 = new Asteroide(
                            100.0, 200.0,
                            3.0, 0.0,
                            TamanoAsteroide.GRANDE,
                            null);

                    Asteroide a2 = new Asteroide(
                            170.0, 200.0,
                            -2.0, 0.0,
                            TamanoAsteroide.GRANDE,
                            null);

                    FisicaEspacial.rebotarAsteroides(a1, a2);

                    assertCerca(
                            -2.0,
                            a1.velocidadX(),
                            "a1 debe adoptar la velocidad de a2");

                    assertCerca(
                            3.0,
                            a2.velocidadX(),
                            "a2 debe adoptar la velocidad de a1");

                    assertCerca(
                            0.0,
                            a1.velocidadY(),
                            "La componente Y de a1 no debe cambiar");

                    assertCerca(
                            0.0,
                            a2.velocidadY(),
                            "La componente Y de a2 no debe cambiar");
                })) {

            verdes++;
        }

        // =====================================================
        // PASO 2: Choques entre masas desiguales.
        // =====================================================

        if (ejecutarPaso(
                "Paso 2: Choque elástico frontal entre masas desiguales",
                () -> {

                    Asteroide grande = new Asteroide(
                            100.0, 200.0,
                            2.0, 0.0,
                            TamanoAsteroide.GRANDE,
                            null);

                    Asteroide pequeno = new Asteroide(
                            146.0, 200.0,
                            -3.0, 0.0,
                            TamanoAsteroide.PEQUENO,
                            null);

                    FisicaEspacial.rebotarAsteroides(
                            grande,
                            pequeno);

                    assertCerca(
                            0.0,
                            grande.velocidadX(),
                            "Grande contra pequeño: vxG debe ser 0");

                    assertCerca(
                            5.0,
                            pequeno.velocidadX(),
                            "Grande contra pequeño: vxP debe ser 5");

                    Asteroide grande2 = new Asteroide(
                            100.0, 200.0,
                            3.0, 0.0,
                            TamanoAsteroide.GRANDE,
                            null);

                    Asteroide mediano = new Asteroide(
                            155.0, 200.0,
                            -3.0, 0.0,
                            TamanoAsteroide.MEDIANO,
                            null);

                    FisicaEspacial.rebotarAsteroides(
                            grande2,
                            mediano);

                    assertCerca(
                            -1.0,
                            grande2.velocidadX(),
                            "Grande contra mediano: vxG debe ser -1");

                    assertCerca(
                            5.0,
                            mediano.velocidadX(),
                            "Grande contra mediano: vxM debe ser 5");
                })) {

            verdes++;
        }

        // =====================================================
        // PASO 3: Separación geométrica y distancia cero.
        // =====================================================

        if (ejecutarPaso(
                "Paso 3: Separación posicional anti-traslape y salvaguarda d=0",
                () -> {

                    Asteroide grande = new Asteroide(
                            100.0, 200.0,
                            1.0, 0.0,
                            TamanoAsteroide.GRANDE,
                            null);

                    Asteroide pequeno = new Asteroide(
                            140.0, 200.0,
                            -1.0, 0.0,
                            TamanoAsteroide.PEQUENO,
                            null);

                    FisicaEspacial.rebotarAsteroides(
                            grande,
                            pequeno);

                    assertCerca(
                            98.4,
                            grande.x(),
                            "El asteroide grande debe desplazarse 1.6 px");

                    assertCerca(
                            146.4,
                            pequeno.x(),
                            "El asteroide pequeño debe desplazarse 6.4 px");

                    double distanciaFinal = Math.hypot(
                            pequeno.x() - grande.x(),
                            pequeno.y() - grande.y());

                    if (distanciaFinal
                            < grande.radio() + pequeno.radio() - EPSILON) {

                        throw new AssertionError(
                                "Los asteroides todavía presentan traslape.");
                    }

                    // Caso especial: los centros coinciden.
                    Asteroide c1 = new Asteroide(
                            300.0, 300.0,
                            1.0, 0.0,
                            TamanoAsteroide.PEQUENO,
                            null);

                    Asteroide c2 = new Asteroide(
                            300.0, 300.0,
                            -1.0, 0.0,
                            TamanoAsteroide.PEQUENO,
                            null);

                    FisicaEspacial.rebotarAsteroides(c1, c2);

                    exigirFinito(c1.x(), "x de c1");
                    exigirFinito(c1.y(), "y de c1");
                    exigirFinito(c2.x(), "x de c2");
                    exigirFinito(c2.y(), "y de c2");

                    exigirFinito(
                            c1.velocidadX(),
                            "velocidad X de c1");

                    exigirFinito(
                            c2.velocidadX(),
                            "velocidad X de c2");
                })) {

            verdes++;
        }

        // =====================================================
        // PASO 4: Condición de alejamiento.
        // =====================================================

        if (ejecutarPaso(
                "Paso 4: Condición de alejamiento vn <= 0",
                () -> {

                    Asteroide a = new Asteroide(
                            100.0, 200.0,
                            -2.0, 0.0,
                            TamanoAsteroide.MEDIANO,
                            null);

                    Asteroide b = new Asteroide(
                            130.0, 200.0,
                            3.0, 0.0,
                            TamanoAsteroide.MEDIANO,
                            null);

                    FisicaEspacial.rebotarAsteroides(a, b);

                    assertCerca(
                            -2.0,
                            a.velocidadX(),
                            "La velocidad de a no debe cambiar");

                    assertCerca(
                            3.0,
                            b.velocidadX(),
                            "La velocidad de b no debe cambiar");

                    double distanciaFinal = Math.hypot(
                            b.x() - a.x(),
                            b.y() - a.y());

                    if (distanciaFinal
                            < a.radio() + b.radio() - EPSILON) {

                        throw new AssertionError(
                                "Debe corregirse el traslape aunque se alejen.");
                    }
                })) {

            verdes++;
        }

        // =====================================================
        // PASO 5: Choque oblicuo y conservación de energía.
        // =====================================================

        if (ejecutarPaso(
                "Paso 5: Choque oblicuo 2D y conservación de energía cinética",
                () -> {

                    Asteroide a = new Asteroide(
                            200.0, 200.0,
                            2.0, 1.0,
                            TamanoAsteroide.MEDIANO,
                            null);

                    Asteroide b = new Asteroide(
                            230.0, 230.0,
                            -1.0, -2.0,
                            TamanoAsteroide.MEDIANO,
                            null);

                    double energiaInicial =
                            energiaCinetica(a) + energiaCinetica(b);

                    double dx = b.x() - a.x();
                    double dy = b.y() - a.y();

                    double distancia = Math.hypot(dx, dy);

                    double nx = dx / distancia;
                    double ny = dy / distancia;

                    // Vector tangencial perpendicular a la normal.
                    double tx = -ny;
                    double ty = nx;

                    double vtAInicial =
                            a.velocidadX() * tx
                            + a.velocidadY() * ty;

                    double vtBInicial =
                            b.velocidadX() * tx
                            + b.velocidadY() * ty;

                    FisicaEspacial.rebotarAsteroides(a, b);

                    assertCerca(
                            -1.0,
                            a.velocidadX(),
                            "Velocidad X final de A");

                    assertCerca(
                            -2.0,
                            a.velocidadY(),
                            "Velocidad Y final de A");

                    assertCerca(
                            2.0,
                            b.velocidadX(),
                            "Velocidad X final de B");

                    assertCerca(
                            1.0,
                            b.velocidadY(),
                            "Velocidad Y final de B");

                    double energiaFinal =
                            energiaCinetica(a) + energiaCinetica(b);

                    assertCerca(
                            energiaInicial,
                            energiaFinal,
                            "La energía cinética total debe conservarse");

                    double vtAFinal =
                            a.velocidadX() * tx
                            + a.velocidadY() * ty;

                    double vtBFinal =
                            b.velocidadX() * tx
                            + b.velocidadY() * ty;

                    assertCerca(
                            vtAInicial,
                            vtAFinal,
                            "La velocidad tangencial de A debe conservarse");

                    assertCerca(
                            vtBInicial,
                            vtBFinal,
                            "La velocidad tangencial de B debe conservarse");
                })) {

            verdes++;
        }

        // =====================================================
        // PASO 6: Vidas y reinicio inercial.
        // =====================================================

        if (ejecutarPaso(
                "Paso 6: Vidas y reposicionamiento de la nave",
                () -> {

                    Nave nave = new Nave(100.0, 150.0);

                    nave.fijarVelocidad(4.5, -3.2);

                    exigir(
                            nave.vidas() == 3,
                            "La nave debe iniciar con 3 vidas.");

                    exigir(
                            !nave.tieneEscudo(),
                            "La nave no debe iniciar protegida.");

                    boolean impacto = nave.recibirImpacto();

                    exigir(
                            impacto,
                            "El primer impacto debe ser procesado.");

                    exigir(
                            nave.vidas() == 2,
                            "La nave debe quedarse con 2 vidas.");

                    assertCerca(
                            400.0,
                            nave.x(),
                            "La nave debe reaparecer en X=400");

                    assertCerca(
                            300.0,
                            nave.y(),
                            "La nave debe reaparecer en Y=300");

                    assertCerca(
                            0.0,
                            nave.velocidadX(),
                            "La velocidad lineal X debe reiniciarse");

                    assertCerca(
                            0.0,
                            nave.velocidadY(),
                            "La velocidad lineal Y debe reiniciarse");

                    assertCerca(
                            0.0,
                            nave.velocidadAngular(),
                            "La velocidad angular debe reiniciarse");

                    assertCerca(
                            0.0,
                            nave.anguloGrados(),
                            "La orientación debe reiniciarse");
                })) {

            verdes++;
        }

        // =====================================================
        // PASO 7: Duración del escudo.
        // =====================================================

        if (ejecutarPaso(
                "Paso 7: Escudo de inmunidad durante 180 frames",
                () -> {

                    Nave nave = new Nave(400.0, 300.0);

                    exigir(
                            nave.recibirImpacto(),
                            "El impacto inicial debe procesarse.");

                    exigir(
                            nave.tieneEscudo(),
                            "El escudo debe estar activo.");

                    exigir(
                            nave.framesEscudo() == 180,
                            "El escudo debe iniciar con 180 frames.");

                    boolean segundoImpacto =
                            nave.recibirImpacto();

                    exigir(
                            !segundoImpacto && nave.vidas() == 2,
                            "El escudo debe bloquear impactos consecutivos.");

                    for (int i = 0; i < 179; i++) {

                        nave.update();

                        exigir(
                                nave.tieneEscudo(),
                                "El escudo expiró antes de tiempo en el frame "
                                        + (i + 1));
                    }

                    nave.update();

                    exigir(
                            !nave.tieneEscudo(),
                            "El escudo debe expirar después de 180 frames.");

                    exigir(
                            nave.framesEscudo() == 0,
                            "El contador debe terminar en cero.");
                })) {

            verdes++;
        }

        // =====================================================
        // PASO 8: Integración geométrica nave-asteroide.
        // =====================================================

        if (ejecutarPaso(
                "Paso 8: Colisión Nave-Asteroide e inmunidad consecutiva",
                () -> {

                    Nave nave = new Nave(400.0, 300.0);

                    Asteroide asteroide = new Asteroide(
                            420.0, 300.0,
                            0.0, 0.0,
                            TamanoAsteroide.GRANDE,
                            null);

                    exigir(
                            Collision.overlaps(
                                    nave.circulo(),
                                    asteroide.circulo()),
                            "Los círculos deben estar solapados.");

                    boolean primerImpacto =
                            nave.recibirImpacto();

                    exigir(
                            primerImpacto,
                            "El primer impacto debe procesarse.");

                    exigir(
                            nave.tieneEscudo() && nave.vidas() == 2,
                            "El primer impacto debe activar el escudo.");

                    boolean segundoImpacto =
                            nave.recibirImpacto();

                    exigir(
                            !segundoImpacto && nave.vidas() == 2,
                            "El segundo impacto debe ser ignorado.");
                })) {

            verdes++;
        }

        // =====================================================
        // PRUEBAS EXTRA.
        // =====================================================

        System.out.println("--- Extra puntos ---");

        int extrasVerdes = 0;
        int extrasTotal = 3;

        // EXTRA 1: No hay colisión.
        if (ejecutarPaso(
                "Extra 1: Sin colisión no se altera ningún estado",
                () -> {

                    Asteroide a = new Asteroide(
                            100.0, 200.0,
                            2.0, 1.0,
                            TamanoAsteroide.GRANDE,
                            null);

                    Asteroide b = new Asteroide(
                            200.0, 200.0,
                            -3.0, -1.0,
                            TamanoAsteroide.GRANDE,
                            null);

                    double ax = a.x();
                    double ay = a.y();
                    double avx = a.velocidadX();
                    double avy = a.velocidadY();

                    double bx = b.x();
                    double by = b.y();
                    double bvx = b.velocidadX();
                    double bvy = b.velocidadY();

                    FisicaEspacial.rebotarAsteroides(a, b);

                    assertCerca(ax, a.x(), "Posición X de A");
                    assertCerca(ay, a.y(), "Posición Y de A");
                    assertCerca(avx, a.velocidadX(), "Velocidad X de A");
                    assertCerca(avy, a.velocidadY(), "Velocidad Y de A");

                    assertCerca(bx, b.x(), "Posición X de B");
                    assertCerca(by, b.y(), "Posición Y de B");
                    assertCerca(bvx, b.velocidadX(), "Velocidad X de B");
                    assertCerca(bvy, b.velocidadY(), "Velocidad Y de B");
                })) {

            extrasVerdes++;
        }

        // EXTRA 2: Game Over.
        if (ejecutarPaso(
                "Extra 2: Game Over al perder las tres vidas",
                () -> {

                    Nave nave = new Nave(100.0, 150.0);

                    // Perder las dos primeras vidas.
                    for (int impacto = 0; impacto < 2; impacto++) {

                        exigir(
                                nave.recibirImpacto(),
                                "El impacto " + (impacto + 1)
                                        + " debe producir daño.");

                        // Esperar a que expire el escudo.
                        for (int frame = 0;
                                frame < Nave.DURACION_ESCUDO;
                                frame++) {

                            nave.update();
                        }

                        exigir(
                                !nave.tieneEscudo(),
                                "El escudo debe haber expirado.");
                    }

                    // Perder la tercera vida.
                    exigir(
                            nave.recibirImpacto(),
                            "El tercer impacto debe producir daño.");

                    exigir(
                            nave.vidas() == 0,
                            "La nave debe quedarse sin vidas.");

                    // Intentar recibir un cuarto impacto.
                    boolean cuartoImpacto =
                            nave.recibirImpacto();

                    exigir(
                            !cuartoImpacto,
                            "Un cuarto impacto debe ser rechazado.");

                    exigir(
                            nave.vidas() == 0,
                            "Las vidas no pueden ser negativas.");
                })) {

            extrasVerdes++;
        }

        // EXTRA 3: Conservación del momento lineal.
        if (ejecutarPaso(
                "Extra 3: Conservación del momento lineal en choque oblicuo desigual",
                () -> {

                    Asteroide grande = new Asteroide(
                            200.0, 200.0,
                            2.0, 1.0,
                            TamanoAsteroide.GRANDE,
                            null);

                    Asteroide pequeno = new Asteroide(
                            230.0, 230.0,
                            -1.0, -2.0,
                            TamanoAsteroide.PEQUENO,
                            null);

                    double masaG = grande.masa();
                    double masaP = pequeno.masa();

                    double pxInicial =
                            masaG * grande.velocidadX()
                            + masaP * pequeno.velocidadX();

                    double pyInicial =
                            masaG * grande.velocidadY()
                            + masaP * pequeno.velocidadY();

                    FisicaEspacial.rebotarAsteroides(
                            grande,
                            pequeno);

                    double pxFinal =
                            masaG * grande.velocidadX()
                            + masaP * pequeno.velocidadX();

                    double pyFinal =
                            masaG * grande.velocidadY()
                            + masaP * pequeno.velocidadY();

                    assertCerca(
                            pxInicial,
                            pxFinal,
                            "Debe conservarse el momento lineal en X");

                    assertCerca(
                            pyInicial,
                            pyFinal,
                            "Debe conservarse el momento lineal en Y");
                })) {

            extrasVerdes++;
        }

        // =====================================================
        // RESUMEN.
        // =====================================================

        System.out.println("----------------------------------------");

        System.out.println(
                "Resumen TDD: " + verdes + "/" + total
                        + " pasos en VERDE.");

        System.out.println(
                "Extra puntos: " + extrasVerdes + "/"
                        + extrasTotal + " en VERDE.");

        if (verdes == total) {

            System.out.println(
                    "PASS: Práctica 3 verificada.");

        } else {

            System.out.println(
                    "FAIL: Hay pruebas principales pendientes.");

            System.exit(1);
        }

        if (extrasVerdes < extrasTotal) {
            System.out.println(
                    "Hay pruebas extra pendientes.");
        }
    }

    /**
     * Ejecuta una prueba aislada y muestra su resultado.
     */
    private static boolean ejecutarPaso(
            String titulo,
            Runnable prueba) {

        try {

            prueba.run();

            System.out.println("[VERDE] " + titulo);

            return true;

        } catch (Throwable fallo) {

            System.out.println("[ROJO]  " + titulo);

            System.out.println(
                    "        -> " + fallo.getMessage());

            return false;
        }
    }

    /** Calcula la energía cinética de un asteroide. */
    private static double energiaCinetica(Asteroide asteroide) {

        double rapidezCuadrada =
                asteroide.velocidadX() * asteroide.velocidadX()
                + asteroide.velocidadY() * asteroide.velocidadY();

        return 0.5 * asteroide.masa() * rapidezCuadrada;
    }

    /** Compara dos valores numéricos considerando la tolerancia. */
    private static void assertCerca(
            double esperado,
            double obtenido,
            String mensaje) {

        if (!Double.isFinite(obtenido)
                || Math.abs(esperado - obtenido) > EPSILON) {

            throw new AssertionError(
                    mensaje
                    + " | esperado: " + esperado
                    + ", obtenido: " + obtenido);
        }
    }

    /** Comprueba que un valor no sea NaN ni infinito. */
    private static void exigirFinito(
            double valor,
            String nombre) {

        if (!Double.isFinite(valor)) {
            throw new AssertionError(
                    nombre + " no debe ser NaN ni infinito.");
        }
    }

    /** Comprueba una condición lógica. */
    private static void exigir(
            boolean condicion,
            String mensaje) {

        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }
}