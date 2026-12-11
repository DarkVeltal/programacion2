package ejercicios.sesion19;

import java.util.ArrayList;
import java.util.List;

public final class Registro<T extends Identificable> {

    private final List<T> contenido = new ArrayList<>();

    public void agregar(T elemento) {

        if (elemento == null) {
            throw new IllegalArgumentException(
                "El elemento no puede ser null."
            );
        }

        contenido.add(elemento);
    }

    public T buscar(String identificador) {

        if (identificador == null) {
            return null;
        }

        for (T elemento : contenido) {

            if (elemento.identificador().equals(identificador)) {
                return elemento;
            }
        }

        return null;
    }

    public List<String> identificadores() {

        List<String> resultado = new ArrayList<>();

        for (T elemento : contenido) {
            resultado.add(elemento.identificador());
        }

        return List.copyOf(resultado);
    }

    public int cuantos() {
        return contenido.size();
    }
}
