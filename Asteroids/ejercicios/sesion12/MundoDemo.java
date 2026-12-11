package ejercicios.sesion12;

import gamelab.core.GameObject;
import gamelab.core.World;
import gamelab.graphics.GameCanvas;

import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.List;

/** Demuestra el recorrido diferido de World frente a ArrayList. */
public final class MundoDemo {

    static final class Efimero implements GameObject {
        private final World world;
        private final String nombre;
        private int pasosRestantes;

        Efimero(World world, String nombre, int pasosDeVida) {
            if (world == null) {
                throw new IllegalArgumentException("World no puede ser nulo.");
            }
            if (pasosDeVida <= 0) {
                throw new IllegalArgumentException("Los pasos de vida deben ser positivos.");
            }
            this.world = world;
            this.nombre = nombre;
            this.pasosRestantes = pasosDeVida;
        }

        @Override
        public void update() {
            pasosRestantes--;
            System.out.println(nombre + " se actualiza. Pasos restantes: " + pasosRestantes);
            if (pasosRestantes == 0) {
                System.out.println(nombre + " solicita su eliminación.");
                System.out.println("Tamaño dentro de update(): " + world.size());
                world.remove(this);
            }
        }

        @Override
        public void draw(GameCanvas canvas) {
            // La demostración no necesita ventana.
        }
    }

    private MundoDemo() {
    }

    public static void main(String[] args) {
        System.out.println("===== PRUEBA CON ARRAYLIST =====");
        comprobarArrayList();
        System.out.println("\n===== PRUEBA CON WORLD =====");
        comprobarWorld();
    }

    private static void comprobarArrayList() {
        List<String> elementos = new ArrayList<>(List.of("primero", "segundo", "tercero"));
        System.out.println("\nEliminar el primero:");
        try {
            for (String elemento : elementos) {
                System.out.println("Visitando: " + elemento);
                if (elemento.equals("primero")) {
                    elementos.remove(elemento);
                    System.out.println("Se eliminó directamente desde la lista.");
                }
            }
        } catch (ConcurrentModificationException e) {
            System.out.println("Se produjo ConcurrentModificationException.");
        }
        System.out.println("Contenido final: " + elementos);

        List<String> elementos2 = new ArrayList<>(List.of("primero", "penultimo", "ultimo"));
        boolean ultimoVisitado = false;
        System.out.println("\nEliminar el penúltimo:");
        try {
            for (String elemento : elementos2) {
                System.out.println("Visitando: " + elemento);
                if (elemento.equals("penultimo")) {
                    elementos2.remove(elemento);
                    System.out.println("Se eliminó el penúltimo.");
                }
                if (elemento.equals("ultimo")) {
                    ultimoVisitado = true;
                }
            }
            System.out.println("El recorrido terminó sin excepción.");
        } catch (ConcurrentModificationException e) {
            System.out.println("Se produjo ConcurrentModificationException.");
        }
        System.out.println("Contenido final: " + elementos2);
        System.out.println("¿Se visitó el último elemento? " + ultimoVisitado);
    }

    private static void comprobarWorld() {
        World world = new World();
        world.add(new Efimero(world, "Objeto A", 1));
        world.add(new Efimero(world, "Objeto B", 2));
        world.add(new Efimero(world, "Objeto C", 3));

        System.out.println("\nCantidad inicial: " + world.size());
        for (int paso = 1; paso <= 3; paso++) {
            System.out.println("\n--- Paso " + paso + " ---");
            System.out.println("Antes de update(): " + world.size());
            world.update();
            System.out.println("Después de update(): " + world.size());
        }
        System.out.println("\nCantidad final: " + world.size());
    }
}
