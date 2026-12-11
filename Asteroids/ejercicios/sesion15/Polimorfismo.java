package ejercicios.sesion15;

import java.util.List;

import gamelab.core.GameObject;
import gamelab.core.World;

import juego.entidades.EntidadMovil;
import juego.entidades.Asteroide;
import juego.entidades.Disparo;
import juego.entidades.Enemigo;
import juego.entidades.Estrella;

/**
 * Demuestra sobreescritura y polimorfismo.
 */
public final class Polimorfismo {

    private Polimorfismo() {
    }

    /**
     * Actualiza todas las entidades móviles.
     *
     * El método no necesita conocer las clases concretas.
     */
    public static void actualizarTodas(
            List<EntidadMovil> entidades) {

        for (EntidadMovil entidad : entidades) {
            entidad.update();
        }
    }

    /*
     * Sobrecarga 1: recibe cualquier entidad móvil.
     */
    public static String describir(EntidadMovil entidad) {
        return "Algo que se mueve";
    }

    /*
     * Sobrecarga 2: recibe específicamente un asteroide.
     */
    public static String describir(Asteroide asteroide) {
        return "Un asteroide";
    }

    public static void main(String[] args) {

        // ==========================================
        // 1. CREAR LOS CUATRO OBJETOS
        // ==========================================

        Asteroide asteroide =
            new Asteroide(100, 200, 2, 15);

        Disparo disparo =
            new Disparo(300, 500, -5);

        Enemigo enemigo =
            new Enemigo(400, 100, 1, 2);

        Estrella estrella =
            new Estrella(200, 50, 0.2);

        // ==========================================
        // 2. POLIMORFISMO POR HERENCIA
        // ==========================================

        System.out.println("===== LISTA DE ENTIDADMOVIL =====");

        List<EntidadMovil> entidades = List.of(
            asteroide,
            disparo,
            enemigo
        );

        System.out.println("Antes de actualizar:");

        for (EntidadMovil entidad : entidades) {
            System.out.println(entidad.descripcion());
        }

        actualizarTodas(entidades);

        System.out.println("\nDespués de actualizar:");

        for (EntidadMovil entidad : entidades) {
            System.out.println(entidad.descripcion());
        }

        // ==========================================
        // 3. POLIMORFISMO POR INTERFAZ
        // ==========================================

        System.out.println("\n===== WORLD Y GAMEOBJECT =====");

        World mundo = new World();

        // Lista auxiliar para conservar referencias
        // y mostrar los objetos después de world.update().
        List<GameObject> objetos = List.of(
            asteroide,
            disparo,
            enemigo,
            estrella
        );

        for (GameObject objeto : objetos) {
            mundo.add(objeto);
        }

        System.out.println(
            "Objetos agregados al mundo: " + mundo.size()
        );

        mundo.update();

        System.out.println("\nObjetos después de World.update():");

        for (GameObject objeto : objetos) {
            System.out.println(objeto.toString());
        }

        // ==========================================
        // 4. SOBRECARGA FRENTE A SOBREESCRITURA
        // ==========================================

        System.out.println("\n===== SOBRECARGA Y SOBREESCRITURA =====");

        EntidadMovil referencia =
            new Asteroide(150, 250, 2, 10);

        System.out.println(
            "Resultado de describir(referencia): "
            + describir(referencia)
        );

        System.out.println(
            "Resultado de referencia.descripcion(): "
            + referencia.descripcion()
        );
    }
}
