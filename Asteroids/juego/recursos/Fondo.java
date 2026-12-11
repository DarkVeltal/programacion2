package juego.recursos;

import java.util.Objects;

import gamelab.graphics.Color;
import gamelab.graphics.GameCanvas;
import gamelab.graphics.GameImage;

/** Fondo estático que ocupa toda la superficie de dibujo. */
public final class Fondo {

    private final GameImage imagen;

    /**
     * La imagen puede ser null porque el fondo es decorativo.
     */
    public Fondo(GameImage imagen) {
        this.imagen = imagen;
    }

    /** Limpia la pantalla y dibuja la imagen si está disponible. */
    public void dibujar(GameCanvas canvas) {
        Objects.requireNonNull(canvas, "El lienzo no puede ser nulo.");

        canvas.clear(Color.BLACK);

        if (imagen != null) {
            canvas.drawImage(
                    imagen,
                    0.0,
                    0.0,
                    canvas.width(),
                    canvas.height());
        }
    }

    public boolean tieneImagen() {
        return imagen != null;
    }
}