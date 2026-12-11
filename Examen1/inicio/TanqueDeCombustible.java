public final class TanqueDeCombustible {
    private final double capacidad;
    private double nivel;
    
public TanqueDeCombustible(double capacidad) {
    if (capacidad <= 0) {
    throw new IllegalArgumentException("Como vas a tener capacidad 0 o negativa");
    }
    this.capacidad = capacidad;
    this.nivel = 0;
    }

public double capacidad() {
    return capacidad;
}

public double nivel() {
    return nivel;
}

public boolean estaVacio() {
    return nivel == 0;
}

public double porcentaje() {
    return (nivel / capacidad) * 100;
}

public double llenar(double cantidad) {
    if (cantidad < 0) {
        throw new IllegalArgumentException("Ya mejor sacale la gasolina si quieres");
    }

    double espacioDisponible = capacidad - nivel;

    if (espacioDisponible >= cantidad) {
        nivel = nivel + cantidad;
        return 0;
}
    nivel += espacioDisponible;
    return cantidad - espacioDisponible;
}

public boolean consumir(double cantidad) {
    if (cantidad < 0) {
        throw new IllegalArgumentException("Ahora de donde te sacaste el combustible extra que NO tienes?");
    }

    if (nivel >= cantidad) {
        nivel -= cantidad;
        return true;
    }

    return false;
}

}