package juego.recursos;

import gamelab.errors.ResourceException;
import gamelab.graphics.GameImage;
import gamelab.resources.Images;

/** Carga los recursos gráficos y aplica la política de recuperación del juego. */
public final class CargadorDeSprites {

    private ResourceException ultimoFalloDecorativo;

    /**
     * Carga un recurso no esencial.
     * Si falta, registra el error y permite continuar.
     */
    public GameImage cargarDecorativo(String ruta) {
        try {
            GameImage imagen = Images.load(ruta);
            ultimoFalloDecorativo = null;
            return imagen;
        } catch (ResourceException fallo) {
            ultimoFalloDecorativo = fallo;
            return null;
        }
    }

    /**
     * Carga un recurso indispensable.
     * Si falta, propaga el error añadiendo contexto y conservando la causa.
     */
    public GameImage cargarEsencial(String ruta, String paraQue) {
        if (paraQue == null || paraQue.isBlank()) {
            throw new IllegalArgumentException(
                    "Debe indicarse para qué se necesita el recurso.");
        }

        try {
            return Images.load(ruta);
        } catch (ResourceException fallo) {
            throw new ResourceException(
                    "No se pudo iniciar el juego: falta el recurso esencial para "
                            + paraQue + " (" + ruta + ").",
                    fallo);
        }
    }

    /** Devuelve el último error recuperado al cargar un recurso decorativo. */
    public ResourceException ultimoFalloDecorativo() {
        return ultimoFalloDecorativo;
    }
}