package ejercicios.sesion16;

import gamelab.errors.GameLabException;
import gamelab.errors.ResourceException;
import gamelab.graphics.GameImage;
import gamelab.resources.Images;

/**
 * Programa de comprobación de excepciones y diseño resistente.
 */
public final class Resistencia {

    private Resistencia() {
    }

    public static void main(String[] args) {

        // ==========================================
        // 1. VALOR DE RETORNO ANTIGUO
        // ==========================================

        System.out.println("===== RETORNO CON CODIGO =====");

        Marcador marcador = new Marcador();

        int puntos = marcador.puntosDeConCodigo("fantasma");

        System.out.println("Puntos: " + puntos);
        System.out.println("Puntos por dos: " + puntos * 2);

        // ==========================================
        // 2. EXCEPCION CON DATOS
        // ==========================================

        System.out.println("\n===== EXCEPCION PROPIA =====");

        try {

            marcador.puntosDe("fantasma");

        } catch (JugadorDesconocidoException fallo) {

            System.out.println(fallo.getMessage());

            // Recuperarse utilizando el campo de la excepción.
            marcador.anotar(fallo.jugador(), 0);
        }

        System.out.println(
            "Puntos después de recuperar: "
            + marcador.puntosDe("fantasma")
        );

        // ==========================================
        // 3. JERARQUIA DE EXCEPCIONES GAMELAB
        // ==========================================

        System.out.println("\n===== JERARQUIA DE EXCEPCIONES =====");

        // Captura específica.
        try {

            Images.load("/images/no-existe.png");

        } catch (ResourceException fallo) {

            System.out.println(
                "Capturada como ResourceException: "
                + fallo.getMessage()
            );
        }

        // Captura mediante el supertipo.
        try {

            Images.load("/images/no-existe.png");

        } catch (GameLabException fallo) {

            System.out.println(
                "Capturada como GameLabException: "
                + fallo.getClass().getSimpleName()
            );
        }

        // Error de sintaxis de la ruta: familia diferente.
        try {

            Images.load("images/sin-barra-inicial.png");

        } catch (IllegalArgumentException fallo) {

            System.out.println(
                "Capturada como IllegalArgumentException: "
                + fallo.getMessage()
            );
        }

        // ==========================================
        // 4. POLITICA DEL CARGADOR DE SPRITES
        // ==========================================

        System.out.println("\n===== CARGADOR DE SPRITES =====");

        CargadorDeSprites cargador = new CargadorDeSprites();

        // Fondo decorativo: capturar y continuar.
        GameImage fondo = cargador.cargarSpriteFondo(
            "/images/fondo-no-existe.png"
        );

        System.out.println(
            "¿Se cargó el fondo? " + (fondo != null)
        );

        ResourceException ultimoFallo = cargador.ultimoFallo();

        if (ultimoFallo != null) {

            System.out.println(
                "Fallo registrado: " + ultimoFallo.getMessage()
            );
        }

        // Nave esencial: propagar con contexto.
        try {

            cargador.cargarSpriteNave(
                "/images/nave-no-existe.png"
            );

        } catch (ResourceException fallo) {

            System.out.println(
                "Recurso esencial: " + fallo.getMessage()
            );

            System.out.println(
                "Causa original: " + fallo.getCause()
            );
        }

        // ==========================================
        // 5. TRY CON RECURSOS: EJECUCION NORMAL
        // ==========================================

        System.out.println("\n===== RECURSO SIN EXCEPCION =====");

        try (RegistroDePartida registro =
                 new RegistroDePartida("Partida normal")) {

            registro.anotar("Inicio");
            registro.anotar("Jugador creado");
            registro.anotar("Partida terminada");
        }

        // ==========================================
        // 6. TRY CON RECURSOS: EJECUCION CON ERROR
        // ==========================================

        System.out.println("\n===== RECURSO CON EXCEPCION =====");

        try (RegistroDePartida registro =
                 new RegistroDePartida("Partida con error")) {

            registro.anotar("Inicio");

            throw new IllegalStateException(
                "Error simulado durante la partida."
            );

        } catch (IllegalStateException fallo) {

            System.out.println(
                "Catch: " + fallo.getMessage()
            );
        }

        System.out.println("\n===== FIN DE LAS PRUEBAS =====");
    }
}
