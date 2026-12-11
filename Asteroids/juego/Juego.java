package juego;

import gamelab.core.GameObject;
import gamelab.core.World;
import gamelab.graphics.GameCanvas;
import juego.entidades.Efimero;

/**
 * Coordina los objetos activos del juego mediante un único World.
 */
public final class Juego {

    private final World mundo = new World();

    /**
     * Agrega cualquier objeto que cumpla el contrato GameObject.
     *
     * @param objeto objeto que se incorporará al mundo
     * @throws IllegalArgumentException si el objeto es nulo
     */
    public void agregar(GameObject objeto) {
        if (objeto == null) {
            throw new IllegalArgumentException("El objeto no puede ser nulo.");
        }
        mundo.add(objeto);
    }

    /** Actualiza todos los objetos activos. */
    public void update() {
        mundo.update();
    }

    /** Dibuja todos los objetos activos. */
    public void draw(GameCanvas canvas) {
        mundo.draw(canvas);
    }

    /**
     * Retira un objeto si cumple Efimero y su condición de desaparición
     * ya se satisface. Se invoca después de mundo.update(), no durante
     * el recorrido interno de World.
     *
     * @param objeto objeto que se comprobará
     */
    public void retirarSiDebeDesaparecer(GameObject objeto) {
        if (objeto instanceof Efimero efimero && efimero.debeDesaparecer()) {
            mundo.remove(objeto);
        }
    }

    /** @return cantidad de objetos activos administrados por World */
    public int cantidad() {
        return mundo.size();
    }
}
