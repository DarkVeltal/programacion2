package juego.entidades;

import gamelab.geometry.Collision;
import gamelab.graphics.GameCanvas;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/**
 * Contenedor genérico acotado para administrar PowerUps.
 *
 * T puede ser PowerUp o cualquiera de sus subclases.
 */
public final class ContenedorPowerUps<T extends PowerUp> {

    private final List<T> items = new ArrayList<>();

    public void agregar(T item) {

        if (item == null) {
            throw new IllegalArgumentException(
                    "El PowerUp no puede ser nulo.");
        }

        items.add(item);
    }

    /**
     * Devuelve una copia inmodificable de los elementos activos.
     */
    public List<T> activos() {
        return List.copyOf(items);
    }

    /**
     * Actualiza todos los elementos y elimina los expirados.
     */
    public void updateAll() {

        Iterator<T> iterador = items.iterator();

        while (iterador.hasNext()) {

            T item = iterador.next();

            item.update();

            if (item.expirado()) {
                iterador.remove();
            }
        }
    }

    /**
     * Dibuja todos los PowerUps activos.
     */
    public void drawAll(GameCanvas canvas) {

        for (T item : items) {
            item.draw(canvas);
        }
    }

    /**
     * Detecta las colisiones entre la nave y los objetos.
     *
     * Aplica el efecto correspondiente, devuelve los objetos
     * recogidos y los elimina del contenedor.
     */
    public List<T> recolectarColisiones(Nave nave) {

        Objects.requireNonNull(
                nave,
                "La nave no puede ser null.");

        List<T> recogidos = new ArrayList<>();

        Iterator<T> iterador = items.iterator();

        while (iterador.hasNext()) {

            T item = iterador.next();

            if (Collision.overlaps(
                    nave.circulo(),
                    item.circulo())) {

                item.aplicarA(nave);

                recogidos.add(item);

                iterador.remove();
            }
        }

        return recogidos;
    }
}