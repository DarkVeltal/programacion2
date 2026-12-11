package ejercicios.sesion13;

import gamelab.core.GameObject;
import juego.Juego;
import juego.entidades.Asteroide;
import juego.entidades.Disparo;
import juego.entidades.Estrella;

import java.util.List;

/** Comprueba que Juego administra tipos distintos mediante GameObject. */
public final class Comprobacion {

    private Comprobacion() {
    }

    public static void main(String[] args) {
        Juego juego = new Juego();

        GameObject asteroide = new Asteroide(799.0, 300.0, 10.0, 5.0);
        GameObject disparo = new Disparo(100.0, 3.0, -10.0);
        GameObject estrella = new Estrella(200.0, 100.0, 0.2);

        juego.agregar(asteroide);
        juego.agregar(disparo);
        juego.agregar(estrella);

        List<GameObject> referenciasParaLaPrueba = List.of(
            asteroide, disparo, estrella
        );

        System.out.println("===== ESTADO INICIAL =====");
        System.out.println("Objetos en World: " + juego.cantidad());

        juego.update();

        System.out.println("\n===== COMPROBACIÓN DE EFIMEROS =====");
        for (GameObject objeto : referenciasParaLaPrueba) {
            juego.retirarSiDebeDesaparecer(objeto);
            System.out.println("Objetos restantes en World: " + juego.cantidad());
        }

        System.out.println("\n===== ESTADO FINAL =====");
        System.out.println("Objetos en World: " + juego.cantidad());
        System.out.println("La estrella permanece porque no implementa Efimero.");
    }
}
