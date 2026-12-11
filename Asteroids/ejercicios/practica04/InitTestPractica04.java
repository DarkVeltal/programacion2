package ejercicios.practica04;

import java.util.List;

import juego.entidades.CajaAmetralladora;
import juego.entidades.ContenedorPowerUps;
import juego.entidades.Disparo;
import juego.entidades.EstrellaVida;
import juego.entidades.Nave;
import juego.entidades.PowerUp;

/**
 * Verificador TDD de la Práctica 4.
 *
 * Comprueba genéricos acotados, recolección polimórfica,
 * ametralladora y expiración/reaparición de PowerUps.
 */
public final class InitTestPractica04 {

    private InitTestPractica04() {
    }

    public static void main(String[] args) {

        System.out.println(
                "=== Tablero INIT-TEST - Práctica 4 ===");

        int verdes = 0;
        int total = 4;

        // Nave compartida por los pasos 1 y 2.
        Nave nave = new Nave(400.0, 300.0);

        // =====================================================
        // PASO 1: Contenedor genérico y polimorfismo.
        // =====================================================

        if (ejecutarPaso(
                "Paso 1: ContenedorPowerUps<T extends PowerUp>, EstrellaVida y CajaAmetralladora",
                () -> {

                    ContenedorPowerUps<PowerUp> contenedor =
                            new ContenedorPowerUps<>();

                    contenedor.agregar(
                            new EstrellaVida(
                                    400.0,
                                    300.0,
                                    null));

                    contenedor.agregar(
                            new CajaAmetralladora(
                                    405.0,
                                    300.0,
                                    null));

                    List<PowerUp> recogidos =
                            contenedor.recolectarColisiones(nave);

                    exigir(
                            recogidos.size() == 2,
                            "Debían recogerse exactamente dos PowerUps.");

                    exigir(
                            nave.vidas() == 4,
                            "La estrella debía incrementar las vidas a 4. Obtenido: "
                                    + nave.vidas());

                    exigir(
                            nave.municionEspecial() == 100,
                            "La caja debía otorgar 100 disparos. Obtenido: "
                                    + nave.municionEspecial());

                    exigir(
                            contenedor.activos().isEmpty(),
                            "Los objetos recogidos deben eliminarse del contenedor.");
                })) {

            verdes++;
        }

        // =====================================================
        // PASO 2: Ametralladora de 100 disparos.
        // =====================================================

        if (ejecutarPaso(
                "Paso 2: Ametralladora de 100 disparos grandes y retorno a disparo normal",
                () -> {

                    int disparosGrandes = 0;

                    for (int i = 0; i < 100; i++) {

                        Disparo disparo =
                                nave.intentarDisparar(
                                        false,
                                        true,
                                        null,
                                        null);

                        exigir(
                                disparo != null,
                                "No se generó el disparo especial número "
                                        + (i + 1));

                        assertCerca(
                                Nave.RADIO_DISPARO_AMETRALLADORA,
                                disparo.radio(),
                                "El disparo especial debe tener radio 8.0.");

                        disparosGrandes++;

                        // Cinco actualizaciones para completar la cadencia.
                        for (int frame = 0; frame < 5; frame++) {
                            nave.update();
                        }
                    }

                    exigir(
                            disparosGrandes == 100,
                            "Deben generarse exactamente 100 disparos grandes.");

                    exigir(
                            nave.municionEspecial() == 0,
                            "La munición especial debe agotarse.");

                    exigir(
                            !nave.tieneAmetralladora(),
                            "La nave no debe conservar el arma especial.");

                    // Mantener SPACE ya no debe disparar automáticamente.
                    Disparo sinPulso =
                            nave.intentarDisparar(
                                    false,
                                    true,
                                    null,
                                    null);

                    exigir(
                            sinPulso == null,
                            "Sin munición especial no debe continuar el disparo automático.");

                    // Una nueva pulsación debe generar un disparo normal.
                    Disparo normal =
                            nave.intentarDisparar(
                                    true,
                                    true,
                                    null,
                                    null);

                    exigir(
                            normal != null,
                            "Debe permitirse el disparo normal.");

                    assertCerca(
                            Nave.RADIO_DISPARO_NORMAL,
                            normal.radio(),
                            "El disparo normal debe tener radio 4.0.");
                })) {

            verdes++;
        }

        // =====================================================
        // PASO 3: Expiración después de 600 frames.
        // =====================================================

        if (ejecutarPaso(
                "Paso 3: Expiración en ContenedorPowerUps<EstrellaVida> tras 600 frames",
                () -> {

                    ContenedorPowerUps<EstrellaVida> soloEstrellas =
                            new ContenedorPowerUps<>();

                    soloEstrellas.agregar(
                            new EstrellaVida(
                                    100.0,
                                    100.0,
                                    null));

                    // La nave permanece en el centro.
                    List<EstrellaVida> sinChoque =
                            soloEstrellas.recolectarColisiones(nave);

                    exigir(
                            sinChoque.isEmpty(),
                            "La estrella lejana no debe recogerse.");

                    exigir(
                            soloEstrellas.activos().size() == 1,
                            "La estrella debe permanecer activa.");

                    // Actualizar 599 frames.
                    for (int frame = 0; frame < 599; frame++) {
                        soloEstrellas.updateAll();
                    }

                    exigir(
                            soloEstrellas.activos().size() == 1,
                            "La estrella no debe expirar antes del frame 600.");

                    exigir(
                            soloEstrellas.activos().get(0).framesRestantes() == 1,
                            "Debe quedar exactamente un frame de duración.");

                    // Frame 600.
                    soloEstrellas.updateAll();

                    exigir(
                            soloEstrellas.activos().isEmpty(),
                            "El contenedor debe retirar la estrella al expirar.");
                })) {

            verdes++;
        }

        // =====================================================
        // PASO 4: Reaparición después de 1200 frames.
        // =====================================================

        if (ejecutarPaso(
                "Paso 4: Reaparición de CajaAmetralladora tras 1200 frames por 300 frames",
                () -> {

                    ContenedorPowerUps<PowerUp> contenedor =
                            new ContenedorPowerUps<>();

                    Nave naveSinArma =
                            new Nave(400.0, 300.0);

                    int contador = 0;

                    // Frames 1 a 1199: todavía no debe aparecer.
                    for (int frame = 0; frame < 1199; frame++) {

                        contador =
                                CajaAmetralladora.actualizarReaparicion(
                                        contador,
                                        naveSinArma,
                                        contenedor,
                                        100.0,
                                        100.0,
                                        null);
                    }

                    exigir(
                            contenedor.activos().isEmpty(),
                            "No debe aparecer una caja antes de 1200 frames.");

                    exigir(
                            contador == 1199,
                            "El contador debe llegar a 1199 antes de reaparecer.");

                    // Frame 1200.
                    contador =
                            CajaAmetralladora.actualizarReaparicion(
                                    contador,
                                    naveSinArma,
                                    contenedor,
                                    100.0,
                                    100.0,
                                    null);

                    exigir(
                            contenedor.activos().size() == 1,
                            "Debe aparecer una caja al alcanzar 1200 frames.");

                    exigir(
                            contador == 0,
                            "El contador debe reiniciarse después de reaparecer.");

                    exigir(
                            contenedor.activos().get(0)
                                    instanceof CajaAmetralladora,
                            "El objeto reaparecido debe ser una CajaAmetralladora.");

                    // La caja permanece durante 299 frames.
                    for (int frame = 0; frame < 299; frame++) {
                        contenedor.updateAll();
                    }

                    exigir(
                            contenedor.activos().size() == 1,
                            "La caja debe seguir activa después de 299 frames.");

                    exigir(
                            contenedor.activos().get(0).framesRestantes() == 1,
                            "Debe quedar un frame de duración.");

                    // Frame 300: debe expirar.
                    contenedor.updateAll();

                    exigir(
                            contenedor.activos().isEmpty(),
                            "La caja debe desaparecer al completar 300 frames.");
                })) {

            verdes++;
        }

        // =====================================================
        // RESUMEN.
        // =====================================================

        System.out.println("----------------------------------------");

        System.out.println(
                "Resumen TDD: " + verdes + "/" + total
                        + " pasos en VERDE.");

        if (verdes == total) {

            System.out.println(
                    "PASS: Práctica 4 verificada.");

        } else {

            System.out.println(
                    "Siguiente acción: resuelve el primer paso marcado en [ROJO].");

            System.exit(1);
        }
    }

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

    private static void exigir(
            boolean condicion,
            String mensaje) {

        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }

    private static void assertCerca(
            double esperado,
            double obtenido,
            String mensaje) {

        if (!Double.isFinite(obtenido)
                || Math.abs(esperado - obtenido) > 1e-4) {

            throw new AssertionError(
                    mensaje
                    + " | esperado: " + esperado
                    + ", obtenido: " + obtenido);
        }
    }
}