package ejercicios.sesion15;

import gamelab.core.GameObject;

import juego.entidades.Asteroide;
import juego.entidades.Disparo;
import juego.entidades.Estrella;

/**
 * Ejemplo temporal de despacho mediante una cadena de instanceof.
 */
public final class Despachador {

    private Despachador() {
    }

    public static String describirConCascada(GameObject objeto) {

        if (objeto instanceof Asteroide) {
            return "asteroide";

        } else if (objeto instanceof Disparo) {
            return "disparo";

        } else if (objeto instanceof Estrella) {
            return "estrella";
        }

        return "desconocido";
    }
}
