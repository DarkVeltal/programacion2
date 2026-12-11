
import java.io.DataInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InvalidClassException;
import java.io.ObjectInputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class Leer {

    private Leer() {
    }

    public static void main(String[] args) {

        Path carpeta = args.length > 0
                ? Path.of(args[0])
                : Path.of("datos");

        System.out.println("Directorio de datos: " + carpeta.toAbsolutePath());

        System.out.println();
        System.out.println("=== SERIALIZACIÓN NATIVA ===");
        leerSerializado(carpeta.resolve("puntuaciones.ser"));

        System.out.println();
        System.out.println("=== FORMATO BINARIO PROPIO ===");
        leerBinario(carpeta.resolve("puntuaciones.dat"));

        System.out.println();
        System.out.println("=== FORMATO DE TEXTO EXPLÍCITO ===");
        leerTexto(carpeta);
    }

    /**
     * TODO 4: lee el archivo creado con la versión 1 de Puntuacion.
     *
     * En la compilación sin UID esperamos InvalidClassException.
     * En la compilación con UID esperamos que se lea, pero que fecha
     * tenga el valor null.
     */
    private static void leerSerializado(Path archivo) {

        try (ObjectInputStream entrada = new ObjectInputStream(
                new FileInputStream(archivo.toFile()))) {

            Object objeto = entrada.readObject();

            if (!(objeto instanceof List<?> lista)) {
                System.out.println("El archivo no contiene una lista.");
                return;
            }

            List<Puntuacion> puntuaciones = new ArrayList<>();

            for (Object elemento : lista) {
                if (!(elemento instanceof Puntuacion puntuacion)) {
                    System.out.println(
                            "Se encontró un objeto de tipo inesperado.");
                    return;
                }

                puntuaciones.add(puntuacion);
            }

            System.out.println("Objetos recuperados: " + puntuaciones);

        } catch (InvalidClassException e) {
            System.out.println("No se pudo deserializar la clase.");
            System.out.println("InvalidClassException: " + e.getMessage());

        } catch (IOException e) {
            System.out.println("Error de lectura: " + e.getMessage());

        } catch (ClassNotFoundException e) {
            System.out.println("No se encontró una clase necesaria: "
                    + e.getMessage());
        }
    }

    /**
     * Lee el formato binario definido en Guardar.
     */
    private static void leerBinario(Path archivo) {

        try (DataInputStream entrada = new DataInputStream(
                new FileInputStream(archivo.toFile()))) {

            int version = entrada.readInt();

            if (version != 1) {
                throw new IOException(
                        "Versión binaria no soportada: " + version);
            }

            int cantidad = entrada.readInt();

            if (cantidad < 0 || cantidad > 100_000) {
                throw new IOException(
                        "Cantidad de registros inválida: " + cantidad);
            }

            List<Puntuacion> puntuaciones = new ArrayList<>();

            for (int i = 0; i < cantidad; i++) {
                String jugador = entrada.readUTF();
                int puntos = entrada.readInt();

                // El formato binario v1 tampoco almacenaba una fecha.
                puntuaciones.add(
                        new Puntuacion(jugador, puntos, "sin-fecha"));
            }

            System.out.println("Versión binaria: " + version);
            System.out.println("Objetos recuperados: " + puntuaciones);

        } catch (IOException e) {
            System.out.println(
                    "No se pudo leer el archivo binario: " + e.getMessage());

        } catch (IllegalArgumentException e) {
            System.out.println(
                    "Los datos binarios no son válidos: " + e.getMessage());
        }
    }

    /**
     * TODO 5 y 6:
     * lee el archivo de texto v1, lo convierte a v2 y vuelve a leerlo.
     */
    private static void leerTexto(Path carpeta) {

        Path archivoV1 = carpeta.resolve("puntuaciones-v1.txt");
        Path archivoV2 = carpeta.resolve("puntuaciones-v2.txt");

        try {
            System.out.println("Contenido original v1:");
            System.out.println(
                    java.nio.file.Files.readString(
                            archivoV1,
                            java.nio.charset.StandardCharsets.UTF_8));

            List<Puntuacion> recuperadas =
                    FormatoExplicito.cargar(archivoV1);

            System.out.println("Objetos recuperados desde v1:");
            System.out.println(recuperadas);

            // Al guardar, el formato escribe la versión más reciente.
            FormatoExplicito.guardar(archivoV2, recuperadas);

            System.out.println();
            System.out.println("Archivo convertido a v2:");
            System.out.println(
                    java.nio.file.Files.readString(
                            archivoV2,
                            java.nio.charset.StandardCharsets.UTF_8));

            List<Puntuacion> verificadas =
                    FormatoExplicito.cargar(archivoV2);

            System.out.println("Objetos recuperados desde v2:");
            System.out.println(verificadas);

        } catch (FormatoInvalidoException e) {
            System.out.println(
                    "Formato incorrecto en la línea " + e.linea()
                            + ": " + e.getMessage());

        } catch (IOException e) {
            System.out.println(
                    "Error al trabajar con archivos de texto: "
                            + e.getMessage());
        }
    }
}
