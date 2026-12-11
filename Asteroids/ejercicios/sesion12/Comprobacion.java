package ejercicios.sesion12;

/** Comprueba composición, agregación y encapsulamiento. */
public final class Comprobacion {

    private Comprobacion() {
    }

    public static void main(String[] args) {
        System.out.println("===== COMPOSICION: NAVE Y ARMA =====");
        Nave nave = new Nave();

        System.out.println("Cadencia inicial: " + nave.cadenciaActual());
        System.out.println("Primer disparo: " + nave.disparar());
        System.out.println("Disparo inmediato: " + nave.disparar());

        for (int i = 0; i < nave.cadenciaActual(); i++) {
            nave.avanzarPaso();
        }
        System.out.println("Disparo después del enfriamiento: " + nave.disparar());
        System.out.println("Disparos realizados: " + nave.disparosRealizados());

        System.out.println("\n===== MEJORA DEL ARMA =====");
        nave.mejorarArma(3);
        System.out.println("Nueva cadencia: " + nave.cadenciaActual());
        System.out.println("Disparo con nueva arma: " + nave.disparar());
        System.out.println("Segundo intento inmediato: " + nave.disparar());

        for (int i = 0; i < nave.cadenciaActual(); i++) {
            nave.avanzarPaso();
        }
        System.out.println("Disparo después de la nueva cadencia: " + nave.disparar());
        System.out.println("Total de disparos realizados: " + nave.disparosRealizados());

        System.out.println("\n===== AGREGACION: DEPOSITO =====");
        Deposito deposito = new Deposito();
        deposito.agregar("AST-001");
        deposito.agregar("AST-002");
        deposito.agregar("AST-003");

        System.out.println("Cantidad de asteroides: " + deposito.cantidad());
        System.out.println("Contenido: " + deposito.asteroides());

        System.out.println("\nIntento de vaciar el depósito:");
        try {
            deposito.asteroides().clear();
            System.out.println("ERROR: se permitió modificar la colección.");
        } catch (UnsupportedOperationException e) {
            System.out.println("Operación rechazada: la colección no es modificable.");
        }
        System.out.println("Cantidad después del intento: " + deposito.cantidad());

        System.out.println("\nIntento de agregar null:");
        try {
            deposito.agregar(null);
            System.out.println("ERROR: se aceptó un identificador nulo.");
        } catch (IllegalArgumentException e) {
            System.out.println("Operación rechazada: " + e.getMessage());
        }
        System.out.println("Cantidad final del depósito: " + deposito.cantidad());
    }
}
