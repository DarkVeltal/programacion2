package ejercicios.sesion12;

import java.util.ArrayList;
import java.util.List;

/** Depósito de identificadores de asteroides. */
public final class Deposito {

    private final List<String> asteroides = new ArrayList<>();

    /**
     * @param asteroide identificador del asteroide, no nulo
     * @throws IllegalArgumentException si es nulo
     */
    public void agregar(String asteroide) {
        if (asteroide == null) {
            throw new IllegalArgumentException(
                "El identificador del asteroide no puede ser nulo."
            );
        }
        asteroides.add(asteroide);
    }

    /** @return copia no modificable del contenido del depósito */
    public List<String> asteroides() {
        return List.copyOf(asteroides);
    }

    public int cantidad() {
        return asteroides.size();
    }
}
