package ejercicios.sesion19;

import java.util.ArrayList;
import java.util.List;

public final class AlmacenDeObjetos {

    private final List<Object> contenido = new ArrayList<>();

    public void guardar(Object elemento) {
        contenido.add(elemento);
    }

    public Object obtener(int indice) {
        return contenido.get(indice);
    }

    public int cuantos() {
        return contenido.size();
    }
}
