package ejercicios.sesion16;

import gamelab.errors.ResourceException;
import gamelab.graphics.GameImage;

/** Adaptador de la práctica de excepciones hacia el cargador del juego. */
public final class CargadorDeSprites {

    private final juego.recursos.CargadorDeSprites cargador =
            new juego.recursos.CargadorDeSprites();

    /** Carga el recurso esencial de la nave. */
    public GameImage cargarSpriteNave(String rutaNave) {
        return cargador.cargarEsencial(
                rutaNave,
                "el sprite de la nave");
    }

    /** Carga el recurso decorativo del fondo. */
    public GameImage cargarSpriteFondo(String rutaFondo) {
        return cargador.cargarDecorativo(rutaFondo);
    }

    /** Conserva el acceso al último error recuperado. */
    public ResourceException ultimoFallo() {
        return cargador.ultimoFalloDecorativo();
    }
}