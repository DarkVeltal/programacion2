package ejercicios.sesion22;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ConfiguracionModerna {

    private ConfiguracionModerna() {
    }

    public static void guardar(
            Path destino,
            Configuracion configuracion
    ) throws IOException {

        String contenido =
                "jugador=" + configuracion.jugador()
                + System.lineSeparator()
                + "volumen=" + configuracion.volumen()
                + System.lineSeparator()
                + "pantallaCompleta="
                + configuracion.pantallaCompleta()
                + System.lineSeparator();

        Files.writeString(
                destino,
                contenido,
                StandardCharsets.UTF_8
        );
    }

    public static Configuracion cargarOPorDefecto(Path origen)
            throws IOException {

        List<String> lineas;

        try {
            lineas = Files.readAllLines(
                    origen,
                    StandardCharsets.UTF_8
            );
        } catch (NoSuchFileException e) {
            return Configuracion.POR_DEFECTO;
        }

        Map<String, String> valores = new HashMap<>();

        for (int i = 0; i < lineas.size(); i++) {

            int numeroLinea = i + 1;
            String linea = lineas.get(i);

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

        validarClavesCompletas(valores, lineas.size() + 1);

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

        return new Configuracion(
                valores.get("jugador"),
                volumen,
                Boolean.parseBoolean(textoPantalla)
        );
    }
}