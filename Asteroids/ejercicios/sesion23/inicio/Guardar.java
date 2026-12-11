import java.io.DataOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Guarda una lista de puntuaciones en tres formatos.
 *
 * Respuestas recuperadas de la sesión 22:
 *
 * a) En el formato que propuse entonces, cada registro se separa
 *    mediante un salto de línea y sus campos mediante '|'.
 *
 * b) Para evitar ambigüedades, inicialmente propuse rechazar nombres
 *    que contuvieran '|', '=', '\r' o '\n'.
 *
 * c) Si un archivo antiguo no contiene un campo nuevo, se puede
 *    asignar un valor predeterminado documentado cuando tenga sentido.
 *    Si el cambio altera el significado de los datos, es preferible
 *    rechazar el archivo o realizar una migración explícita.
 *
 * En esta sesión probamos una alternativa para el separador:
 * escapar ';' y '\' en lugar de prohibirlos.
 */
public final class Guardar {

    private Guardar() {
    }

    public static void main(String[] args) throws IOException {
        Path carpeta = args.length > 0
                ? Path.of(args[0])
                : Path.of("datos");

        Files.createDirectories(carpeta);

        // Una puntuación contiene deliberadamente el separador ';'.
        List<Puntuacion> puntuaciones = new ArrayList<>(List.of(
                new Puntuacion("Ana", 30),
                new Puntuacion("Bea;la rápida", 12),
                new Puntuacion("Luis\\García", 45)
        ));

        Path archivoSer = carpeta.resolve("puntuaciones.ser");
        Path archivoDat = carpeta.resolve("puntuaciones.dat");
        Path archivoTxt = carpeta.resolve("puntuaciones-v1.txt");

        guardarSerializado(archivoSer, puntuaciones);
        guardarBinario(archivoDat, puntuaciones);
        guardarTextoV1(archivoTxt, puntuaciones);

        System.out.println();
        System.out.println("=== ARCHIVOS GUARDADOS ===");
        mostrarArchivo(archivoSer);
        mostrarArchivo(archivoDat);
        mostrarArchivo(archivoTxt);

        System.out.println();
        System.out.println("Contenido del formato de texto:");
        System.out.println(Files.readString(archivoTxt, StandardCharsets.UTF_8));
    }

    /**
     * TODO 2a: serialización nativa.
     */
    private static void guardarSerializado(
            Path archivo,
            List<Puntuacion> puntuaciones) throws IOException {

        try (ObjectOutputStream salida = new ObjectOutputStream(
                new FileOutputStream(archivo.toFile()))) {

            salida.writeObject(puntuaciones);
        }
    }

    /**
     * TODO 2b: formato binario propio.
     *
     * Estructura:
     * - int: versión del formato.
     * - int: cantidad de puntuaciones.
     * - Por cada puntuación:
     *      - UTF: nombre del jugador.
     *      - int: puntos.
     */
    private static void guardarBinario(
            Path archivo,
            List<Puntuacion> puntuaciones) throws IOException {

        try (DataOutputStream salida = new DataOutputStream(
                new FileOutputStream(archivo.toFile()))) {

            salida.writeInt(1);
            salida.writeInt(puntuaciones.size());

            for (Puntuacion puntuacion : puntuaciones) {
                salida.writeUTF(puntuacion.jugador());
                salida.writeInt(puntuacion.puntos());
            }
        }
    }

    /**
     * TODO 2c: formato de texto de la versión 1.
     *
     * La primera línea identifica la versión.
     * Cada registro contiene: jugador;puntos
     */
    private static void guardarTextoV1(
            Path archivo,
            List<Puntuacion> puntuaciones) throws IOException {

        String separadorLinea = System.lineSeparator();
        StringBuilder contenido = new StringBuilder();

        contenido.append("version=1").append(separadorLinea);

        for (Puntuacion puntuacion : puntuaciones) {
            contenido.append(escapar(puntuacion.jugador()))
                    .append(';')
                    .append(puntuacion.puntos())
                    .append(separadorLinea);
        }

        Files.writeString(archivo, contenido, StandardCharsets.UTF_8);
    }

    /**
     * Escapa los dos caracteres especiales del formato:
     * '\' se escribe como '\\' y ';' como '\;'.
     */
    private static String escapar(String valor) {
        if (valor.indexOf('\n') >= 0 || valor.indexOf('\r') >= 0) {
            throw new IllegalArgumentException(
                    "El campo no puede contener saltos de línea.");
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

    private static void mostrarArchivo(Path archivo) throws IOException {
        System.out.println(
                archivo.getFileName() + ": " + Files.size(archivo) + " bytes");
    }
}
