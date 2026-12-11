package ejercicios.sesion22;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;

public final class ConfiguracionHeredada {

    private ConfiguracionHeredada() {
    }

    public static void guardar(
            File destino,
            Configuracion configuracion
    ) throws IOException {

        try (PrintWriter escritor =
                     new PrintWriter(new FileWriter(destino))) {

            escritor.println("jugador=" + configuracion.jugador());
            escritor.println("volumen=" + configuracion.volumen());
            escritor.println(
                    "pantallaCompleta="
                            + configuracion.pantallaCompleta()
            );
        }
    }

    public static Configuracion cargar(File origen)
            throws IOException {

        Map<String, String> valores = new HashMap<>();

        try (BufferedReader lector =
                     new BufferedReader(new FileReader(origen))) {

            String linea;
            int numeroLinea = 0;

            while ((linea = lector.readLine()) != null) {
                numeroLinea++;

                int separador = linea.indexOf('=');

                if (separador <= 0
                        || separador != linea.lastIndexOf('=')) {

                    throw new ConfiguracionCorruptaException(
                            numeroLinea,
                            "La línea debe tener el formato clave=valor."
                    );
                }

                String clave = linea.substring(0, separador).trim();
                String valor = linea.substring(separador + 1).trim();

                if (clave.isEmpty() || valor.isEmpty()) {
                    throw new ConfiguracionCorruptaException(
                            numeroLinea,
                            "La clave o el valor están vacíos."
                    );
                }

                if (!clave.equals("jugador")
                        && !clave.equals("volumen")
                        && !clave.equals("pantallaCompleta")) {

                    throw new ConfiguracionCorruptaException(
                            numeroLinea,
                            "Clave desconocida: " + clave
                    );
                }

                if (valores.containsKey(clave)) {
                    throw new ConfiguracionCorruptaException(
                            numeroLinea,
                            "Clave duplicada: " + clave
                    );
                }

                valores.put(clave, valor);
            }

            validarClavesCompletas(valores, numeroLinea + 1);
        }

        return construirConfiguracion(valores);
    }

    private static void validarClavesCompletas(
            Map<String, String> valores,
            int linea
    ) {

        String[] claves = {
                "jugador",
                "volumen",
                "pantallaCompleta"
        };

        for (String clave : claves) {
            if (!valores.containsKey(clave)) {
                throw new ConfiguracionCorruptaException(
                        linea,
                        "Falta la clave obligatoria: " + clave
                );
            }
        }
    }

    private static Configuracion construirConfiguracion(
            Map<String, String> valores
    ) {

        int volumen;

        try {
            volumen = Integer.parseInt(valores.get("volumen"));
        } catch (NumberFormatException e) {
            throw new ConfiguracionCorruptaException(
                    2,
                    "El volumen no es un número entero.",
                    e
            );
        }

        String textoPantalla = valores.get("pantallaCompleta");

        if (!textoPantalla.equals("true")
                && !textoPantalla.equals("false")) {

            throw new ConfiguracionCorruptaException(
                    3,
                    "pantallaCompleta debe ser true o false."
            );
        }

        /*
         * La validación del rango del volumen y del nombre
         * corresponde al constructor de Configuracion.
         *
         * No capturamos IllegalArgumentException:
         * un valor fuera de rango es un error de contenido,
         * no un error de sintaxis.
         */
        return new Configuracion(
                valores.get("jugador"),
                volumen,
                Boolean.parseBoolean(textoPantalla)
        );
    }
}