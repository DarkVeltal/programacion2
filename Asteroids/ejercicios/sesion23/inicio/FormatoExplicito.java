
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class FormatoExplicito {

    private static final String FECHA_VERSION_1 = "sin-fecha";

    private FormatoExplicito() {
    }

    /**
     * Guarda siempre en la versión más reciente: versión 2.
     *
     * Estructura:
     * version=2
     * jugador;puntos;fecha
     */
    public static void guardar(
            Path destino,
            List<Puntuacion> puntuaciones) throws IOException {

        String salto = System.lineSeparator();
        StringBuilder contenido = new StringBuilder();

        contenido.append("version=2").append(salto);

        for (Puntuacion puntuacion : puntuaciones) {
            if (puntuacion == null) {
                throw new IllegalArgumentException(
                        "La lista no puede contener puntuaciones null.");
            }

            if (puntuacion.fecha() == null) {
                throw new IllegalArgumentException(
                        "No se puede guardar una fecha null.");
            }

            contenido.append(escapar(puntuacion.jugador()))
                    .append(';')
                    .append(puntuacion.puntos())
                    .append(';')
                    .append(escapar(puntuacion.fecha()))
                    .append(salto);
        }

        Path directorio = destino.getParent();

        if (directorio != null) {
            Files.createDirectories(directorio);
        }

        Files.writeString(destino, contenido, StandardCharsets.UTF_8);
    }

    /**
     * Lee archivos de versión 1 y 2.
     */
    public static List<Puntuacion> cargar(Path origen) throws IOException {

        List<String> lineas = Files.readAllLines(
                origen, StandardCharsets.UTF_8);

        if (lineas.isEmpty()) {
            throw new FormatoInvalidoException(
                    1, "El archivo está vacío.");
        }

        int version;

        switch (lineas.get(0)) {
            case "version=1" -> version = 1;
            case "version=2" -> version = 2;
            default -> throw new FormatoInvalidoException(
                    1, "Versión inexistente o no soportada.");
        }

        List<Puntuacion> resultado = new ArrayList<>();

        for (int i = 1; i < lineas.size(); i++) {
            int numeroLinea = i + 1;
            String linea = lineas.get(i);

            List<String> campos;

            try {
                campos = separarEscapado(linea);
            } catch (IllegalArgumentException e) {
                throw new FormatoInvalidoException(
                        numeroLinea,
                        "Error al interpretar los caracteres de escape.",
                        e);
            }

            int cantidadEsperada = version == 1 ? 2 : 3;

            if (campos.size() != cantidadEsperada) {
                throw new FormatoInvalidoException(
                        numeroLinea,
                        "Se esperaban " + cantidadEsperada
                                + " campos, pero se encontraron "
                                + campos.size() + ".");
            }

            String jugador = campos.get(0);
            int puntos;

            try {
                puntos = Integer.parseInt(campos.get(1));
            } catch (NumberFormatException e) {
                throw new FormatoInvalidoException(
                        numeroLinea,
                        "Los puntos deben ser un número entero.",
                        e);
            }

            // Esta es la decisión explícita de compatibilidad:
            // la versión 1 no tenía fecha, así que usamos este valor.
            String fecha = version == 1
                    ? FECHA_VERSION_1
                    : campos.get(2);

            try {
                // El constructor vuelve a validar los datos.
                resultado.add(new Puntuacion(jugador, puntos, fecha));
            } catch (IllegalArgumentException e) {
                throw new FormatoInvalidoException(
                        numeroLinea,
                        "Los datos no cumplen las reglas de Puntuacion: "
                                + e.getMessage(),
                        e);
            }
        }

        return resultado;
    }

    /**
     * Convierte un campo a su representación escapada.
     */
    private static String escapar(String valor) {
        if (valor.indexOf('\n') >= 0 || valor.indexOf('\r') >= 0) {
            throw new IllegalArgumentException(
                    "Los campos no pueden contener saltos de línea.");
        }

        StringBuilder resultado = new StringBuilder();

        for (int i = 0; i < valor.length(); i++) {
            char caracter = valor.charAt(i);

            if (caracter == '\\' || caracter == ';') {
                resultado.append('\\');
            }

            resultado.append(caracter);
        }

        return resultado.toString();
    }

    /**
     * Separa los campos sin confundir los separadores escapados
     * con los separadores reales.
     *
     * Solo acepta:
     * \;  -> punto y coma literal
     * \\  -> barra invertida literal
     */
    private static List<String> separarEscapado(String linea) {

        List<String> campos = new ArrayList<>();
        StringBuilder campoActual = new StringBuilder();

        boolean escapado = false;

        for (int i = 0; i < linea.length(); i++) {
            char caracter = linea.charAt(i);

            if (escapado) {
                if (caracter != '\\' && caracter != ';') {
                    throw new IllegalArgumentException(
                            "Secuencia de escape desconocida.");
                }

                campoActual.append(caracter);
                escapado = false;

            } else if (caracter == '\\') {
                escapado = true;

            } else if (caracter == ';') {
                campos.add(campoActual.toString());
                campoActual.setLength(0);

            } else {
                campoActual.append(caracter);
            }
        }

        if (escapado) {
            throw new IllegalArgumentException(
                    "La línea termina con un carácter de escape incompleto.");
        }

        campos.add(campoActual.toString());

        return campos;
    }
}
