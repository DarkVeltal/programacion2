package ejercicios.sesion19;

import java.util.ArrayList;
import java.util.List;

public final class Almacen<T> {

    private final List<T> contenido = new ArrayList<>();

    public void guardar(T elemento) {
        contenido.add(elemento);
    }

    public T obtener(int indice) {
        return contenido.get(indice);
    }

    public int cuantos() {
        return contenido.size();
    }

    public void absorber(Almacen<T> otro) {

        if (otro == null) {
            throw new IllegalArgumentException(
                "El almacén no puede ser null."
            );
        }

        contenido.addAll(otro.contenido);
    }
}
