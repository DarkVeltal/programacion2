package juego;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Persistencia CSV de la tabla de récords.
 *
 * Formato:
 * callsign,puntos,asteroidesDestruidos
 */
public final class RepositorioRankingArchivo {

    private static final String CABECERA =
            "callsign,puntos,asteroidesDestruidos";

    private int lineasInvalidasOmitidas;

    /**
     * Guarda los primeros 100 registros del ranking.
     */
    public void guardar(
            Path archivo,
            TablaRanking ranking) throws IOException {

        Objects.requireNonNull(archivo, "La ruta no puede ser null.");
        Objects.requireNonNull(ranking, "El ranking no puede ser null.");

        Path directorio = archivo.toAbsolutePath().getParent();

        if (directorio != null) {
            Files.createDirectories(directorio);
        }

        try (BufferedWriter writer =
                Files.newBufferedWriter(
                        archivo,
                        StandardCharsets.UTF_8)) {

            writer.write(CABECERA);
            writer.newLine();

            for (RegistroPuntuacion registro : ranking.top(100)) {

                writer.write(escaparCsv(registro.callsign()));
                writer.write(",");
                writer.write(Integer.toString(registro.puntos()));
                writer.write(",");
                writer.write(
                        Integer.toString(registro.asteroidesDestruidos()));

                writer.newLine();
            }
        }
    }

    /**
     * Carga los registros válidos de un archivo CSV.
     *
     * Si el archivo no existe, devuelve una tabla vacía.
     * Las líneas dañadas se omiten sin interrumpir la lectura.
     */
    public TablaRanking cargar(Path archivo) throws IOException {

        Objects.requireNonNull(archivo, "La ruta no puede ser null.");

        lineasInvalidasOmitidas = 0;

        TablaRanking ranking = new TablaRanking();

        if (!Files.exists(archivo)) {
            return ranking;
        }

        try (BufferedReader reader =
                Files.newBufferedReader(
                        archivo,
                        StandardCharsets.UTF_8)) {

            String linea;

            while ((linea = reader.readLine()) != null) {

                if (linea.isBlank()) {
                    continue;
                }

                if (linea.strip().equals(CABECERA)) {
                    continue;
                }

                try {

                    List<String> columnas = parsearCsv(linea);

                    if (columnas.size() != 3) {
                        throw new IllegalArgumentException(
                                "La línea debe contener tres columnas.");
                    }

                    String callsign = columnas.get(0);
                    int puntos = Integer.parseInt(columnas.get(1).trim());
                    int asteroides = Integer.parseInt(
                            columnas.get(2).trim());

                    RegistroPuntuacion registro =
                            new RegistroPuntuacion(
                                    callsign,
                                    puntos,
                                    asteroides);

                    ranking.registrar(registro);

                } catch (IllegalArgumentException invalida) {
                    lineasInvalidasOmitidas++;
                }
            }
        }

        return ranking;
    }

    public int lineasInvalidasOmitidas() {
        return lineasInvalidasOmitidas;
    }

    /**
     * Escapa un campo según las reglas básicas de CSV.
     */
    private static String escaparCsv(String campo) {

        if (campo.contains(",")
                || campo.contains("\"")
                || campo.contains("\n")
                || campo.contains("\r")) {

            return "\""
                    + campo.replace("\"", "\"\"")
                    + "\"";
        }

        return campo;
    }

    /**
     * Analiza una línea CSV y devuelve sus columnas.
     *
     * Admite campos entrecomillados y comillas dobles escapadas.
     */
    private static List<String> parsearCsv(String linea) {

        List<String> columnas = new ArrayList<>();
        StringBuilder campo = new StringBuilder();

        boolean entreComillas = false;
        boolean comillaCerrada = false;

        for (int i = 0; i < linea.length(); i++) {

            char caracter = linea.charAt(i);

            if (entreComillas) {

                if (caracter == '"') {

                    if (i + 1 < linea.length()
                            && linea.charAt(i + 1) == '"') {

                        campo.append('"');
                        i++;

                    } else {

                        entreComillas = false;
                        comillaCerrada = true;
                    }

                } else {

                    campo.append(caracter);
                }

            } else {

                if (caracter == ',') {

                    columnas.add(campo.toString());
                    campo.setLength(0);
                    comillaCerrada = false;

                } else if (caracter == '"') {

                    if (campo.length() != 0 || comillaCerrada) {
                        throw new IllegalArgumentException(
                                "Comillas CSV mal formadas.");
                    }

                    entreComillas = true;

                } else {

                    if (comillaCerrada
                            && !Character.isWhitespace(caracter)) {

                        throw new IllegalArgumentException(
                                "Contenido después de cerrar un campo CSV.");
                    }

                    if (!comillaCerrada) {
                        campo.append(caracter);
                    }
                }
            }
        }

        if (entreComillas) {
            throw new IllegalArgumentException(
                    "Campo CSV sin cerrar.");
        }

        columnas.add(campo.toString());

        return columnas;
    }
}